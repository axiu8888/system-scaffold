# 本地 HTTP 服务

把工具箱能力以本地 HTTP 接口暴露出去，供浏览器、脚本或其它程序调用。与 GUI、CLI 共用同一份工具实现（工具注册表）。

## 配置文件

配置文件为 `config.json`：

- **开发时**：项目根 `electron-toolkit/config.json`
- **安装后**：exe 同目录的 `config.json`（asar 内只读，故放外部可写位置）

文件不存在时会自动创建默认配置。

```json
{
  "enabled": false,
  "host": "0.0.0.0",
  "port": 18080,
  "pathPrefix": "/api"
}
```

| 字段           | 说明                                 | 默认          |
| -------------- | ------------------------------------ | ------------- |
| `enabled`    | 应用启动时是否自动开启 HTTP 服务     | `false`     |
| `host`       | 监听地址，默认监听所有网卡           | `0.0.0.0`   |
| `port`       | 监听端口（1–65535）                 | `18080`     |
| `pathPrefix` | 所有接口挂载的路径前缀，留空为根路径 | `/api`      |

> **界面配置入口**：顶部「设置」→「设置」弹窗，可直接改监听地址/端口/路径前缀/是否启用，保存后写入 `config.json`（服务运行中会自动重启）；也可从「本地 HTTP 服务」工具页操作启停。两处与 CLI 共用同一份 `saveConfig` 逻辑。

## 启动方式

**界面**：打开「本地 HTTP 服务」工具，选择操作（启动/停止/重启/保存配置/查看状态）。

**命令行**：

```bash
# 查看状态
npm run cli -- httpServer --action status

# 启动服务（进程常驻，Ctrl+C 结束）
npm run cli -- httpServer --action start --port 18080 --pathPrefix /api

# 停止 / 重启
npm run cli -- httpServer --action stop
```

**应用启动**：把 `config.json` 的 `enabled` 设为 `true`，启动 Electron 应用时自动开启。

## HTTP 接口

所有接口挂在 `<pathPrefix>` 下（下例前缀为 `/api`）：

| 方法 | 路径                | 说明                            |
| ---- | ------------------- | ------------------------------- |
| GET  | `/api/health`     | 健康检查，返回端口与前缀        |
| GET  | `/api/tools`      | 工具清单（id、名称、参数定义）  |
| POST | `/api/tools/<id>` | 执行工具，请求体为工具参数 JSON |

示例：

```bash
curl http://0.0.0.0:18080/api/health
curl http://0.0.0.0:18080/api/tools
curl -X POST http://0.0.0.0:18080/api/tools/pdfMerge \
  -H "Content-Type: application/json" \
  -d '{"files":"a.pdf,b.pdf","output":"out/merged.pdf"}'
```

前缀之外的路径均返回 404。执行成功返回工具的 `ToolResult`（`message`/`outputs`/`data`），失败返回 500 与 `{ "error": "..." }`。服务已开启 CORS 并支持 `OPTIONS` 预检，可在浏览器控制台直接 fetch 调试。

完整的调试方法（curl / PowerShell / 浏览器 / Postman / VS Code REST Client / Python、参数查法、常见错误排查）见 [http-api-debug.md](http-api-debug.md)。

## 安全说明

默认监听 `0.0.0.0`（所有网卡），局域网内可访问。任何能访问该端口的人都可以调用工具箱能力（含读写本地文件），请仅在可信网络中使用；如需限制为本机，把 `host` 改为 `127.0.0.1`。
