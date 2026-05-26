# XXL-JOB 多租户改造

本仓库基于 **XXL-JOB v3.4.0** 进行了多租户改造，支持多租户数据隔离和共享执行器调度。

## 改造目标

1. **租户管理**：支持新增租户、租户下用户管理，以 `tenantCode + username` 作为用户唯一身份标识。
2. **租户登录**：登录参数包含 `tenantCode`、`username`、`password`，登录态携带租户编码。
3. **共享执行器**：执行器注册全局共享，任务数据按租户隔离；调度时将 `tenantCode` 写入触发 payload，实现共享执行器按租户参数执行。

## 核心改造内容

### 1. 依赖升级

- 移除 `mybatis-spring-boot-starter`
- 新增 `mybatis-plus-boot-starter` (版本: 3.5.7)

### 2. 租户上下文管理

- **`TenantContextHolder`**: 使用 ThreadLocal 存储当前登录用户的租户 ID
- **`TenantInterceptor`**: Spring MVC 拦截器，在请求前设置租户上下文，请求后清理

### 3. MyBatis Plus 配置

- **`MybatisPlusConfig`**: 配置租户拦截器和分页插件
  - 租户字段: `tenant_id`
  - 忽略表: `xxl_job_tenant`（租户表不需要租户过滤）

### 4. 数据库变更

#### 新增表

- `xxl_job_tenant`: 租户表，存储租户基本信息

#### 表结构变更

为以下表新增 `tenant_id` 字段：
- `xxl_job_user`
- `xxl_job_group`
- `xxl_job_info`
- `xxl_job_log`
- `xxl_job_logglue`
- `xxl_job_registry`
- `xxl_job_log_report`

### 5. 设计映射

| XXL-JOB 模块 | 多租户改造点 |
| --- | --- |
| `xxl_job_user` | 增加 `tenant_id`，登录查询增加租户条件 |
| `xxl_job_info` | 增加 `tenant_id`，任务CRUD均追加租户过滤 |
| `xxl_job_log` / `xxl_job_logglue` | 增加 `tenant_id`，日志和GLUE按租户隔离 |
| `xxl_job_registry` / 执行器 | 不增加租户字段，作为全局共享资源 |
| 调度触发参数 | 将 `tenantCode` / `tenantId` 写入 payload |

## 使用步骤

### 1. 执行数据库脚本

```bash
# 1. 基础表结构（如果还没有执行）
mysql -u root -p xxl_job < doc/db/tables_xxl_job.sql

# 2. 租户表结构
mysql -u root -p xxl_job < doc/db/tables_xxl_job_tenant.sql

# 3. 为现有表添加租户字段（如果已有数据）
mysql -u root -p xxl_job < doc/db/tables_xxl_job_tenant_migration.sql
```

### 2. 启动应用

1. 启动 XXL-JOB Admin
2. 使用管理员账号登录
3. 通过左侧菜单进入"租户管理"页面

### 3. 创建租户

1. 点击"新增"按钮
2. 填写租户信息（租户编码、租户名称、描述、联系人信息）
3. 点击"保存"

## 功能特性

- **租户管理**：新增、编辑、删除租户，支持搜索和状态管理
- **多租户数据隔离**：自动租户过滤，支持分页和复杂查询
- **共享执行器**：多个租户可复用同一执行器集群

## 注意事项

1. **默认租户**: 系统会默认创建一个 ID 为 1 的"默认租户"
2. **数据迁移**: 现有数据的租户 ID 默认为 1
3. **租户表**: 租户表本身不进行租户过滤
4. **空租户 ID**: 如果租户 ID 为空，租户过滤会被禁用

## 数据库脚本说明

- `doc/db/tables_xxl_job.sql`: 基础表结构（上游XXL-JOB）
- `doc/db/tables_xxl_job_tenant.sql`: 租户表及字段变更
- `doc/db/tables_xxl_job_tenant_migration.sql`: 已有数据迁移脚本

## License

Licensed under the GNU General Public License (GPL) v3.