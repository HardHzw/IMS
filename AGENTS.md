## 项目说明

这是一个库存管理系统，包含 Spring Boot 后端和 Vue 3 前端。

## 目录结构

- `backend/`：后端服务代码、数据库迁移脚本和后端构建配置。
- `backend/src/main/java/com/inventory/`：Java 业务代码，按 `controller`、`service`、`repository`、`entity`、`dto`、`config`、`security`、`exception` 分层。
- `backend/src/main/resources/db/migration/`：Flyway 数据库迁移脚本，使用 `V{number}__description.sql` 命名。
- `frontend/`：前端应用代码和前端构建配置。
- `frontend/src/api/`：接口请求封装。
- `frontend/src/components/`：可复用组件。
- `frontend/src/views/`：页面级视图。
- `frontend/src/router/`：路由和守卫。
- `frontend/src/stores/`：Pinia 状态管理。
- `frontend/src/styles/`：全局样式、变量和动效样式。
- `docs/`：项目文档。临时分析文件不放入该目录，确认有长期价值后再提交。

## 命名与清理约定

- 后端类名使用 `PascalCase`，方法和变量使用 `camelCase`。
- 前端组件使用 `PascalCase.vue`，工具函数和 API 模块使用 `camelCase.ts`。
- 数据库迁移文件只追加新版本，不修改已执行迁移，除非明确处于本地未发布阶段。
- 构建产物、依赖目录、IDE 配置、本地缓存、日志和临时分析文件不提交。
- 删除业务文件、数据库迁移、Git 历史或发布到远程仓库前必须先确认。

## 验证命令

前端：

```powershell
cd frontend
npm.cmd run build
```

后端：

```powershell
cd backend
mvn test
```

如果本机没有 Maven，记录验证未执行原因；不要用跳过测试或注释代码的方式掩盖问题。

## 安全约定

- `.env`、密钥、token、密码、真实数据库凭据不提交。
- `application.yml` 中只能保留可公开的默认值和环境变量占位符。
- 修改 CI/CD、密钥文件、数据库 schema 或数据迁移前必须先确认。
