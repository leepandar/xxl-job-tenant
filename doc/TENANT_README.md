# XXL-JOB 租户功能说明

## 概述

本项目已将原有的 MyBatis 升级到 MyBatis Plus，并增加了完整的租户管理功能。

## 改造内容

### 1. 依赖升级

- 移除了 `mybatis-spring-boot-starter`
- 新增了 `mybatis-plus-boot-starter` (版本: 3.5.7)

### 2. 核心功能

#### 租户上下文管理

- `TenantContextHolder`: 使用 ThreadLocal 存储当前登录用户的租户 ID
- `TenantInterceptor`: Spring MVC 拦截器，在请求前设置租户上下文，请求后清理

#### MyBatis Plus 配置

- `MybatisPlusConfig`: 配置了租户拦截器和分页插件
  - 租户字段: `tenant_id`
  - 忽略表: `xxl_job_tenant` (租户表不需要租户过滤)

### 3. 数据库变更

#### 新增表

- `xxl_job_tenant`: 租户表，存储租户的基本信息

#### 表结构变更

为以下表新增了 `tenant_id` 字段：
- `xxl_job_user`
- `xxl_job_group`
- `xxl_job_info`
- `xxl_job_log`
- `xxl_job_logglue`
- `xxl_job_registry`
- `xxl_job_log_report`

### 4. 实体类改造

为主要实体类添加了 MyBatis Plus 注解：
- `@TableName`: 指定表名
- `@TableId(type = IdType.AUTO)`: 指定主键
- `@TableField`: 字段映射
- `tenantId` 字段

### 5. Mapper 接口改造

所有 Mapper 接口现在都继承了 `BaseMapper<T>`，获得了 MyBatis Plus 的基础 CRUD 功能。

## 使用步骤

### 1. 执行数据库脚本

按顺序执行以下 SQL 脚本：

```bash
# 1. 基础表结构（如果还没有执行）
mysql -u root -p xxl_job < doc/db/tables_xxl_job.sql

# 2. 租户表结构
mysql -u root -p xxl_job < doc/db/tables_xxl_job_tenant.sql

# 3. 为现有表添加租户字段（如果已有数据）
mysql -u root -p xxl_job < doc/db/tables_xxl_job_tenant_migration.sql
```

### 2. 配置应用

确保 `application.properties` 中的数据库配置正确。

### 3. 启动应用

1. 启动 XXL-JOB Admin
2. 使用管理员账号登录
3. 通过左侧菜单进入"租户管理"页面

### 4. 创建租户

1. 点击"新增"按钮
2. 填写租户信息：
   - 租户编码（唯一）
   - 租户名称
   - 描述
   - 联系人信息
3. 点击"保存"

### 5. 租户隔离

- 当租户 ID 存在于当前会话中时，所有数据库操作会自动进行租户过滤
- 只有租户表 `xxl_job_tenant` 不会被租户过滤
- 如果没有设置租户 ID，租户过滤会被忽略

## 功能特性

### 租户管理

- 新增租户
- 编辑租户信息
- 删除租户
- 按租户编码或名称搜索
- 状态管理（启用/禁用）

### 多租户数据隔离

- 自动租户过滤，无需手动编写 SQL
- 支持分页查询
- 支持复杂查询

## 注意事项

1. **默认租户**: 系统会默认创建一个 ID 为 1 的"默认租户"
2. **数据迁移**: 现有数据的租户 ID 会默认为 1
3. **租户表**: 租户表本身不进行租户过滤
4. **空租户 ID**: 如果租户 ID 为空，租户过滤会被禁用

## 扩展建议

1. **登录时选择租户**: 在用户登录时添加租户选择功能
2. **租户权限控制**: 为不同租户设置不同的系统权限
3. **租户数据统计**: 添加租户级别的数据统计功能
4. **租户配额管理**: 为每个租户设置资源配额
