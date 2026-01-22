package com.example.expauth.mybatis;

import com.example.expauth.security.AuthenticatedUser;
import com.example.expauth.security.Role;
import com.example.expauth.security.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;

import java.sql.Connection;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * MyBatis interceptor that automatically applies row-level security
 * based on the current user's role and permissions.
 * 
 * This interceptor modifies SQL queries to filter data according to:
 * - ADMIN: No filtering (sees all data)
 * - OWNER: Filters by group_id IN (user's assigned groups)
 * - DEVELOPER: Filters by repository_id IN (user's assigned repositories)
 */
@Slf4j
@Intercepts({
        @Signature(type = StatementHandler.class, method = "prepare", args = { Connection.class, Integer.class })
})
public class DataAuthorizationInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        MetaObject metaObject = SystemMetaObject.forObject(statementHandler);

        // Get the mapped statement
        MappedStatement mappedStatement = (MappedStatement) metaObject.getValue("delegate.mappedStatement");

        // Only intercept SELECT queries
        if (mappedStatement.getSqlCommandType() != SqlCommandType.SELECT) {
            return invocation.proceed();
        }

        // Get current user from context
        AuthenticatedUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            log.debug("No authenticated user in context, skipping data authorization");
            return invocation.proceed();
        }

        // ADMIN sees everything - no filtering needed
        if (currentUser.getRole() == Role.ADMIN) {
            log.debug("ADMIN user - no data filtering applied");
            return invocation.proceed();
        }

        // Get the SQL
        BoundSql boundSql = statementHandler.getBoundSql();
        String originalSql = boundSql.getSql();

        // Skip if this is a user lookup query (to avoid infinite recursion)
        if (mappedStatement.getId().contains("UserMapper")) {
            return invocation.proceed();
        }

        // Apply role-based filtering
        String modifiedSql = applyDataFilter(originalSql, currentUser, mappedStatement.getId());

        if (!modifiedSql.equals(originalSql)) {
            log.debug("Original SQL: {}", originalSql);
            log.debug("Modified SQL: {}", modifiedSql);
            metaObject.setValue("delegate.boundSql.sql", modifiedSql);
        }

        return invocation.proceed();
    }

    private String applyDataFilter(String sql, AuthenticatedUser user, String statementId) {
        String lowerSql = sql.toLowerCase().trim();

        // Determine which table is being queried
        boolean isGroupQuery = lowerSql.contains("from groups") ||
                lowerSql.contains("from `groups`");
        boolean isRepositoryQuery = lowerSql.contains("from repositories") ||
                lowerSql.contains("from `repositories`");

        if (!isGroupQuery && !isRepositoryQuery) {
            // Not a table we need to filter
            return sql;
        }

        // Build the filter condition
        String filterCondition = buildFilterCondition(user, isGroupQuery, isRepositoryQuery);

        if (filterCondition == null) {
            return sql;
        }

        // Inject the filter into the SQL
        return injectWhereClause(sql, filterCondition);
    }

    private String buildFilterCondition(AuthenticatedUser user,
            boolean isGroupQuery,
            boolean isRepositoryQuery) {

        if (user.getRole() == Role.OWNER) {
            if (isGroupQuery) {
                // Filter groups by user's assigned groups
                if (user.getGroupIds().isEmpty()) {
                    return "1=0"; // No groups assigned - return no results
                }
                String groupIdList = user.getGroupIds().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                return "id IN (" + groupIdList + ")";
            } else if (isRepositoryQuery) {
                // Filter repositories by group_id
                if (user.getGroupIds().isEmpty()) {
                    return "1=0";
                }
                String groupIdList = user.getGroupIds().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                return "group_id IN (" + groupIdList + ")";
            }
        } else if (user.getRole() == Role.DEVELOPER) {
            if (isRepositoryQuery) {
                // Filter repositories by user's assigned repositories
                if (user.getRepositoryIds().isEmpty()) {
                    return "1=0";
                }
                String repoIdList = user.getRepositoryIds().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                return "id IN (" + repoIdList + ")";
            } else if (isGroupQuery) {
                // Developers shouldn't query groups directly
                return "1=0";
            }
        }

        return null;
    }

    private String injectWhereClause(String sql, String condition) {
        String lowerSql = sql.toLowerCase();

        // Find WHERE clause position
        int wherePos = lowerSql.indexOf("where");

        if (wherePos > 0) {
            // WHERE clause exists - add our condition with AND
            int insertPos = wherePos + 5; // length of "where"
            return sql.substring(0, insertPos) +
                    " (" + condition + ") AND " +
                    sql.substring(insertPos);
        } else {
            // No WHERE clause - add one
            // Find the position before ORDER BY, GROUP BY, or LIMIT
            int orderByPos = lowerSql.indexOf("order by");
            int groupByPos = lowerSql.indexOf("group by");
            int limitPos = lowerSql.indexOf("limit");

            int insertPos = sql.length();
            if (orderByPos > 0)
                insertPos = Math.min(insertPos, orderByPos);
            if (groupByPos > 0)
                insertPos = Math.min(insertPos, groupByPos);
            if (limitPos > 0)
                insertPos = Math.min(insertPos, limitPos);

            return sql.substring(0, insertPos) +
                    " WHERE " + condition + " " +
                    sql.substring(insertPos);
        }
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // No properties needed
    }
}
