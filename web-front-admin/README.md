# 前后端管理系统 - 管理后台

Vue 3 + TypeScript + Vite + Ant Design Vue 4 管理端前端。

## 技术栈

- Vue 3.4+
- Vite 5
- TypeScript
- Ant Design Vue 4
- Pinia / Vue Router 4 / Axios / Dayjs

## 开发

```bash
cd web-front-admin
npm install
npm run dev
```

默认访问：http://localhost:5173

开发服务器将 `/api` 代理到 `http://127.0.0.1:8080`。

## 构建

```bash
npm run build
npm run preview
```

## 认证说明

- 登录接口：`POST /api/sys/login`
- 权限接口：`GET /api/sys/permission/getUserPermissionByToken`
- 请求头：`Authorization: Bearer <token>`
- 登录态存 **sessionStorage**（只对当前标签页有效，关闭标签页即失效）：
  - `admin_ACCESS_TOKEN` —— accessToken
  - `admin_REFRESH_TOKEN` —— refreshToken，accessToken 过期时用它自动续期并重放原请求
- 偏好类设置（记住账号、网盘上次目录、阅读器主题与音量等）仍在 localStorage，不随标签页关闭销毁
