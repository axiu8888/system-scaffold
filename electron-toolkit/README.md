# Electron 工具箱

一个基于 Electron + Vue 3 + TypeScript 的 PDF 小工具集。**界面和命令行调用的是同一份工具实现**，新增功能只需在一个地方注册，两端自动可用。

## 已内置功能

| 命令 / 工具 id | 名称 | 说明 | 命令行 |
| --- | --- | --- | --- |
| `pdfCrop` | PDF 区域切图 | 按区域把 PDF 页切成图片，界面可拖拽框选，批量导出 PNG/JPG | ✅ |
| `pdfSplit` | PDF 按页切割 | 每页一个文件 / 按页数分段 / 按区间切分 | ✅ |
| `pdfMerge` | PDF 合并 | 多个 PDF 按顺序合并成一个 | ✅ |
| `pdfPrint` | PDF 打印 / 导出 | 批量、PDF/网页/HTML 来源、纸张/方向/页数/边距/页眉页脚等完整参数 | 参数定义双端可见，打印需界面 |
| `httpServer` | 本地 HTTP 服务 | 启停服务，把工具能力以 HTTP 接口暴露；端口/路径前缀/是否启用可在顶部「设置」菜单配置，或由 `config.json` 配置 | ✅ |

## 快速开始

```bash
npm install
npm run dev        # 启动图形界面
```

## 命令行用法

```bash
npm run cli -- --help                 # 查看所有命令（首次会自动构建）
npm run cli -- pdfCrop --help         # 查看某个工具的参数

# 区域切图：regions 为 JSON 数组，坐标 0-1 归一化
npm run cli -- pdfCrop --file a.pdf --pages 1-3 \
  --regions '[{"name":"章标题","x":0.1,"y":0.1,"w":0.8,"h":0.15}]' \
  --scale 2 --format png --outDir ./out

# 切割：每页一个文件
npm run cli -- pdfSplit --file a.pdf --mode each --outDir ./out

# 合并
npm run cli -- pdfMerge --files a.pdf,b.pdf --output ./out/merged.pdf

# 打印/导出：查看完整参数定义（打印动作需图形界面，CLI 用于查看/校验参数）
npm run cli -- pdfPrint --help
# 批量导出：tasks 为「来源 → 保存文件地址」数组，一条任务一个输出文件（GUI 里是表格）
#   --tasks '[{"source":"a.pdf","output":"out/a.pdf"},{"source":"https://example.com/report","output":"out/report.pdf"}]' \
#   --outputMode file --paperSize A4 --pages 1-5 --marginTop 10 --showHeaderFooter --header '第 {page}/{total} 页'
# tasks 也可传文本，每行「来源 => 保存地址」：
#   --tasks $'a.pdf => out/a.pdf\nhttps://example.com/report => out/report.pdf'
```

### PDF 打印参数

`pdfPrint` 的参数定义同时驱动界面表单与 CLI 选项，分组如下：

| 分组 | 参数 | 说明 |
| --- | --- | --- |
| 基本 | `tasks`（必填）、`outputMode`、`pages`、`copies`、`collate` | `tasks` 是「来源 → 保存文件地址」一对一映射数组，支持本地 PDF / 本地 HTML / http(s) 网址，可增删行批量；`outputMode`=file/print/both；`pages` 页码范围 1 开始，留空全部 |
| 加载等待 | `waitStrategy`、`extraWaitSec`、`idleSec`、`maxWaitSec` | 解决「DOM 加载完但异步数据/图片还没好就打印」；见下方说明 |
| 纸张与版式 | `paperSize`、`customWidth`、`customHeight`、`orientation`、`scaleFactor` | 纸张可选 A3/A4/A5/A6/Letter/Legal/Tabloid/自定义；自定义用毫米宽高；方向纵向/横向；缩放百分比 |
| 页边距 | `marginTop` / `marginBottom` / `marginLeft` / `marginRight` | 单位毫米，默认 10 |
| 页眉 / 页脚 | `showHeaderFooter`、`header`、`footer` | 开启后页眉（表头）与页脚文字才会打印 |
| 打印机与输出 | `deviceName`、`color`、`printBackground`、`duplexMode`、`silent` | 设备名留空用系统默认；双面 simplex/shortEdge/longEdge；静默打印不弹对话框 |

- **任务模型**：一条任务 = 一个「来源 → 保存文件地址」（`ExportTask { source, output }`），批量就是多条任务。GUI 以可增删行的表格呈现，每行左边来源、右边保存地址，各自可浏览选择；保存地址即完整路径（目录 + 文件名），自动补 `.pdf`。解析逻辑在 `tools/pdf-print/sources.ts`（纯函数，双端共用）。
- **保存为文件**（`outputMode=file/both`）用 `webContents.printToPDF`，纸张/边距/页眉页脚/页码全部落地到输出文件；每条任务存到自己的保存地址。边距与自定义纸张按英寸换算（`1in = 25.4mm`），页码 1-based 字符串直接透传，页眉页脚文本包成 HTML 模板（支持 `{page}`/`{total}`/`{date}`/`{title}` 占位符）。
- **批量**：逐条任务各导出一个 PDF 到各自保存地址，互不覆盖。网页来源需联网，加载失败会按来源给出明确错误。
- **物理打印**（`outputMode=print/both`）用 `webContents.print`，边距按 micron 换算（`1mm = 1000`），页码解析成 0-based `pageRanges` 区间。`both` 模式先存文件再把排版后的文件送打印。
- **页面就绪判定**（`electron/main/page-ready.ts`）：`loadURL` 的 `did-finish-load` 只代表 DOM load，异步数据/图片/字体可能还没好。默认 `waitStrategy=networkidle` 在页面内轮询 `readyState=complete` + 图片 + `document.fonts.ready` + 资源加载静默 `idleSec` 才算就绪，再额外等 `extraWaitSec` 秒（即「加载完成后延迟几秒再打印」）。全程 `maxWaitSec` 兜底超时，防止长轮询/动画页面卡死。本地文件可用 `dom` 策略、调试时可用 `none` 直接打印。
- **批量稳定性**：整个批量过程只创建**一个**隐藏窗口，逐个 `loadURL` 切换来源；反复新建/销毁窗口会导致第二个来源 `ERR_FAILED`。加载统一用默认 session（独立 partition 无法加载 `file://` PDF 与部分内网 URL）。已实测「本地 PDF + http(s) 网页」混合批量导出，均成功产出 5 页 A4、网页异步数据完整。

构建后 `dist/dist-cli/cli.mjs` 带 shebang，`npm link` 后可直接作为 `electron-toolkit` 命令使用。

## 构建与打包

```bash
npm run build:compile  # 只编译：类型检查 + vite（渲染/主/preload）+ CLI，不打包安装包
npm run build          # 编译 + 打当前平台安装包
npm run build:cli      # 只构建 CLI
npm run package        # 多平台打包脚本（见下）
```

### 同时导出 win / linux / mac × x64 / arm64 全平台包

**先说结论：一台机器做不到，必须用 CI 并行。** 两个硬限制：

1. **mac 包**（dmg/签名/公证）只能在 macOS 上打；
2. **原生模块** `@napi-rs/canvas` 是按平台预编译的 `.node`，在 Windows 上打出的 mac/linux 包会带错 `.node`，运行时直接崩。

所以正确做法是 **CI matrix**：三个平台的 runner 各打各的、各自装对应平台的原生模块，最后汇总到一个 release。本项目的 `.github/workflows/build.yml` 已经配好：

```bash
# 一键产出全部平台 × 全部架构：推一个 v* 标签即可
git tag v1.0.0 && git push origin v1.0.0
# CI 自动：windows/macos/ubuntu 三个 runner 并行 → 各打 x64/arm64/universal
#          → 汇总所有安装包到一个 GitHub Release（含 Release Notes）

# 或在 GitHub Actions 页面手动触发 workflow_dispatch，填 tag 参数
```

`electron-builder.json` 里每个平台都配了多架构，runner 上**不传 `--arch`** 就会把该平台全部架构一次打出：

| 平台 | 架构 | 产物格式 |
| --- | --- | --- |
| Windows | x64、arm64 | NSIS 安装器 + portable 免安装版 |
| macOS | x64、arm64、universal | dmg + zip（universal 是同时含两种架构的胖包） |
| Linux | x64、arm64 | AppImage + deb + tar.gz |

> 说明：Electron 官方从 v20 起已停止 32 位 x86（ia32）构建，所以「x86」现在即 x64（amd64）；「aarch」即 arm64。

### 本地打包（单平台）

`scripts/package.mjs` 只做两件事：编译 + 调 electron-builder。就一个可选参数 `--platform`：

```bash
npm run package                    # 打当前系统平台（全部架构）
npm run package -- --platform win  # 在对应系统上可指定平台；跨平台会提示走 CI
```

本机打不了其它平台（mac 要签名、原生模块按平台预编译），会直接提示用 CI，不做徒劳的跨平台尝试。

**原生模块**：`@napi-rs/canvas` 是按平台预编译的 N-API 包（`canvas-win32-x64-msvc`、`canvas-darwin-*`、`canvas-linux-*` 等），`npm install` 时按当前系统拉取对应包；打包配置里关闭了 `npmRebuild`（N-API 无需针对 Electron 重编译），并用 `asarUnpack` 把 `*.node` 放到 `app.asar.unpacked`，避免运行时找不到原生模块。

**镜像**：脚本默认设置 `ELECTRON_BUILDER_BINARIES_MIRROR`（nsis 等工具）和 `ELECTRON_MIRROR`（Electron 本体）走 npmmirror；如需覆盖，在环境变量里设同名值即可。

产物位于 `dist/release/<version>/`，Windows 产出 x64/arm64/通用 NSIS 安装包 + portable 免安装版，mac 产出 dmg/zip，Linux 产出 AppImage/deb。

图标、程序名、默认安装目录等打包配置详见 [docs/packaging.md](docs/packaging.md)；本地 HTTP 服务配置与接口详见 [docs/http-server.md](docs/http-server.md)，接口调试方法见 [docs/http-api-debug.md](docs/http-api-debug.md)；可复用的 IPC 代码库见 [ipc-kit/README.md](ipc-kit/README.md)。

### 构建产物目录

所有构建产物统一收在项目根的 `dist/` 下，不污染根目录：

```
dist/
  dist/            前端资源（index.html + assets）
  dist-electron/   主进程 + preload
  dist-cli/        CLI 脚本
  release/         安装包
```

## 架构

核心设计：**工具逻辑与调用入口解耦**。每个工具实现一次，界面和命令行共用。

```
tools/                      核心层（纯 Node，不依赖 Electron 窗口）
  core/
    types.ts                Tool / ParamDef / ToolContext 等公共类型
    pdf.ts                  PDF 渲染、页码解析（pdfjs-dist + @napi-rs/canvas）
    files.ts                路径与文件工具
    host.ts                 宿主能力注入点（打印等需要窗口的能力）
  registry.ts               工具注册表：新增工具在这里登记一行
  pdf-crop/                 每个工具一个目录
    manifest.ts             元信息 + 参数定义（纯数据，渲染进程可见）
    handler.ts              run(params, ctx) 实现
  pdf-split/ pdf-merge/ pdf-print/ ...
    pdf-print/
      options.ts              纸张尺寸表、单位换算、页眉页脚模板
      sources.ts              任务模型（来源→保存地址）、来源识别、批量解析（纯函数）

electron/main/              主进程
  index.ts                  建窗口、注入宿主能力、注册 IPC
  ipc.ts                    统一 IPC：tool:list / tool:invoke / tool:preview / file:*
  print.ts                  打印实现（隐藏窗口 + printToPDF/print）
  page-ready.ts             页面就绪判定（页面内轮询资源静默 + DOM/图片/字体 + 兜底超时）
electron/preload/           收窄后的 window.api
cli/index.ts                命令行入口：从注册表动态生成子命令（commander）
src/                        渲染进程（Vue 3 + vue-router）
  api.d.ts                  window.api 类型声明（preload 暴露的 API）
  ipc.ts                    invokeApi 包装：调用前把参数 JSON 净化，剥离 Vue Proxy
  views/HomeView.vue        工具箱首页（读 tool:list 动态生成卡片）
  views/ToolView.vue        工具页，按 view 字段分发到通用表单或专用界面
  views/PdfCropView.vue     区域切图专用界面（PDF 预览 + 拖拽框选）
  components/ParamField.vue 根据 ParamDef 动态渲染表单控件
  components/TaskTable.vue  导出任务表格（可增删行的「来源→保存地址」映射）
```

> **踩坑记录**：`window.api.invoke` 的入参必须在**渲染侧**先 `JSON.parse(JSON.stringify(params))` 转成纯数据（见 `src/ipc.ts` 的 `invokeApi`），再调用 preload 暴露的方法。原因是 `contextBridge` 暴露的方法在跨边界时就会用结构化克隆传递参数，Vue `reactive/ref` 里的 Proxy 会在**进入 preload 函数之前**就抛 `An object could not be cloned.`——把净化逻辑放在 preload 函数体内无效。所有视图统一走 `invokeApi`，不要直接调用 `window.api.invoke`。

### 数据流

- **界面**：Vue 表单 → `window.api.invoke(id, params)` → IPC → 注册表 → `tool.run()` → 进度/结果回推
- **命令行**：commander 解析 → 注册表 → `tool.run()` → stdout
- **可视化预览**：`window.api.preview()` 复用核心渲染能力，保证「界面框选看到的」与「最终导出的」是同一套渲染结果

## 新增一个工具（3 步）

1. 在 `tools/` 下建目录，写 `manifest.ts`（元信息 + 参数定义）和 `handler.ts`（`run` 实现）
2. 在 `tools/registry.ts` 的 `manifests` 和 `tools` 两个数组各加一行
3. 需要专用界面时，在 `src/views/` 写组件，并在 `manifest.ts` 里指定 `view`；否则自动用通用动态表单

完成后：首页卡片、CLI 子命令、参数表单都会自动生成，无需改动主流程、IPC 或 preload。

## 参数类型

`ParamDef.type` 决定界面控件与 CLI 选项的解析方式：

`string` / `textarea`（多行）/ `tasks`（任务表格：来源→保存地址）/ `number` / `boolean` / `file`（文件选择）/ `dir`（目录选择）/ `select`（下拉）/ `json` / `pages`。

一份参数定义同时驱动：GUI 表单渲染、CLI 选项、必填校验。

## 备注

- PDF 渲染/切图在 Node 主进程完成（`pdfjs-dist` + `@napi-rs/canvas`），无需在渲染进程引入 pdf.js。
- 打印（含保存为文件）依赖 Electron 窗口，命令行环境下会给出友好提示，CLI 主要用于查看/校验参数定义；其余工具命令行与界面完全等价。
- 打包时第三方依赖保持 external，由 electron-builder 从 `node_modules` 打包进应用。
