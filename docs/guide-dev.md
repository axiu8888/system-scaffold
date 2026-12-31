# 本地开发指南

## 环境

| 组件 | 版本要求 |
|------|----------|
| JDK | 21 |
| Gradle | 8.14+（推荐使用 `backend/gradle-local.bat` 或本机 `D:\develop\env\gradles\8.14`） |
| Node.js | 18+（前端） |
| PostgreSQL | 14+ |
| Redis | 6+ |

## 后端模块

```
backend/
├── settings.gradle          # include :app, :base:core
├── build.gradle             # 统一版本（Boot 3.2.5 等）
├── app/                     # 业务与启动入口 com.hsrg.system.Application
└── base/core/               # 基础能力（@EnableSwaggerApi、@EnableHttpLoggingHandler 等）
```

常用命令（在 `backend/` 下）：

```bash
gradle-local.bat :app:compileJava
gradle-local.bat :app:bootRun
```

配置文件：

- `app/src/main/resources/application.yml` — 公共配置  
- `app/src/main/resources/application-dev.yml` — 开发覆盖（如有）

关键配置项：

```yaml
system.security.jwt.header: Authorization   # Bearer Token
system.security.super-admins: [admin]
system.recycle.retain-days: 60
spring.aop.http-logging.print: true       # 请求日志
```

## 前端

```bash
cd web-front-admin
npm install
npm run dev
```

- 开发代理一般指向 `/api` → 后端 `8080`  
- 请求头：`Authorization: Bearer <token>`
- 登录态存储：后台 `web-front-admin` 用 **sessionStorage**（`admin_ACCESS_TOKEN` / `admin_REFRESH_TOKEN`，关标签页即失效）；前台 `web-front` 用 localStorage（`web_token` / `web_refresh_token`）。偏好类设置（记住账号、网盘目录、阅读器设置）两边都留在 localStorage。
- accessToken 过期时前端自动用 refreshToken 调 `GET /api/sys/token/refresh` 续期并重放原请求，refreshToken 也失效才退出登录（详见 `src/utils/session.ts`）
- 路由由登录后菜单动态生成
- 布局：两个前端均为「左侧菜单 + 右侧内容」的侧边栏布局（`src/layouts/BasicLayout.vue`，`a-layout-sider` + `a-menu` 左，内容区在 `a-layout-content` 中渲染 `<router-view />`）。web-front 沿用浅色主题，菜单经 `collectNav` 过滤隐藏父级与页面内 Tab，只展示已实现页面（首页、患者管理）。患者管理是 Tab 容器（`tabgroup`），其下三个逻辑菜单 Tab 由配置驱动，见下文「患者管理（逻辑菜单示例）」。

### 菜单打开方式

菜单管理中通过「打开方式」配置，**不必手写 iframe 组件路径**：

| 打开方式 | 填写 | 落库约定 | 运行时 |
|----------|------|----------|--------|
| 内部页面 | 路由 path + 下拉选页面 | `url`=path，`component`=如 `system/UserList`，`internal_or_external=false` | 动态路由进 `src/views/**` |
| 外链跳转 | `https://...` | `url`=完整地址，`component` 空，`internal_or_external=true` | 新窗口打开，不注册路由 |
| 内嵌页面 | `https://...` | `url`=完整地址，`component=system/Iframe`，`internal_or_external=false` | 路由 `/iframe/{菜单id}`，iframe 加载；目标站若禁嵌套可能空白 |

父级目录选「内部页面」+ 页面 `RouteView` 即可。改菜单后需重新登录或重新拉权限。

### 多端权限与元素类型

菜单管理里的「归属端」决定权限项下发到哪个前端，「类型」决定它如何呈现。完整设计见 [rbac-design-v2.md 5.5](rbac-design-v2.md)。

| 归属端 | 前端 | 登录时 `targetApp` |
|--------|------|--------------------|
| `all` | 所有端 | — |
| `web` | web-front | `web`（前端登录时固定注入） |
| `web_admin` | web-front-admin | `web_admin`（缺省） |
| `mobile` | 手机端（预留） | `mobile` |

- 超管同样按归属端裁剪，web 菜单不会被带到后台。
- `menu_type='tab'`（页面内 Tab）在菜单管理中按「权限码」配置，不填路由与页面；前端用它控制页签显隐，不进导航。
- web 端菜单统一挂在隐藏父级「前端系统」（`hidden=true`、`target_app='web'`）下：后台权限树可见、web 顶部导航不显示父级，前端递归扁平化其子项（首页、患者管理）。多端隔离靠 `target_app` 字段，不依赖此父级。
- web-front 的患者管理已改为 **Tab 容器 + 逻辑菜单**：父菜单 `w02patient...`（`menu_type='tabgroup'`，`url='patient'`，访问路径 `/tab-group/patient`），其下三个 `logic` 子菜单分别对应住院 / 出院 / 门诊，权限码 `sys:logic:patientInpatient/patientOutpatient/patientClinic`。三个 Tab 共用一张 `biz.biz_patients` 表，靠逻辑菜单的 `fixed_filter`（`{"patient_type":"..."}`）自动隔离数据；详见下文「患者管理（逻辑菜单示例）」。

### 列表查询：双向绑定 + 输入即查询（强制约定）

**web-front 与 web-front-admin 的所有列表查询必须满足：查询条件用 `v-model` 双向绑定，用户输入或选择后自动发起查询，不要求点击「查询」按钮。** 新增列表页面一律按此实现，查询表单不再提供「查询」按钮，只保留「重置」。

统一实现：两个前端各有一份 `src/utils/useAutoQuery.ts`（实现相同），基于 `watch` + 300ms 防抖：

```vue
<a-form :model="query" layout="inline">
  <a-form-item>
    <a-input v-model:value="query.keyword" placeholder="关键字（输入即查询）" allow-clear />
  </a-form-item>
  <a-form-item><a-button @click="resetQuery">重置</a-button></a-form-item>
</a-form>
```

```ts
import { useAutoQuery } from '@/utils/useAutoQuery'

function handleSearch() {
  pagination.current = 1 // 条件变化必须回到第一页
  loadData()
}
const triggerSearch = useAutoQuery(query, handleSearch) // query 可为 reactive 对象或 ref
function resetQuery() {
  query.keyword = ''
  triggerSearch() // 与 watch 共用防抖计时器，不会重复请求
}
```

规则：

| 场景 | 做法 |
|------|------|
| 输入框 / 下拉框 / 日期等条件 | `v-model` 绑定查询对象，交给 `useAutoQuery` 自动触发；下拉框无需再写 `@change` |
| 重置 | 清空条件后调用 `useAutoQuery` 返回的 `trigger`，不要直接调加载函数（避免重复请求） |
| 翻页、改每页条数 | 直接调加载函数，不经 `useAutoQuery`（不应把页码重置为 1） |
| Tab 切换 | 直接调加载函数；如需同步清空条件，清空后调用 `trigger` |
| 纯本地过滤的树（如权限树） | 用 `computed` 实时过滤即可，不重复请求后端；可用 `useAutoQuery` 自动展开命中分支 |
| 后端树查询（如机构树） | 同样防抖自动请求；命中节点保留子树、未命中节点仅保留祖先链的逻辑不变 |

已应用页面：

- web-front-admin：用户、角色、菜单权限、机构、字典、调度任务、回收站
- web-front：患者管理（住院 / 出院 / 门诊 Tab，由逻辑菜单配置驱动）

## 字典默认项

字典可以指定一个「默认项」，并用开关控制是否生效。开启后，凡是用这个字典渲染表单的地方，
新建时该项会被自动选中（如「性别」字典把「男」设为默认项并开启开关 → 新增用户时性别默认为「男」）。

### 数据与接口

| 项 | 说明 |
|---|---|
| `sys_dict.default_item_id` | 默认字典项 ID，指向 `sys_dict_item.id` |
| `sys_dict.use_default` | 开关；`true` 才生效 |
| `GET /sys/dict/getDictItems/{dictCode}` | 返回 `{ items, useDefault, defaultItemId, defaultValue, defaultText }` |
| `PUT /sys/dict/setDefault` | 参数 `dictId` / `defaultItemId` / `useDefault`；按钮权限 `sys:dict:default` |

- `useDefault=false` 时默认项**保留**但不下发生效，重新打开开关即可恢复；
- 默认项被**停用或删除**时后端自动清空 `default_item_id` 并关掉开关，避免指向一个取不到值的 id；
- 默认项必须属于该字典且处于启用状态，否则接口报错。

### 前端接入

`src/api/dict.ts` 的 `fetchDictOptions(dictCode, asNumber)` 返回 `{ options, defaultValue }`，
`defaultValue` 只有在字典自己开了「默认项」时才有值，用它预填表单初始值即可：

```ts
const { options, defaultValue } = await fetchDictOptions('sex')
sexOptions.value = options
sexDefault.value = defaultValue as number | undefined   // 表单 emptyForm() 里用它
```

已接入：用户（性别 / 状态 / 用户类型）、机构（机构类型）、菜单权限（菜单类型）。

## 包结构约定（后端业务）

```
com.hsrg.system.modules.<域>/
  controller/
  service/ + service/impl/
  mapper/
  entity/
  dto/   # 可选
```

当前域：`system`、`recycle`、`quartz`、`patient`（web-front 业务表放 `biz` schema，如 `biz.biz_patients`；后台表用 `sys_` 前缀放 `public`）、`dyntable`（动态数据表管理）、`logicmenu`（配置驱动的通用 CRUD 逻辑菜单）。

## 动态数据表管理

后台菜单「系统管理 → 数据库管理」（路由 `/system/database`）是一个容器页，当前含「数据表」Tab，后续可扩展「数据库实例」「备份恢复」等 Tab。数据表 Tab 提供：schema 选择与新建、**受保护 schema 只读**、表结构浏览、SQL 预览/拷贝，以及创建表、编辑表（加/删字段、加/删索引、改注释）、粘贴 DDL 解析回填。容器页在 `views/system/DatabaseManager.vue`，数据表 Tab 是 `views/system/TableManager.vue`。

### 配置

```yaml
system:
  dyntable:
    enabled: true        # 总开关，false 时相关接口全部不可用
    read-only: false     # true=仅预览不执行 DDL；false=允许建表/改表
    dialect: postgresql  # 元数据方言标识，当前仅 postgresql
    protected-schemas:   # 受保护 schema：可看不可改；系统 schema 自动保护
      - public
```

- `protected-schemas`：列在此处的 schema（以及 `pg_*` / `information_schema`）在界面上标记「只读」，禁止建表/改表/删表；`public` 默认受保护，避免误碰 `sys_*` / `hs_*` 系统表。
- 新建 schema 走接口 `POST /sys/dyntable/schema`，创建后即刻可编辑，无需改配置。
- `read-only: true` 是总的安全闸：此时所有写接口拒绝执行，但预览/拷贝 SQL 仍可用。

### 方言抽象（可扩展多数据库）

当前只实现了 PostgreSQL，但已按方言模式做好抽象，新增数据库无需改动 service 与前端：

| 层 | 职责 | 类 |
|---|---|---|
| 接口 | 定义元数据采集 + 类型映射 + DDL 生成 + 标识符引用 | `modules/dyntable/dialect/MetadataDialect` |
| 实现 | PG 系统目录查询（`information_schema`/`pg_catalog`）、双引号标识符、PG DDL | `PostgreSqlMetadataDialect`（`id=postgresql`） |
| 选择 | 按 `system.dyntable.dialect` 从容器挑选实现 | `MetadataDialectResolver` |
| 编排 | 白名单/标识符校验 + 结果组装，不感知数据库 | `DynTableServiceImpl` |

**新增一种数据库（例如 MySQL）的步骤：**

1. 新增 `MysqlDialect implements MetadataDialect`，`id()` 返回 `mysql`，实现元数据查询（走 `information_schema.statistics` / `TABLE_COMMENT` 等）、反引号引用、MySQL DDL；
2. 新建对应的 `MysqlDynTableMapper` + XML（或复用 mapper 接口用 MyBatis `databaseId` 区分 SQL）；
3. `build.gradle` 加该库 JDBC 驱动；
4. 把配置 `system.dyntable.dialect` 改为 `mysql`。

service、Controller、前端均无需改动。

### 实现要点

- 元数据全部来自当前数据库系统目录（PostgreSQL 为 `information_schema` / `pg_catalog`），不自建元数据表，保证与真实结构一致。
- 数据访问走 MyBatis-Plus 体系：`DynTableMapper` 接口 + `resources/mapper/DynTableMapper.xml`（与 `SysPermissionMapper` 同风格），SQL 全部归拢在 XML，service 只做业务编排；系统目录查询不对应业务实体，故直接用 VO 承载结果，不套 `BaseMapper`。
- 表注释用 `obj_description`、字段注释用 `col_description` 读取（对应 `COMMENT ON`）。
- 「建表 SQL」由当前结构反推生成（含主键、默认值、注释、索引），主键索引 `*_pkey` 不重复输出。
- 所有标识符（schema / 表名）经白名单 + 正则 `^[A-Za-z_][A-Za-z0-9_]*$` 双重校验，查询参数一律绑定，杜绝注入。

### 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/dyntable/schemas` | 全部 schema 列表（含表数量、是否可编辑） |
| GET | `/sys/dyntable/tables?schema=&keyword=` | 表列表，keyword 输入即查询 |
| GET | `/sys/dyntable/detail?schema=&table=` | 表详情 + 反推的建表 SQL |
| GET | `/sys/dyntable/column-types` | 可选字段类型下拉 |
| POST | `/sys/dyntable/table/parse` | 解析粘贴的建表 SQL 为表单结构（不执行，基于 JSqlParser） |

> 粘贴 DDL 的解析使用 **JSqlParser**（`com.github.jsqlparser:jsqlparser`，已在 `build.gradle` 显式声明版本 4.6），支持带引号标识符、`GENERATED ... AS IDENTITY`、`COMMENT ON` 等；类型别名归一化仍由方言层处理。DDL 执行时的语句拆分保留手写按分号切分，避免 JSqlParser 重新序列化改写 SQL。
>
> 「SQL 预览」及执行确认弹窗的 SQL 使用 **highlight.js**（`highlight.js@^11`，仅按需注册 sql 语言）做语法高亮，统一封装在 `components/SqlCode.vue`。
| POST | `/sys/dyntable/schema` | 新建 schema |
| POST | `/sys/dyntable/table/preview` | 预览建表 SQL（含回滚） |
| POST | `/sys/dyntable/table` | 创建表 |
| POST | `/sys/dyntable/table/alter/preview` | 预览改表 SQL（含回滚） |
| PUT | `/sys/dyntable/table` | 编辑表结构 |
| POST | `/sys/dyntable/table/drop/preview` | 预览删除表（含反推的回滚建表 SQL） |
| DELETE | `/sys/dyntable/table` | 删除表（危险操作，级联，事务内执行） |
| POST | `/sys/dyntable/table/rename/preview` | 预览表改名（含回滚 SQL） |
| PUT | `/sys/dyntable/table/rename` | 表改名（事务内执行） |

### 视图（普通 / 物化）与函数

「数据库管理」的「视图」「函数」Tab 用于管理可编辑 schema 下的自建视图与只读 SQL 函数，页面为 `views/system/DbViewManager.vue`、`views/system/DbFunctionManager.vue`，接口如下：

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/dyntable/views?schema=&keyword=&kind=` | 视图列表；`kind=VIEW` / `MATERIALIZED_VIEW`，输入即查询 |
| POST | `/sys/dyntable/view/preview` | 预览创建/替换视图 SQL（含回滚） |
| POST | `/sys/dyntable/view` | 创建/替换视图（物化视图替换会先 DROP 再 CREATE） |
| POST | `/sys/dyntable/view/refresh` | 刷新物化视图，支持 `CONCURRENTLY` |
| POST | `/sys/dyntable/view/drop/preview` | 预览删除视图（含反推回滚 SQL） |
| DELETE | `/sys/dyntable/view` | 删除视图/物化视图（不带 CASCADE） |
| GET | `/sys/dyntable/functions?schema=&keyword=` | 函数列表（按参数签名区分重载） |
| POST | `/sys/dyntable/function/preview` | 预览创建函数 SQL（含回滚） |
| POST | `/sys/dyntable/function` | 创建函数 |
| POST | `/sys/dyntable/function/drop/preview` | 预览删除函数（含 `pg_get_functiondef` 回滚 SQL） |
| DELETE | `/sys/dyntable/function` | 按完整参数签名删除函数 |

安全边界（在 `DynDbObjectServiceImpl` 中统一实现）：复用动态数据表的总开关、只读模式与受保护 schema 规则；视图和函数体仅允许**单条只读 SELECT 查询**（JSqlParser 解析为 `Select` + 禁止多语句、禁止 `INTO`、禁止 `pg_sleep/pg_read_file/dblink/nextval` 等高权限或易失调用）；函数仅允许 `LANGUAGE sql` + `IMMUTABLE/STABLE`，参数与返回类型走白名单正则，杜绝任意 PL/pgSQL 执行。物化视图刷新数据会实际执行底层查询，大表请谨慎。

「视图」「函数」两个表单同时支持两种输入方式：① 只填元数据 + 单条 SELECT；② 直接粘贴完整的 `CREATE [OR REPLACE] [MATERIALIZED] VIEW ... AS SELECT ...` 或 `CREATE [OR REPLACE] FUNCTION ... LANGUAGE sql STABLE/IMMUTABLE AS $$ SELECT ... $$;` 语句（名称、参数、返回类型、易失性、`WITH [NO] DATA` 从 DDL 中解析并覆盖表单字段），解析后仍走同一套只读 SELECT 安全校验，不直接执行原始文本。

典型用法：在「视图」Tab 下创建 `biz.v_devices_bind_patient`（普通视图），即可在逻辑菜单中把该视图作为数据源，实现设备表按 `sn/type/status=1` 关联 `biz_device_bind` 与 `biz_patients` 显示患者姓名，无需改动逻辑菜单引擎：

```sql
SELECT d.*, p.name AS patient_name, b.id AS bind_id, b.status AS bind_status, b.bind_time
FROM biz.biz_devices d
LEFT JOIN biz.biz_device_bind b
  ON b.sn = d.sn AND b.type = d.type AND b.status = 1
LEFT JOIN biz.biz_patients p
  ON p.id = b.patient_id AND p.del_flag = 0;
```

### 新建表默认字段

「数据库管理」容器的「新建表默认字段」Tab 用于配置**新建表时的可选字段**（默认种子：create_by / create_time / update_by / update_time）。可增删字段、设置类型/长度/默认值/描述/排序、启用停用，以及勾选「默认选中」（新建表弹窗会自动勾选默认选中的预设，追加在自定义字段末尾）。页面为 `views/system/TableFieldDefaults.vue`，不再作为独立菜单。

四个 Tab 都是**可单独授权的元素权限**（`menu_type='tab'`、挂在 p10 下、不进侧边栏导航），权限码进入 `auth` 列表，前端用 `hasAuth(perms)` 控制 Tab 显隐（权限未加载时兜底显示）。在「角色管理」里给角色勾选/取消对应权限即可控制该 Tab 是否可见：

| Tab | 权限项 ID | 权限码 | 直达路径 |
|-----|-----------|--------|----------|
| 数据表 | `p12datatable00000000000000000000` | `sys:dyntable:tab:table` | `/system/database?tab=tables` |
| 视图 | `p13dbview00000000000000000000001` | `sys:dyntable:tab:view` | `/system/database?tab=views` |
| 函数 | `p14dbfunc00000000000000000000001` | `sys:dyntable:tab:function` | `/system/database?tab=functions` |
| 新建表默认字段 | `p11fieldpreset000000000000000000` | `sys:dyntable:tab:fieldpreset` | `/system/database?tab=field-presets` |

Tab 类型的 `url` 字段存「父页面路径 + `?tab=<key>`」：在菜单管理页可查看/复制，复制后直接访问即可打开并定位到对应 Tab；切换 Tab 时容器页 `DatabaseManager.vue` 会通过 `router.replace` 同步更新 URL 的 `tab` 参数，因此地址栏始终是 current Tab 的可分享链接。菜单管理页编辑 Tab 时允许填写该 url（Button 类型仍不需要 url）。

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/table-field-preset/list` | 分页查询默认字段 |
| GET | `/sys/table-field-preset/enabled` | 建表弹窗用：启用的默认字段（含默认选中） |
| POST | `/sys/table-field-preset/add` | 新增默认字段 |
| PUT | `/sys/table-field-preset/edit` | 编辑默认字段 |
| DELETE | `/sys/table-field-preset/delete` | 删除默认字段 |
| PUT | `/sys/table-field-preset/changeStatus` | 启用/停用 |

> 说明：接口路径 `/sys/table-field-preset/*`、表名 `sys_table_field_preset` 及前端 api 文件 `fieldPreset.ts` 为后端技术契约，保持 `preset` 命名不变，仅 UI 名称统一为「新建表默认字段」。

对应表 `sys_table_field_preset`，其建表与种子已包含在 `public.sql` / `init_rbac.sql` 中（以 `public.sql` 为准）。

### 写操作安全机制

- **三层校验**：功能开关 → schema 可编辑（受保护 schema 拒绝）→ 标识符正则 `^[A-Za-z_][A-Za-z0-9_]*$` + 长度 ≤63。
- **两步走**：所有写操作先调 `preview` 生成 SQL 与回滚 SQL，前端展示确认后才执行；删字段/删索引再弹危险确认。
- **事务**：建表/改表在事务内执行，SQL 按分号拆分逐条跑（感知字符串字面量内的分号），出错自动回滚。
- **类型白名单**：字段类型只能从 `supportedTypes()` 选，长度/精度有范围校验；默认值拒绝分号与注释符，杜绝注入。
- **注意**：DDL 由后端生成并拼接标识符，禁止前端传入任意 SQL。

### 后续阶段（规划，未实现）

DDL 变更审计表（谁在何时执行了什么 DDL）、建表前自动物理备份、多数据库方言（MySQL 等，按上文方言抽象扩展）。

## 逻辑菜单（配置驱动的通用 CRUD 列表）

逻辑菜单是「菜单管理」里的一种菜单类型（`menu_type='logic'`），不是独立入口：**在「系统管理 → 菜单管理」新建菜单时选「逻辑菜单」类型，菜单本体（名称/图标/父级/排序/归属端/授权）和「数据配置」在同一个弹窗里一起配置**。菜单本体存 `sys_permission`，数据配置存 `sys_logic_menu`，通过 `menu_id` 关联。这样逻辑菜单的顺序、父子层级、授权与普适菜单完全一致，不再有独立的「逻辑菜单管理」入口。

### 数据模型

| 表 | 说明 |
|---|---|
| `sys_permission` | 菜单本体（所有菜单共用）：logic 类型的 `component='logic/LogicDataView'`、`url='/logic/{code}'`、`perms='sys:logic:{code}'` |
| `sys_logic_menu` | 数据配置：`menu_id`(关联菜单本体) / `code` / `table_schema` / `table_name` / `pk_column` / `status` |
| `sys_logic_menu_column` | 列显示配置：字段/表头名/宽度/渲染类型(text/number/date/datetime/dict/relation/image/tag)/字典码/关联ID |
| `sys_logic_menu_query` | 搜索配置：字段/控件(input/select/date/date-range)/匹配方式(like/eq/gt/gte/lt/lte/range)/字典码 |
| `sys_logic_menu_relation` | 关联配置：本表外键字段 → 关联表.键.显示字段（列表 JOIN 显示名称、编辑用下拉） |

菜单类型字典 `menu_type` 含 `logic` 项；原独立菜单 p13 已删除。

### 配置流程（菜单管理页）

1. 「菜单管理 → 新增菜单」，类型选「逻辑菜单」→ 填名称/图标/父级/排序/归属端（web/admin/both→RBAC target_app）。
2. 弹窗下方出现「数据配置」区（`components/LogicDataConfig.vue`，4 步）：数据源（编码/schema/表/主键）→ 显示列 → 搜索条件 → 关联配置。
3. 保存：`SysPermissionController.add/edit` 存菜单本体（add 返回新 id）→ 前端用 code 生成 url/perms → 调 `/sys/logicMenu/configByMenuId` 存数据配置。
4. 删除 logic 菜单：`PermissionServiceImpl.delete` 级联调用 `logicMenuService.deleteByMenuId` 清理配置。

**配置接口** `/sys/logicMenu`：

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/configByMenuId?menuId=` | 按菜单本体ID取配置（含列/搜索/关联；null 表示未配置） |
| POST | `/configByMenuId` | 保存配置（菜单管理页联动，整体覆盖子表，事务） |
| GET | `/configByCode?code=` | 渲染页读取启用配置 |
| GET/PUT | `/publicSource` | public 数据源开关查询/切换（仅超管可切，按钮在菜单管理页工具栏） |

### 关键约定

- **职责分离**：菜单本体（名称/图标/父级/排序/归属端/授权）归 `sys_permission` + 菜单管理；数据配置（数据源/列/搜索/关联）归 `sys_logic_menu` + 数据配置区。
- **数据源安全**：`requireTableAllowed` 校验 schema/表标识符合法、表存在；`public` 作为数据源默认关闭，仅超管可通过 `publicSource` 开关开启。
- **字典复用**：渲染类型 `dict`、搜索控件 `select` 直接复用 `sys_dict`。
- **关联 id**：关联记录 id 由前端生成，保存时沿用，供列的 `relation_id` 引用不失效。

### 通用数据引擎与渲染

通用数据接口 `/sys/logicData`（挂 `@AopWebPointCut` 审计）：

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/list` | 分页查询（动态 SQL + 搜索 + 关联 JOIN + 排序） |
| POST | `/get` | 按主键查一条 |
| POST | `/add` / PUT `/edit` | 新增 / 编辑（字段白名单） |
| DELETE | `/delete` / `/deleteBatch` | 删除 / 批量删 |
| GET | `/relationOptions` | 关联字段下拉（key/display） |

**动态 SQL 安全模型**：表名/列名运行时确定，`LogicDataMapper` 用 `${sql}`（同 `DynTableMapper.executeDdl`）；service 层生成 SQL 时——标识符正则校验 `^[A-Za-z_][A-Za-z0-9_]*$`、值安全转义（字符串禁 `;`/`--`/`/*`、单引号翻倍、数字布尔直写、null→NULL）、写字段走配置白名单。关联用 `LEFT JOIN` 别名 `r0/r1...`，显示列取别名 `列名__label`。字典/关联渲染由前端按列配置完成。

**通用列表组件**：`views/logic/LogicDataView.vue`（admin + web-front 各一份）。动态渲染搜索表单（input/select/date/date-range）、表格列（text/number/date/dict/relation）、增删改弹窗（关联字段用下拉）。web-front 通过 `router/index.ts` 的通配路由 `logic/:code` 承载；admin 由动态路由生成器按 component 解析。

**注意**：web-front 新增了精简 `api/dict.ts`（复用后端 `/sys/dict/getDictItems/{code}`）供字典渲染。

### 固定过滤条件 `fixed_filter`（同一张表拆多个逻辑菜单）

`sys_logic_menu.fixed_filter` 是一段 JSON 对象（如 `{"patient_type":"inpatient"}`），由 `LogicDataServiceImpl` 在三类操作时强制应用：

| 操作 | 行为 |
|------|------|
| 查询 `list` | 把每个键值作为等值条件强制叠加到 WHERE（参数绑定、列名走标识符校验），用户无法绕过 |
| 新增 `add` | 固定列强制写入（忽略表单提交的同名值），如住院 Tab 新增自动带 `patient_type=inpatient` |
| 编辑 `edit` | 固定列加入只读集合，提交值被移除后覆盖为配置值，防止跨类型篡改 |

这样**一张表可以按固定维度拆成多个逻辑菜单**，每个菜单只看/只写自己的那一片数据，无需多个物理表。配置时注意把固定列（如 `patient_type`）的 `visible=false`、`editable=false`，避免出现在表单里。

### 患者管理（逻辑菜单示例）

web-front 的患者管理是「Tab 容器 + 三个逻辑菜单」的完整范例，展示如何把原先硬编码的多 Tab 页面改造为纯配置驱动：

- **数据表**：`biz.biz_patients`（原 `public.hs_patient` 改名迁入 `biz` schema），保留 `patient_type`（inpatient/outpatient/clinic）等字段与示例数据。
- **父菜单**：`w02patient...` 为 `menu_type='tabgroup'`，`component=system/TabGroupView`，`url` 填可读编码（如 `patient`），后端据此生成访问路径 `/tab-group/patient`；未填或旧格式回退到 `/tab-group/{id}`。
- **三个逻辑子菜单**（`parent_id` 均指向父菜单、`target_app='web'`）：

  | Tab | 权限项 ID | 权限码 | 逻辑菜单 code | `fixed_filter` |
  |-----|-----------|--------|---------------|----------------|
  | 住院患者 | `w02patabin...` | `sys:logic:patientInpatient` | `patientInpatient` | `{"patient_type":"inpatient"}` |
  | 出院患者 | `w02patabot...` | `sys:logic:patientOutpatient` | `patientOutpatient` | `{"patient_type":"outpatient"}` |
  | 门诊患者 | `w02patabcl...` | `sys:logic:patientClinic` | `patientClinic` | `{"patient_type":"clinic"}` |

- 后端 `PermissionServiceImpl.toFrontMenus` 把 tabgroup 的 children 整理成 `meta.tabs`，logic 子项从 `url=/logic/{code}` 解析出 `code`；前端 `TabGroupView.vue` 内嵌 `LogicDataView :code`，即可渲染每个 Tab 的列表/搜索/增删改。
- 列配置（姓名/性别/年龄/病历号/科室/床位/状态/入院日期/备注）与搜索条件（姓名、病历号、科室，输入即查询）都写在 `sys_logic_menu_column` / `sys_logic_menu_query`， gender/status 用 `display_style='tag'` + `style_config` 还原原来的彩色标签效果。
- 相关授权已给 `ROLE_ADMIN` 与前台角色 `ROLE_WEB`；前端静态路由 `logic/:code`、`tab-group/:code` 承载渲染，无需为具体业务新增前端代码。

> 数据库脚本 `public.sql`（全量快照）与 `init_rbac.sql`（幂等初始化）均已包含上述表、菜单、三份逻辑菜单配置及授权，执行任一脚本即可得到完整配置。普通管理页路径：菜单管理建 logic 菜单 → 下方「数据配置」填数据源 `biz.biz_patients`、列、搜索；固定过滤字段 `fixed_filter` 目前由 SQL 配置（管理页数据配置区暂未暴露输入框，需要时可在保存后手工 UPDATE 该列）。
