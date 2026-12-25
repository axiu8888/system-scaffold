# Electron 打包配置说明

打包配置集中在 `electron-builder.json`，窗口图标/标题在 `electron/main/index.ts` 和 `index.html`。

## 1. 图标

electron-builder 默认读取 **`build/icon.png`**，自动为各平台生成所需格式（Windows `.ico`、macOS `.icns`、Linux PNG）。

当前图标由 `public/logo.svg` 渲染生成：

- `build/icon.png` — 1024×1024，打包用（安装包、任务栏、卸载程序图标）
- `public/icon.png` — 同一张图，窗口运行时图标（`BrowserWindow.icon`）

**更换图标**：替换 `build/icon.png`（≥512×512，建议 1024×1024）和 `public/icon.png` 即可，不用改配置。若要显式指定，可在 `win`/`mac`/`linux` 下分别配 `icon` 字段。

> 注意：Windows 的 `BrowserWindow.icon` 不支持 svg，所以窗口图标必须用 png/ico。

## 2. 程序名

程序名分散在几处，改动时保持同步：

| 位置 | 字段 | 作用 |
| --- | --- | --- |
| `electron-builder.json` | `productName` | 安装包显示名、默认安装目录名、exe 名、ProductName |
| `electron-builder.json` | `appId` | 应用唯一标识（注册表/系统识别用，反向域名格式） |
| `electron-builder.json` | `artifactName` | 安装包文件名模板（支持 `${productName}` `${version}` `${arch}` `${ext}`） |
| `electron-builder.json` | `nsis.shortcutName` / `uninstallDisplayName` | 桌面/开始菜单快捷方式名、卸载列表显示名 |
| `electron/main/index.ts` | `BrowserWindow.title` | 窗口标题栏 |
| `index.html` | `<title>` | 网页标题（开发模式标签页/窗口标题） |

## 3. 默认安装目录（Windows NSIS）

electron-builder **没有** `installDirectory` 这种直接配置字段，默认目录由 `perMachine` 和 `productName` 决定：

| 配置 | 默认安装目录 |
| --- | --- |
| `perMachine: false`（当前） | `%LOCALAPPDATA%\Programs\Electron 工具箱`（当前用户，无需管理员权限） |
| `perMachine: true` | `C:\Program Files\Electron 工具箱`（所有用户，需管理员权限） |

相关 `nsis` 字段：

- `oneClick: false` — 使用辅助安装向导（显示目录选择页）；`true` 则一键安装、不显示目录页
- `allowToChangeInstallationDirectory: true` — 允许用户修改安装目录（必须 `oneClick: false`）
- `selectPerMachineByDefault: true` — 辅助安装时默认选中「所有用户」
- `perMachine: true` + `oneClick: false` — 安装时弹出「为本人/为所有用户」选择页

**想固定到自定义目录**（如 `D:\Tools\ElectronToolkit`）：NSIS 没有现成字段，需写自定义 `.nsh` 脚本用 `nsis.include` 引入，在 `preInit` 宏里设置 `$INSTDIR` / 写注册表 `InstallLocation`。一般不建议，交给用户自选更稳妥。

## 4. 其它常用项

- `directories.output` — 安装包输出目录，当前 `dist/release/${version}`
- `files` — 打进 asar 的文件（当前 `dist/dist`、`dist/dist-electron`、`dist/dist-cli`）
- `asarUnpack` — 需要从 asar 里解包出来的原生模块（`**/*.node`）
- `nsis.createDesktopShortcut` / `createStartMenuShortcut` — 桌面/开始菜单快捷方式
- `nsis.deleteAppDataOnUninstall` — 卸载时是否删除应用数据

## 5. 打包命令

```bash
npm run package                    # 打当前平台（全架构）
npm run package -- --platform win  # 指定平台（本机只支持当前系统）
```

全平台（win/mac/linux × x64/arm64/universal）推 `v*` 标签触发 CI，见根目录 README。
