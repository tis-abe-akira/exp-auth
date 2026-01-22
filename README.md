# Spring Boot Authentication/Authorization Framework

認証・認可フレームワークのMVP実装デモアプリケーション

## 概要

このプロジェクトは、Spring Boot 3.5.7を使用した認証・認可フレームワークのサンプル実装です。以下の特徴があります：

- **2層の認可制御**:
  - **エンドポイントレベル**: Spring Securityの`@PreAuthorize`アノテーションによる制御
  - **データレベル**: MyBatis Interceptorによる自動的な行レベルフィルタリング

- **3つのロール**:
  - **ADMIN**: すべてのリソースへのフルアクセス
  - **OWNER**: 割り当てられたグループ内のすべてのデータへのアクセス
  - **DEVELOPER**: 割り当てられたリポジトリのみへのアクセス

- **カスタムヘッダー認証**: API Gatewayが設定する`X-User-Id`ヘッダーを使用

## アーキテクチャ

```
API Gateway (認証済み)
    ↓ X-User-Id ヘッダー
Spring Security Filter
    ↓ SecurityContext + UserContext
@PreAuthorize (エンドポイント制御)
    ↓
MyBatis Interceptor (データフィルタリング)
    ↓
Database
```

## 技術スタック

- **Spring Boot**: 3.5.7
- **Spring Security**: カスタムフィルターベースの認証
- **MyBatis**: 3.0.4 (Interceptorによるデータフィルタリング)
- **H2 Database**: インメモリデータベース
- **SpringDoc OpenAPI**: Swagger UI統合

## セットアップ

### 前提条件

- Java 17以上
- Maven 3.6以上

### ビルドと実行

```bash
# ビルド
mvn clean install

# 実行
mvn spring-boot:run
```

アプリケーションは http://localhost:8081 で起動します。

## エンドポイント

### Swagger UI
- URL: http://localhost:8081/swagger-ui.html
- すべてのエンドポイントを確認・テスト可能

### H2 Console
- URL: http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:expauth`
- Username: `sa`
- Password: (空)

### REST API

#### Admin Endpoints (ADMIN ロール必須)
- `GET /api/admin/users` - すべてのユーザーを取得
- `GET /api/admin/groups` - すべてのグループを取得
- `GET /api/admin/repositories` - すべてのリポジトリを取得

#### Owner Endpoints (ADMIN または OWNER ロール)
- `GET /api/owner/groups` - アクセス可能なグループを取得
- `GET /api/owner/repositories` - アクセス可能なリポジトリを取得

#### Developer Endpoints (すべてのロール)
- `GET /api/developer/repositories` - アクセス可能なリポジトリを取得
- `GET /api/developer/repositories/{id}` - 特定のリポジトリを取得

## テストユーザー

以下のユーザーIDを`X-User-Id`ヘッダーに設定してテストできます：

| User ID | Role | 権限 |
|---------|------|------|
| `admin-user` | ADMIN | すべてのデータへのフルアクセス |
| `owner-user` | OWNER | Engineeringグループのデータのみ |
| `dev-user` | DEVELOPER | backend-apiとfrontend-appリポジトリのみ |

## 使用例

### curlでのテスト

```bash
# Admin: すべてのグループを取得
curl -H "X-User-Id: admin-user" http://localhost:8081/api/admin/groups

# Owner: Engineeringグループのみ取得
curl -H "X-User-Id: owner-user" http://localhost:8081/api/owner/groups

# Developer: 割り当てられたリポジトリのみ取得
curl -H "X-User-Id: dev-user" http://localhost:8081/api/developer/repositories
```

### 自動テストスクリプト

```bash
./test-auth.sh
```

このスクリプトは、すべての認証・認可シナリオを自動的にテストします。

## データモデル

### Users (ユーザー)
- `id`: プライマリキー
- `user_id`: ビジネスID (X-User-Idと一致)
- `username`: 表示名
- `role`: ロール (ADMIN/OWNER/DEVELOPER)

### Groups (グループ)
- `id`: プライマリキー
- `name`: グループ名
- `description`: 説明

### Repositories (リポジトリ)
- `id`: プライマリキー
- `group_id`: 所属グループ
- `name`: リポジトリ名
- `description`: 説明

### User-Group / User-Repository
- ユーザーとグループ/リポジトリの多対多関係

## 拡張性

このフレームワークは、以下の点で拡張可能です：

1. **新しいロールの追加**: `Role` enumに追加し、対応する権限ロジックを実装
2. **新しいエンドポイント**: `@PreAuthorize`アノテーションを追加するだけ
3. **新しいエンティティ**: MyBatis Interceptorが自動的にフィルタリングを適用
4. **複雑な権限ロジック**: Interceptorのフィルタリングロジックをカスタマイズ

## アプリケーションエンジニア向けガイド

### 新しいエンドポイントの追加

```java
@RestController
@RequestMapping("/api/myfeature")
public class MyFeatureController {
    
    @GetMapping("/data")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")  // ← ロール制御
    public List<MyData> getData() {
        // 通常のMyBatisクエリを書くだけ
        // データフィルタリングは自動的に適用される
        return myDataMapper.findAll();
    }
}
```

### 新しいMapperの追加

```xml
<!-- MyDataMapper.xml -->
<select id="findAll" resultMap="MyDataResultMap">
    SELECT * FROM my_data
    <!-- WHERE句は自動的に追加される -->
</select>
```

MyBatis Interceptorが自動的に以下を追加します：
- ADMIN: フィルタリングなし
- OWNER: `WHERE group_id IN (ユーザーのグループ)`
- DEVELOPER: `WHERE repository_id IN (ユーザーのリポジトリ)`

## ライセンス

MIT License
