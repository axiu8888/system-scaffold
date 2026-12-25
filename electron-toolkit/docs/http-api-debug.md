# 本地 HTTP 接口调试指南

本文说明如何启动、查看、调用和排查 electron-toolkit 的本地 HTTP 服务接口。接口与 GUI、CLI 共用同一份工具实现，改配置或调接口的效果与界面操作一致。

## 一、快速开始

### 1. 启动服务

任选一种方式：

```bash
# 方式 A：命令行启动（进程常驻，Ctrl+C 结束）
npm run cli -- httpServer --action start

# 方式 B：指定端口与路径前缀
npm run cli -- httpServer --action start --port 18080 --pathPrefix /api --host 0.0.0.0

# 方式 C：应用界面
#   顶部「设置」→ 勾选「启动时自动启用」并保存，重启应用；
#   或打开「本地 HTTP 服务」工具 → 操作选「启动服务」
```

启动成功会打印：`✓ HTTP 服务已启动：http://0.0.0.0:18080/api/`

### 2. 验证连通

```bash
curl http://127.0.0.1:18080/api/health
```

返回 `{"ok":true,"port":18080,"prefix":"/api"}` 即服务正常。

> 监听 `0.0.0.0` 时，本机可用 `127.0.0.1` 或 `localhost` 访问；同网段其它机器用本机局域网 IP 访问（如 `http://192.168.1.10:18080/api/health`）。

### 3. 查看服务状态与配置

```bash
npm run cli -- httpServer --action status
```

界面上「设置」弹窗和「本地 HTTP 服务」工具页顶部也会显示运行状态、访问地址与 `config.json` 路径。

## 二、接口总览

所有接口挂在 `config.json` 的 `pathPrefix` 下（默认 `/api`），前缀外一律 `404`。

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `<prefix>/health` | 健康检查，返回端口与前缀 |
| `GET` | `<prefix>/tools` | 工具清单（含每个工具的 `id`、名称、`params` 定义） |
| `POST` | `<prefix>/tools/<id>` | 执行工具，请求体为工具参数 JSON |
| `OPTIONS` | 任意路径 | CORS 预检，返回 `204` |

### 响应格式

| 状态码 | 含义 | 响应体 |
| --- | --- | --- |
| `200` | 成功 | `health` / `tools` 为对象；执行工具返回 `ToolResult`（`message`、`outputs?`、`data?`） |
| `204` | OPTIONS 预检 | 空 |
| `400` | 请求体不是合法 JSON 对象 | `{"error":"请求体不是合法 JSON"}` |
| `404` | 路径不在前缀下 / 接口不存在 / 工具 id 不存在 | `{"error":"..."}` |
| `500` | 工具执行抛错 | `{"error":"错误信息"}` |

## 三、常用调试方式

### 方式 1：curl（推荐，最快）

先查有哪些工具及各自参数：

```bash
curl http://127.0.0.1:18080/api/tools
```

执行工具（请求体必须是 JSON 对象，字段名与 `/tools` 里的 `params[].key` 一致）：

```bash
# PDF 合并
curl -X POST http://127.0.0.1:18080/api/tools/pdfMerge \
  -H "Content-Type: application/json" \
  -d '{"files":"C:/docs/a.pdf,C:/docs/b.pdf","output":"C:/docs/merged.pdf"}'

# PDF 按页切割
curl -X POST http://127.0.0.1:18080/api/tools/pdfSplit \
  -H "Content-Type: application/json" \
  -d '{"file":"C:/docs/a.pdf","mode":"each","outDir":"C:/docs/split"}'

# PDF 区域切图（regions 为 JSON 字符串，坐标 0~1 归一化）
curl -X POST http://127.0.0.1:18080/api/tools/pdfCrop \
  -H "Content-Type: application/json" \
  -d '{"file":"C:/docs/a.pdf","pages":"1","regions":"[{\"name\":\"标题\",\"x\":0.1,\"y\":0.1,\"w\":0.8,\"h\":0.15}]","scale":2,"format":"png"}'

# PDF 打印/导出（tasks 为「来源 → 保存地址」一对一映射数组）
curl -X POST http://127.0.0.1:18080/api/tools/pdfPrint \
  -H "Content-Type: application/json" \
  -d '{"tasks":[{"source":"https://example.com/report","output":"C:/docs/report.pdf"}],"outputMode":"file","paperSize":"A4"}'
```

带 `-i` 可连响应头一起看：

```bash
curl -i http://127.0.0.1:18080/api/health
```

### 方式 2：PowerShell（Windows 自带，不用装 curl）

```powershell
Invoke-RestMethod http://127.0.0.1:18080/api/health

$body = @{ files = "C:/docs/a.pdf,C:/docs/b.pdf"; output = "C:/docs/merged.pdf" } | ConvertTo-Json
Invoke-RestMethod -Uri http://127.0.0.1:18080/api/tools/pdfMerge `
  -Method Post -ContentType "application/json" -Body $body
```

### 方式 3：浏览器 DevTools Console

服务已开启 CORS，可直接在任意页面（如 `about:blank` 旁开一个本地 HTML）的控制台里调：

```js
// 查工具
await (await fetch('http://127.0.0.1:18080/api/tools')).json()

// 执行工具
await (await fetch('http://127.0.0.1:18080/api/tools/pdfMerge', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ files: 'C:/docs/a.pdf,C:/docs/b.pdf', output: 'C:/docs/merged.pdf' }),
})).json()
```

> 注意：若调用页面本身是 `https://`，浏览器会拦截向 `http://` 的混合内容请求，请从 `http://` 页面或本地文件页面发起。

### 方式 4：Postman / Apifox / VS Code REST Client

- 新建 GET 请求：`http://127.0.0.1:18080/api/health`
- 新建 POST 请求：`http://127.0.0.1:18080/api/tools/pdfMerge`，Body 选 **raw → JSON**，填入参数对象
- VS Code REST Client（`.http` 文件）：

```http
@base = http://127.0.0.1:18080/api

### 健康检查
GET {{base}}/health

### 执行 PDF 合并
POST {{base}}/tools/pdfMerge
Content-Type: application/json

{
  "files": "C:/docs/a.pdf,C:/docs/b.pdf",
  "output": "C:/docs/merged.pdf"
}
```

### 方式 5：Python

```python
import requests

BASE = "http://127.0.0.1:18080/api"
print(requests.get(f"{BASE}/health").json())

r = requests.post(f"{BASE}/tools/pdfMerge", json={
    "files": "C:/docs/a.pdf,C:/docs/b.pdf",
    "output": "C:/docs/merged.pdf",
})
print(r.status_code, r.json())
```

## 四、如何确定某个工具该传什么参数

1. 调 `GET <prefix>/tools`，找到目标工具的 `id` 与 `params` 数组；
2. 每个 `param` 的 `key` 就是请求体字段名，`type` 决定值的类型：
   - `string` / `file` / `dir` / `textarea` / `select` / `pages` / `json` → 字符串（`file`/`dir` 传路径，`tasks` 传对象数组）
   - `number` → 数字
   - `boolean` → `true` / `false`
   - `tasks`（pdfPrint）→ 数组：`[{"source":"...","output":"..."}]`
3. `required: true` 的字段必填，有 `default` 的字段可省略；
4. 请求体最外层必须是 **JSON 对象**，不能是数组或裸字符串。

## 五、配置与热更新

配置文件 `config.json`：开发时在项目根，安装后在 exe 同目录。

```json
{
  "enabled": false,
  "host": "0.0.0.0",
  "port": 18080,
  "pathPrefix": "/api"
}
```

- 通过界面「设置」弹窗或 CLI `httpServer --action saveConfig` 保存配置时，**若服务正在运行会自动按新配置重启**，无需手动停启；
- 直接手改 `config.json` 后，需要执行一次「重启服务」或重启应用才生效；
- `pathPrefix` 留空表示挂在根路径，此时健康检查是 `/health`；否则必须是 `前缀/接口名`，如 `/api/health`。

## 六、常见错误与排查

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| `curl: (7) Failed to connect` / 连接被拒 | 服务没启动，或端口/地址不对 | 执行 `httpServer --action status`；用 `netstat -ano \| findstr :18080` 看是否 LISTENING |
| `{"error":"路径不存在"}` | 路径没带 `pathPrefix`，或前缀写错 | 对照 `GET <prefix>/health` 的 `prefix` 字段；前缀变更后要重启服务 |
| `{"error":"接口不存在"}` | 前缀对了但接口名错 | 只支持 `health`、`tools`、`tools/<id>`，注意大小写与斜杠 |
| `{"error":"未找到工具：xxx"}` | 工具 id 不对 | 调 `GET <prefix>/tools` 取准确的 `id`（如 `pdfMerge`） |
| `{"error":"请求体不是合法 JSON"}` | body 不是合法 JSON，或没加 `-H "Content-Type: application/json"` | 检查引号转义；Windows CMD 下单引号不被识别，建议用 PowerShell 或 `.http` 文件 |
| `500 {"error":"..."}` | 工具执行失败（文件不存在、参数缺失等） | 按 `error` 文本修参数；注意路径用 `/` 或转义后的 `\\` |
| `HTTP 服务启动失败（...EADDRINUSE）` | 端口被其它程序占用 | 换端口：`--port 18081`，或 `netstat -ano` 查占用进程 |
| 浏览器报 CORS 错误 | 极少见：预检被代理/防火墙拦 | 服务已返回 `Access-Control-Allow-Origin: *` 并支持 `OPTIONS`；用 `curl -i -X OPTIONS ...` 确认响应头 |
| 局域网其它机器连不上 | 防火墙放行、或 host 不是 `0.0.0.0` | 确认 `config.json` 的 `host` 为 `0.0.0.0`，并在 Windows 防火墙放行对应端口；首次放行可能弹窗 |

### 查看监听端口

```bash
# Windows
netstat -ano | findstr :18080

# Git Bash / Linux / macOS
netstat -ano | grep 18080
```

看到 `TCP 0.0.0.0:18080 ... LISTENING` 即正常。

### 打开配置文件定位

界面「设置」弹窗里显示 `config.json` 的完整路径，点「打开」可直接用系统默认编辑器修改。

## 七、安全提醒

默认 `host` 为 `0.0.0.0`，局域网内任何设备都能调用这些接口（包括读写本地文件、触发打印）。请仅在可信网络使用；调试完如需收窄，把 `config.json` 的 `host` 改成 `127.0.0.1` 并重启服务。

内容由AI生成

---
AIGC:
  Label: "1"
  ContentProducer: 001191340100MA8QP9WJ5400000
  ProduceID: 73e590e6-0651-4006-97dc-7cd5dc78a78c:1503b9b1-f7df-45bf-acfd-46dedd029f64
  ReservedCode1: ""
  ContentPropagator: 001191340100MA8QP9WJ5400000
  PropagateID: 73e590e6-0651-4006-97dc-7cd5dc78a78c:1503b9b1-f7df-45bf-acfd-46dedd029f64
  ReservedCode2: ""
---
