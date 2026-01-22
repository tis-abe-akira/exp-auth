package com.example.expauth.config;

import com.example.expauth.mybatis.DataAuthorizationInterceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

/**
 * MyBatis configuration.
 * Registers the data authorization interceptor.
 */
@Configuration
@MapperScan("com.example.expauth.mapper")
public class MyBatisConfig {

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);

        // Set mapper XML locations
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        sessionFactory.setMapperLocations(resolver.getResources("classpath:mapper/**/*.xml"));

        // Set type aliases package
        sessionFactory.setTypeAliasesPackage("com.example.expauth.domain");

        // Register the data authorization interceptor
        DataAuthorizationInterceptor interceptor = new DataAuthorizationInterceptor();
        sessionFactory.setPlugins(interceptor);

        return sessionFactory.getObject();
    }
}
