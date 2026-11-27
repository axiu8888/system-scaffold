# 接口与文档

## 访问地址

| 用途 | URL |
|------|-----|
| API 前缀 | `http://127.0.0.1:8080/api` |
| Swagger UI | `http://127.0.0.1:8080/api/swagger-ui.html` |
| OpenAPI JSON | `http://127.0.0.1:8080/api/v3/api-docs` |

## 鉴权

1. `POST /sys/login` 登录，响应中取 token  
2. 后续请求头：

```http
Authorization: Bearer <accessToken>
```

Swagger 右上角 **Authorize** 中填写 token（可带或不带 `Bearer ` 前缀，以页面提示为准；前端统一带 `Bearer `）。

## 统一响应

```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "result": { },
  "timestamp": 0
}
```

分页结果一般在 `result.records` / `result.total`。

## 分页参数

| 参数 | 说明 |
|------|------|
| `pageNo` | 页码，从 1 开始 |
| `pageSize` | 每页条数 |

## 文档注解

Controller / Entity 已补充 SpringDoc 注解（`@Tag`、`@Operation`、`@Parameter`、`@Schema`）。  
改接口后重启即可在 Swagger 中看到更新说明。

## 主要模块前缀

| 前缀 | 模块 |
|------|------|
| `/sys/login` 等 | 登录与会话 |
| `/sys/user` | 用户 |
| `/sys/role` | 角色 |
| `/sys/permission` | 菜单权限 |
| `/sys/org` | 机构 |
| `/sys/dict`、`/sys/dictItem` | 字典 |
| `/sys/job` | Quartz 调度任务 |
| `/sys/recycle` | 回收站 / 归档 |

更细的业务规则见 [rbac-design-v2.md](rbac-design-v2.md)。
