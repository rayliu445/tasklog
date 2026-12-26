# Task-Log System

异步下载任务中心（Task-Log System）：`task-center-service` + `task-log-starter` + `order-service` 示例。

## 模块

- `task-log-starter`：公共 SDK，封装 Feign 客户端、Spring Event 生命周期、OSS 上传与临时文件清理。
- `task-center-service`：下载任务中心，提供管理端查询与内部 RPC 接口，使用 MySQL。
- `order-service`：业务微服务接入示例，演示异步导出 Excel。

## 本地 Docker 启动

```bash
docker compose up -d --build
```

服务地址：

- 任务中心：http://localhost:18081
- 订单服务：http://localhost:18082
- MySQL：localhost:3307

## 本地非 Docker 启动

先启动 MySQL 并执行 `task-center-service/src/main/resources/db/schema.sql`，然后：

```bash
mvn -q -DskipTests clean package
java -jar task-center-service/target/task-center-service-1.0.0.jar
java -jar order-service/target/order-service-1.0.0.jar
```

## 端到端测试

```bash
curl -X POST http://localhost:18082/orders/export \
  -H 'Content-Type: application/json' \
  -H 'X-User-Id: 1001' \
  -d '{"status":"PAID","limit":50}'

curl http://localhost:18081/admin/tasks/recent -H 'X-User-Id: 1001'
```

查询返回的 `downloadUrl` 即可下载生成的 Excel。

## 部署

每个服务都提供独立 Dockerfile，可单独构建：

```bash
docker build -f task-center-service/Dockerfile -t task-center-service .
docker build -f order-service/Dockerfile -t order-service .
```
