# 前后端管理系统 · 通用前端骨架 (web-front)

Vue 3 · TypeScript · Vite · Ant Design Vue 4  
与 `web-front-admin` 并列的第二个前端，只保留通用骨架（登录 / 布局 / 路由 / 请求 / 状态），不含具体业务页面。

## 启动

```bash
cd web-front
npm install
npm run dev
```

默认：`http://127.0.0.1:4001`（代理 `/api` → 后端 `8080`）

当前路由守卫默认**不强制登录**，便于先看骨架；接好鉴权后把 `src/router/guard.ts` 里 `ENFORCE_AUTH` 改为 `true`。

## 目录

```
src/
  api/          # auth（登录 / 用户信息 / 退出）
  layouts/      # BasicLayout（顶栏 + 内容区）
  views/
    home/           # 骨架说明首页
    login/          # 登录页
    exception/      # 404
  stores/user.ts    # Pinia 用户状态
  utils/            # request（axios）/ auth（token）
  router/           # 路由表 + 守卫
  styles/global.css # --app-* 样式变量
```

## 扩展方式

1. 在 `src/views/` 下新增业务页面，并在 `src/router/index.ts` 注册路由
2. 在 `src/api/` 下按模块新增接口封装，统一通过 `utils/request.ts` 发起请求
3. 需要菜单/按钮权限时，参考 `web-front-admin` 的动态路由与权限指令实现

管理端入口见 [web-front-admin/README.md](../web-front-admin/README.md)，后端接口文档：`http://127.0.0.1:8080/api/swagger-ui.html`。
