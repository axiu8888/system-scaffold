# ipc-kit · 可复用的 Electron IPC 代码库

零业务依赖、纯 TypeScript 的一套 IPC 基础设施，直接把 `ipc-kit/` 文件夹拷到其它 Electron 项目即可使用。

## 解决的实际问题

| 痛点 | 本库的做法 |
| --- | --- |
| 暴露整个 `ipcRenderer` 不安全、通道失控 | `contextBridge` 只暴露收窄后的 `invoke` / `on` / 文件 API |
| Vue `reactive/ref` 的 Proxy 传给 IPC 报 `An object could not be cloned` | 渲染侧 + preload 双端 JSON 净化（`toPlain`），在跨边界前剥离 Proxy |
| 通道名/参数/返回值各写各的、容易不一致 | 一份通道类型表驱动主进程、preload、渲染进程三端 |
| `on()` 监听容易忘记解绑、或 `removeListener` 传错引用导致泄漏 | 内部保存包装后的 listener 引用，`on()` 返回可直接调用的取消订阅函数 |
| 每个项目都要重写文件选择/保存对话框 | 内置 `kit:openFile` / `kit:openDir` / `kit:saveFile` / `kit:reveal` |
| 返回值里混入不可克隆对象 | 主进程 `handle` 和 `emit` 的返回值/payload 自动净化 |

## 文件说明

```
ipc-kit/
  types.ts      通道契约类型 + toPlain 净化函数（无 electron 依赖）
  main.ts       createMainKit + registerFileHandlers
  preload.ts    createPreloadApi / exposeIpcKit
  renderer.ts   createRendererKit（基于 window.api）
```

## 接入步骤（4 步）

### 1. 拷贝目录

把整个 `ipc-kit/` 拷到目标项目（如 `src/ipc-kit/` 或项目根 `ipc-kit/`）。

### 2. 定义通道表（一份类型驱动三端）

```ts
// channels.ts
import type { BuiltinInvokeMap } from './ipc-kit/types'

export type MyInvoke = BuiltinInvokeMap & {
  'user:get':   [{ id: string }, { name: string }]
  'user:save':  [{ name: string }, void]
}
export type MyEvent = {
  'user:progress': { percent: number }
}
```

约定：`MyInvoke` 的每一项是 `[请求参数, 返回值]`；无参数通道用 `undefined`。`MyEvent` 的每一项是事件 payload。

### 3. 主进程注册

```ts
// electron/main/ipc.ts
import { createMainKit, registerFileHandlers } from '../../ipc-kit/main'
import type { MyInvoke, MyEvent } from '../../channels'

export function registerIpc() {
  const kit = createMainKit<MyInvoke, MyEvent>()
  registerFileHandlers(kit)

  kit.handle('user:get', async (_event, { id }) => ({ name: `用户${id}` }))
  kit.handle('user:save', async (_event, { name }) => { /* ... */ })

  // 推送事件：kit.emit(win.webContents, 'user:progress', { percent: 50 })
  // 广播：kit.broadcast('user:progress', { percent: 50 })
}
```

### 4. preload 暴露

```ts
// electron/preload/index.ts
import { exposeIpcKit } from '../../ipc-kit/preload'
import type { MyInvoke, MyEvent } from '../../channels'

exposeIpcKit<MyInvoke, MyEvent>('api', (base) => ({
  getUser: (id: string) => base.invoke('user:get', { id }),
  saveUser: (name: string) => base.invoke('user:save', { name }),
  onProgress: (cb: (p: MyEvent['user:progress']) => void) => base.on('user:progress', cb),
}))
```

### 5. 渲染进程调用

```ts
// 可选：用 createRendererKit 获得带 Proxy 净化的 invoke/on
import { createRendererKit } from '../ipc-kit/renderer'
import type { MyInvoke, MyEvent } from '../channels'

const ipc = createRendererKit<MyInvoke, MyEvent>()
await ipc.invoke('user:get', { id: '1' })
const off = ipc.on('user:progress', p => console.log(p.percent))
off() // 取消订阅

// 内置文件 API（openFile / openDir / saveFile / reveal）
const file = await ipc.openFile({ title: '选择文件', filters: [{ name: 'PDF', extensions: ['pdf'] }] })
```

也可以在 Vue 组件里直接调用 preload 暴露的业务方法（如 `window.api.getUser(id)`），但**传参前必须先用 `toPlain` 净化**，否则 Vue Proxy 会触发 `An object could not be cloned`：

```ts
import { toPlain } from '../ipc-kit/types'
await window.api.saveUser(toPlain(form.value))
```

## 内置文件通道

| 通道 | 方法 | 说明 |
| --- | --- | --- |
| `kit:openFile` | `openFile(options?)` | 单选返回 `string`，`multi: true` 返回 `string[]`，取消返回 `''` / `[]` |
| `kit:openDir` | `openDir()` | 选择目录，取消返回 `''` |
| `kit:saveFile` | `saveFile(options?)` | 另存为，取消返回 `''` |
| `kit:reveal` | `reveal(file)` | 用系统默认程序打开文件 |

## 为什么必须在渲染侧净化

`contextBridge.exposeInMainWorld` 暴露的方法，参数在**进入 preload 函数之前**就会被 Electron 用结构化克隆传递一次。Vue `reactive/ref` 里的对象是 Proxy，V8 无法克隆，会在那一步直接抛 `An object could not be cloned.`——所以把净化逻辑只放在 preload 函数体内是**无效的**，必须在渲染侧调用前先 `toPlain`。本库的 `createRendererKit` 和 `preload` 双端都做了净化，双保险。
