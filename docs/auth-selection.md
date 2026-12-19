# goodsKill 登录 / 认证选型评估

> 范围：只读分析，不改代码、不提交。基于当前工作区 `main`（commit `1187aaf`）的源码。
>
> 定位：学习 / 演示项目，没有真实用户，不追求生产级严谨；评估重点是**技术演示价值**与**改造成本**。

## 0. 结论摘要

1. **现状不是 JWT，也不是 OAuth2**：当前是 `Sa-Token 不透明 token + Redis 会话 + 网关统一校验`。`LoginTokenVO.tokenType` 虽然写的是 `Bearer`，但前端实际发送的是自定义头 `access_token`，不是 `Authorization: Bearer`。
2. **OAuth2.0 技术可行**：Spring Boot 4 使用 Spring Security 7，Spring Authorization Server（SAS）已并入 Spring Security 7；`goodskill-auth` 是 servlet 应用，适合做授权服务器；网关是 reactive，适合做 JWT 资源服务器。注意 Boot 4 的 OAuth2 starter 已改名，落地前要确认依赖坐标。
3. **不建议全量替换 Sa-Token**。推荐**双轨制**：Sa-Token 继续作为运行态主链路；如确实需要标准协议演示，在 `goodskill-auth` 内加一个**隔离的 OAuth2.1 / OIDC 旁路 Demo**，不影响现有秒杀链路。
4. **如果做 OAuth2**：用 **authorization_code + PKCE**；不要做 password grant（OAuth 2.1 已移除，SAS 也不支持）；OIDC 可选，但既然目标是「登录」演示，建议开启 `openid` scope。`goodskill-auth` 已经是独立服务，**不需要再拆新的 auth-server**。`/api/auth/login` 保留为 legacy 兼容端点，不要硬包装成 OAuth2。
5. **不建议做**：外部 IdP 作为主线登录、把全部下游服务改成 resource server、为 OAuth2 新建微服务、密码模式、在网关全局同时启用 Sa-Token 与 Spring Security 两套过滤器。
6. **如果只做一件事**：先修当前链路的 3 个问题（`X-User-Id` 未透传、权限校验被注释、网关统一响应包装会破坏 OAuth2 响应），收益最高。

---

## 1. 当前登录链路

### 1.1 组件与职责

| 组件 | 职责 | 关键位置 |
|---|---|---|
| `goodskill-auth/auth-service` | 用户、角色、权限、BCrypt 密码校验；Sa-Token 登录会话、refresh token、登出 | `LoginController.java`、`AuthTokenFacadeImpl.java`、`UserServiceImpl.java` |
| `goodskill-gateway` | `/api/auth/**` 路由；Sa-Token 全局过滤器；白名单；尝试注入 `X-User-Id` | `GatewayConfiguration.java`、`SaTokenConfiguration.java` |
| `goodskill-ui`（管理端） | 登录页、localStorage 存 token、axios 拦截器、401 自动刷新 | `Login.vue`、`utils/auth.js`、`utils/request.js` |
| `goodskill-customer-ui`（顾客端） | 顾客登录、个人中心；**目前 `USE_MOCK = true`，登录走本地 mock，未真正调用后端** | `api/index.js`、`utils/request.js`、`stores/index.js` |
| Redis | Sa-Token 会话 / 临时 token 存储；auth-service 与 gateway 共用 | `goodskill-common-connection.yml`、两边 `pom.xml` |
| MySQL | `seckill.user`、角色权限表、`user_auth_account` | `goodskill-web/src/main/sql/seckill.sql`、Flyway 脚本 |

### 1.2 登录 / 刷新 / 登出链路

```
管理端浏览器
  └─ POST /api/auth/login {username, password}
       └─ Vite proxy → gateway :80
            └─ route /api/auth/**，StripPrefix=2
                 └─ auth-service POST /login
                      ├─ UserService.findByUserAccount(username)
                      ├─ BCryptPasswordEncoder.matches(password, encoded)
                      ├─ StpUtil.createLoginSession(userId)     → Redis 会话，返回 accessToken
                      ├─ SaTempUtil.createToken(userId, 604800) → Redis 临时 token，返回 refreshToken
                      └─ LoginTokenVO {accessToken, refreshToken, tokenType, accessExpireSeconds, refreshExpireSeconds}
  └─ 前端 localStorage 保存 token
  └─ 后续请求：请求头 access_token: <accessToken>
       └─ gateway SaReactorFilter → StpUtil.checkLogin() → 转发到下游
```

刷新：

```
POST /api/auth/refresh {refreshToken}
  └─ SaTempUtil.parseToken(refreshToken) → userId
       ├─ 查用户是否存在
       ├─ 创建新 accessToken
       ├─ 删除旧 refreshToken
       └─ 创建新 refreshToken（轮换）
```

登出：

```
POST /api/auth/logout {refreshToken}
  ├─ 删除 refreshToken
  └─ StpUtil.logout()
```

### 1.3 关键配置与行为

- Sa-Token 配置来自 Nacos 公共配置 `goodskill-common.yml:73-86`：
  - `token-name: access_token`
  - `timeout: 3600`（access token 默认 1 小时）
  - `is-concurrent: true`、`is-share: true`（同账号多地登录共用一个 token）
  - `token-style: simple-uuid`（不透明 UUID，不是 JWT）
- access token 通过 `StpUtil.createLoginSession(userId)` 创建，见 `AuthTokenFacadeImpl.java:22-24`。
- refresh token 通过 `SaTempUtil.createToken(userId, 604800)` 创建，见 `AuthTokenFacadeImpl.java:31-34`；默认 7 天，见 `AuthTokenProperties.java:10-15`。
- auth-service 与 gateway 都引入 `sa-token-*` 和 `sa-token-redis-jackson`，见 `goodskill-auth/auth-service/pom.xml:21-28`、`goodskill-gateway/pom.xml:76-85`。**登录强依赖 Redis**。
- `/api/auth/login`、`/api/auth/refresh`、`/api/auth/register` 在网关白名单中，见 `goodskill-gateway/src/main/resources/application.yml:93-105`。
- 网关只做 `StpUtil.checkLogin()`，权限校验被注释，见 `SaTokenConfiguration.java:45-53`。
- 下游服务没有 Spring Security / Sa-Token 过滤器，默认信任网关注入的 `X-User-Id`，见 `HeaderUtil.java:16-22`、`UserInfoUtil.java:13-17`。

### 1.4 前端存储与拦截器

管理端 `goodskill-ui`：

- 存储键：`accessToken`、`refreshToken`，并兼容旧键 `token`，见 `utils/auth.js:1-5`。
- 请求拦截器固定发送 `access_token` 头，见 `utils/request.js:72-83`。
- 401 时做单飞刷新（同一时刻只发一次 refresh），成功后重放原请求，失败则清空状态并跳转 `/login`，见 `utils/request.js:85-108`。
- 登录页判断 `response.data.code === 0`，保存 token 后跳转 dashboard，见 `Login.vue:25-42`。
- 路由守卫只检查 token 是否存在，不做角色/权限判断，见 `router/index.js:58-69`。

顾客端 `goodskill-customer-ui`：

- `USE_MOCK = true`，登录直接返回本地 mock 数据，见 `api/index.js:3-4`、`129-146`。
- 真实请求分支会调用 `/auth/login`，但当前不会走到。
- 请求拦截器同样发送 `access_token`，见 `utils/request.js:10-23`。
- 响应拦截器没有 401 刷新逻辑，只打印错误，见 `utils/request.js:31-45`。
- 用户 store 使用 `access_token` 键，见 `stores/index.js:55`、`64`。

### 1.5 角色 / 权限与第三方登录现状

- auth-service 内有完整的 RBAC 表和 `StpInterfaceImpl`，可以加载角色、权限，见 `StpInterfaceImpl.java:43-84`。
- auth-service 暴露 `/user/listUserPermission`、`/user/listUserRole` 给网关调用，见 `UserController.java:147-157`；网关侧有 `AuthWebClient` + `StpInterfaceImpl`，见 `AuthWebClient.java:21-35`、`goodskill-gateway/.../StpInterfaceImpl.java:22-33`。
- 但网关的 `StpUtil.checkPermission(path.value())` 被注释，见 `SaTokenConfiguration.java:52`。**RBAC 目前只是代码能力，没有真正在网关强制执行**。
- 第三方登录已有表和种子数据：`user_auth_account` 支持 `gitee`、`github`、`goodskill` 来源，见 `seckill.sql:264-280`；实体见 `UserAuthAccount.java:20-46`。但**没有 Controller / 登录流程使用它**，属于休眠骨架。

---

## 2. 现状问题清单（按影响排序）

| 级别 | 问题 | 证据 | 影响 |
|---|---|---|---|
| P0 | 网关注入 `X-User-Id` 的结果没有回写到 `ServerWebExchange` | `SaTokenConfiguration.java:48` 调用 `request.mutate().header(...)` 后未 `build()`，也未 `exchange.mutate().request(...)` | 下游 `UserInfoUtil.getUserId()` 很可能拿不到用户 ID；顾客端个人信息、订单列表、秒杀下单用户归属都会受影响 |
| P0 | 网关 `ResponseWrapperFilter` 会把所有 JSON 响应包装成 `Result` | `ResponseWrapperFilter.java:66-82`：不含 `code/msg/data` 的 JSON 会被 `Result.ok(...)` 包一层 | 如果 OAuth2 端点走网关，标准 token 响应、discovery、userinfo 都会被破坏，OAuth2 客户端无法解析 |
| P0 | 若给 auth-service 加 Spring Security，默认表单登录页 `/login` 会与现有 API `/login` 冲突 | `LoginController.java:75` 是 `POST /login`；Spring Security 默认登录页/登录处理也是 `/login` | 现有账号密码登录可能被 Security 过滤器拦截；必须自定义 `loginPage` / `loginProcessingUrl` 或用 `securityMatcher` 隔离 |
| P1 | 网关权限校验被注释 | `SaTokenConfiguration.java:52` | 所有登录用户都可访问管理端接口；RBAC 演示价值没有发挥 |
| P1 | 网关统一响应包装会破坏非 `Result` 协议 | 同上，`ResponseWrapperFilter.java:66-82` | 未来接 OAuth2、Actuator 自定义端点、第三方回调时要逐个排除 |
| P1 | 前端 token 键与请求头不统一 | 管理端 `auth.js:1-5` 用 `accessToken`，请求头 `request.js:78` 用 `access_token`；顾客端 store 用 `access_token` | 迁移到 `Authorization: Bearer` 或 JWT 时容易漏改；新前端接入成本增加 |
| P1 | 顾客端登录是 mock | `api/index.js:3-4`、`129-146` | “两个前端都走 `/api/auth/**`”目前只对管理端成立；顾客端真实链路未验证 |
| P1 | `tokenType` 写 `Bearer`，实际不是标准 Bearer 用法 | `LoginController.java:116`、`request.js:78` | 对接标准 OAuth2 resource server / 第三方客户端时会误导 |
| P1 | auth-service 监听 19081，服务本身没有鉴权过滤器 | `application.yml:1-2`；认证只在网关做 | 如果端口可达，可绕过网关直接调 `/user/**`；演示环境可接受，但要明确边界（当前 compose 未包含 auth-service） |
| P2 | refresh token 轮换先删旧再建新 | `LoginController.java:106-107` | 新 token 创建失败时用户会被登出；无 reuse detection；演示够用 |
| P2 | `is-share: true` 下登出会影响同账号其他客户端 | `goodskill-common.yml:84` | 多端登录演示时行为可能出乎意料；可按演示目标调整 |
| P2 | 网关 401 判断依赖字符串匹配 | `SaTokenConfiguration.java:61` | 不同 Sa-Token 版本/异常文案变化时可能返回 200 + 错误体，前端 401 拦截器不触发 |
| P2 | 管理端角色是前端硬编码 | `Login.vue:37-41` | 页面显示的“管理员”与后端 RBAC 无关；路由也不做权限控制 |

---

## 3. 选型对比

| 方案 | 适合的演示点 | 改造成本 | 对网关影响 | 对前端影响 | 对现有接口影响 | 结论 |
|---|---|---|---|---|---|---|
| **A. 继续 Sa-Token** | 分布式会话、Redis、同账号多端、踢人下线、refresh 轮换、网关统一鉴权、RBAC | **S**（0 迁移，主要是修缺陷） | 无 | 无 | 无 | **默认推荐**；先把现有能力演示完整 |
| **B. Spring Security + JWT** | JWT 结构/签名、无状态、claims、密钥轮换、网关 resource server、登出黑名单 | **M** | 替换 Sa-Token 过滤器为 JWT 校验；把 claims 映射为 `X-User-Id` | 改为 `Authorization: Bearer` 或自定义 converter；刷新逻辑保留 | `/api/auth/login` 可保持原响应结构；下游不变（前提是修好 `X-User-Id`） | 想做“无状态 token”演示时可选；不是标准协议演示，且失去 Sa-Token 的即时注销便利 |
| **C. Spring Authorization Server（OAuth2.1 / OIDC）** | 授权码 + PKCE、discovery、JWKS、token/refresh、scope/claims、OIDC ID Token、userinfo、客户端注册、同意页 | **M-L** | 需放行 `/oauth2/**`、`/.well-known/**`；必须绕过统一响应包装；网关做 JWT resource server 或让 OAuth2 端点直连 auth-service | 管理端要加回调路由 + PKCE（或独立 Demo 页）；顾客端 mock 不受影响 | `/api/auth/login` 保留为 legacy 兼容；auth-service 的 `/user/**` 不能被 Security 默认拦截；`/login` 路径冲突要处理 | **标准协议演示价值最高，但不要全量替换**；作为隔离旁路 Demo 最合适 |
| **D. 外部 IdP / 社交登录** | GitHub/Gitee 登录、账号绑定、SSO；`user_auth_account` 已有表和种子数据 | **M + 环境风险 H** | 如果仍由 auth-service 签发 Sa-Token，网关不改 | 登录页加第三方按钮 + 回调页 | 现有登录保留 | 可选彩蛋，不适合作为主线；依赖外网、回调地址、client secret，CI/离线环境不稳定 |

### 3.1 各方案展开

#### A. 继续 Sa-Token

适合：

- 当前项目的主线是秒杀、分库分表、分布式锁、状态机；认证不是核心。
- Sa-Token 已经能演示：Redis 会话、token 过期、refresh 轮换、同账号多端、踢人下线、RBAC、网关统一鉴权。
- 成本几乎为 0，风险最低。

需要补的课：

- 修复 `X-User-Id` 透传，否则“认证成功但业务拿不到用户”是硬伤。
- 打开权限校验，或者在演示文档中明确“当前只做登录校验，RBAC 未启用”。
- 前端 token 键/请求头统一，顾客端决定是否关掉 mock。

#### B. Spring Security + JWT

适合：

- 想演示“无状态 token”“JWT 自包含 claims”“网关只验签不查 Redis”。
- 想让前端/第三方用标准 `Authorization: Bearer`。

代价：

- 需要替换 `SaTokenConfiguration` 的全局过滤器，或在网关增加 `ReactiveJwtDecoder`。
- JWT 注销需要黑名单/短 TTL；否则“退出登录”不彻底。
- 只是把“不透明 token”换成“自包含 token”，**没有增加 OAuth2 的授权码、客户端注册、scope、OIDC 等标准演示点**。
- 如果最终要做 OAuth2，JWT 只是 resource server 的一部分，不必单独作为最终方案。

#### C. Spring Authorization Server（OAuth2.1 / OIDC）

适合：

- 想演示标准授权流程、客户端注册、PKCE、discovery/JWKS、OIDC userinfo。
- 想为未来“接入第三方客户端/SSO”留接口。

代价与坑：

- Boot 4 的 OAuth2 starter 改名，需使用新的 `spring-boot-starter-security-oauth2-*` 坐标，旧坐标不要再用。
- SAS 7.x 目前以 servlet 为主；auth-service 正好是 servlet（`AuthApplication.java:17-21`），没问题。网关只做 JWT 校验，不跑 SAS。
- auth-service 一旦引入 `spring-boot-starter-security`，默认会保护所有端点，并且默认登录页是 `/login`，与现有 `POST /login` 冲突。必须：
  - 自定义 `loginPage` / `loginProcessingUrl`（例如 `/oauth2-login`），或
  - 用 `SecurityFilterChain.securityMatcher("/oauth2/**", "/.well-known/**", "/oauth2-login")` 只隔离 OAuth2 路径。
- 网关的 `ResponseWrapperFilter` 会破坏标准 OAuth2 JSON，必须排除 OAuth2 路径，或让 OAuth2 端点直连 auth-service。
- 网关的 `SaReactorFilter` 会拦截 `/oauth2/authorize`，必须放行，否则浏览器会被 401 而不是跳转登录页。
- `/.well-known/openid-configuration` 不在 `/api/auth/**` 下；如果走网关，需要单独路由；issuer 必须与外部访问地址一致。
- SPA 用 public client + PKCE，不放 client secret；token 存储建议 memory/sessionStorage + refresh 轮换，长期不要放 localStorage。

#### D. 外部 IdP / 社交登录

适合：

- 做一个“彩蛋”演示：GitHub/Gitee 登录，绑定到 `user_auth_account`。
- 现有表已经预留了 `source_type`、`third_account_id`，改造成本主要是 OAuth2 client + 回调 + 绑定逻辑。

不建议作为主线：

- 依赖外网、回调地址、client secret 管理；在 CI/离线演示环境容易失败。
- 与秒杀核心链路无关，演示收益不如把 Sa-Token 链路修完整。

---

## 4. OAuth2.0 可行性逐项回答

### 4.1 是否可行？

**可行，但要注意版本与边界。**

- Spring Boot 4.0.6 使用 Spring Security 7；SAS 已并入 Spring Security 7。
- Boot 4 的 OAuth2 starter 已改名：
  - 授权服务器：`spring-boot-starter-security-oauth2-authorization-server`
  - 资源服务器：`spring-boot-starter-security-oauth2-resource-server`
  - 客户端：`spring-boot-starter-security-oauth2-client`
- `goodskill-auth` 是 servlet 应用，适合跑 SAS；`goodskill-gateway` 是 reactive，适合做 JWT resource server。
- JDK 21 兼容。
- 风险：Boot 4 / Security 7 / SAS 7 都是较新的版本线，API 与旧教程差异大；落地前先用 `mvn dependency:tree` 确认坐标和版本，并以单模块编译 + 单测为准。

### 4.2 授权码模式还是密码模式？

**必须选 authorization_code + PKCE，不要 password grant。**

原因：

- OAuth 2.1 已移除 Resource Owner Password Credentials grant；SAS 不支持 password grant。
- 如果自己写一个“密码换 token”的 custom grant，虽然能跑，但**不是标准 OAuth2**，失去了演示标准协议的意义，而且把密码暴露给客户端，安全性更差。
- 对 SPA：
  - public client，无 client secret；
  - authorization_code + PKCE；
  - refresh token 轮换；
  - 授权码一次性使用。
- 如果确实需要保留“用户名密码直接登录”的 API（当前 `/api/auth/login`），把它定义为**legacy REST 登录端点**，不要包装成 OAuth2 grant。

### 4.3 是否需要 OIDC？

分两种情况：

- **只演示 API 访问控制**：OAuth2.1 足够，不需要 OIDC。
- **演示“登录”语义、用户信息、标准发现**：需要 OIDC。
  - `openid` scope；
  - ID Token；
  - `/.well-known/openid-configuration`；
  - JWKS；
  - `/userinfo`；
  - 可选 `profile`、`email` scope。

对本项目：

- 如果旁路 Demo 的目标是“标准登录”，建议**开启 OIDC**，演示价值最高；成本增加不大（SAS 侧主要是配置和 claims）。
- 如果只是想让网关验证 JWT，不关心 ID Token/userinfo，可以只做 OAuth2.1。
- 不建议为了 OIDC 引入复杂的前端 SDK；可以用一个最小 Demo 页或 Postman/curl 演示授权码流程。

### 4.4 是否拆独立 auth-server？

**不需要。`goodskill-auth/auth-service` 已经是独立服务。**

- 它已经是 servlet 应用，端口 19081，网关通过 `lb://goodskill-auth` 路由，见 `GatewayConfiguration.java:23-25`。
- 建议把 SAS 放在这个服务内，用 **profile + 独立 `SecurityFilterChain`** 隔离：
  - `securityMatcher("/oauth2/**", "/.well-known/**", "/oauth2-login")`
  - 自定义登录页 `/oauth2-login`，避免和现有 `POST /login` 冲突
  - 现有 `/login`、`/refresh`、`/user/**` 保持原样，或在 Security 链中显式放行
- 不建议为 OAuth2 新建一个微服务：多一个进程、多一份配置，和“存量改造、不重写架构”的边界冲突。
- 如果担心 Sa-Token 与 Spring Security 混用，可以先用一个**独立 Maven module** 做 Demo（例如 `goodskill-auth/oauth2-demo`），但这是演示隔离，不是新的架构服务。

### 4.5 与现有 `/api/auth/login` 如何兼容？

三种做法：

1. **并行保留（推荐）**：`/api/auth/login` 完全不动，继续走 Sa-Token；OAuth2 Demo 走 `/oauth2/**`，两套入口并存。前端管理端继续用原登录页，另开一个 OAuth2 Demo 页。
2. **Legacy 适配（收敛时）**：保留 `/api/auth/login` 的 URL、请求体、响应结构，但内部改为调用同一套 credential 校验，签发 JWT（或继续 Sa-Token）。在文档中明确它是“legacy 登录端点”，不是 OAuth2 标准端点。
3. **不推荐**：把 `/api/auth/login` 实现成 password grant。SAS 不支持，自己写 custom grant 也不是标准 OAuth2。

兼容要点：

- 现有前端只依赖 `response.data.code === 0` 和 `data.accessToken`，见 `Login.vue:30-36`；只要保持这个形状，前端改动可以很小。
- 如果改成 JWT，建议同时保留 `accessToken` 字段名，避免前端大改；请求头再单独切换。
- `refresh` 端点也保持原路径和请求体，内部换成 JWT refresh 逻辑即可。

### 4.6 对网关 / 前端 / 现有接口的影响

网关：

- 白名单：新增 `/oauth2/**`、`/.well-known/**`、OAuth2 登录页；否则 `SaReactorFilter` 会拦截。
- 统一响应包装：`ResponseWrapperFilter` 必须排除 OAuth2 路径，否则 token/discovery/userinfo 都会被包成 `Result`。
- JWT 资源服务器：如果网关要校验 JWT，需要 `ReactiveJwtDecoder` + JWK Set URI；把 `sub` 或自定义 `userId` claim 映射为 `X-User-Id`。
- 防止伪造：在网关入口删除客户端传入的 `X-User-Id`，只保留网关自己注入的值。
- 路由/issuer：`/.well-known` 不在 `/api/auth/**` 下；如果走网关要单独路由，且 issuer 必须与浏览器访问地址一致。演示阶段更简单的做法是让 OAuth2 端点直连 auth-service（当前 compose 未包含 auth-service，需要本地启动或补充 compose 服务并映射 19081），避开网关过滤器和响应包装。

前端：

- 管理端：OAuth2 Demo 需要回调路由、PKCE、code 换 token；token 存储建议 memory/sessionStorage + refresh 轮换，不建议长期 localStorage。
- 顾客端：当前 mock，不受影响；等真实链路稳定后再接，且要补 401 刷新。
- 现有登录页可以保留，不必为了 OAuth2 把管理端登录全部重写。

现有接口：

- 下游业务接口不感知 token 格式，只要网关继续注入 `X-User-Id`，`OrderController`、`SeckillCustomerController`、MyBatis 自动填充都不需要改。
- auth-service 的 `/user/**` 如果被 Spring Security 默认保护，需要显式放行或加服务间鉴权；否则网关的 `AuthWebClient` 调用会 401。
- `/login` 路径冲突必须处理（见 P0-3）。

### 4.7 结论

- **可行**：技术栈和运行形态都支持。
- **值得做旁路 Demo，不值得全量替换**：OAuth2/OIDC 的标准演示价值高，但改造成本 M-L，且会牵动网关、前端、auth-service 的安全链；当前 Sa-Token 已经覆盖了大部分“登录/会话/刷新”演示点。
- **如果只选一个新增演示**：优先做 authorization_code + PKCE + OIDC 的隔离 Demo，而不是把 Sa-Token 换成 JWT。

---

## 5. 推荐方案与渐进式落地步骤

### 5.1 推荐方案：双轨制

| 轨道 | 内容 | 目标 |
|---|---|---|
| Track 1（主链路） | 保留 Sa-Token；修复 `X-User-Id` 透传、统一 401/403、打开或明确 RBAC、统一前端 token 处理 | 让现有认证链路真正可用，支撑秒杀/订单演示 |
| Track 2（旁路 Demo） | 在 `goodskill-auth` 内用 profile 隔离一个 OAuth2.1 / OIDC Demo；authorization_code + PKCE；可选 OIDC | 展示标准协议，不影响主链路 |

理由：

- 不重写架构、不引入新中间件，符合存量改造边界。
- 主链路风险最低；旁路 Demo 可以独立开关、独立回滚。
- 如果未来要收敛，再从旁路 Demo 逐步切到网关 JWT resource server，而不是一次性大爆炸。

### 5.2 Phase 0：先把现有链路修稳

1. **修复 `X-User-Id` 透传**
   - 在 `SaTokenConfiguration` 中把 `request.mutate().header(...)` 的结果 `build()` 后写回 `exchange`，例如 `exchange.mutate().request(mutatedRequest).build()`。
   - 在网关入口删除客户端自带的 `X-User-Id`，防止伪造。
   - 加集成测试：带 token 请求下游，断言下游能读到正确 userId。
2. **统一网关鉴权错误**
   - 401 不要依赖异常字符串匹配；对未登录/ token 无效统一返回 HTTP 401 + 统一 `Result`。
   - 明确 403（已登录但无权限）的返回格式。
3. **统一前端 token 处理**
   - 管理端/顾客端统一 key 与请求头；如果继续 Sa-Token，继续用 `access_token`；如果后续切 JWT，再统一改 `Authorization: Bearer`。
   - 顾客端决定是否关闭 `USE_MOCK`；关闭后补 401 刷新与登录态恢复。
4. **补测试**
   - `LoginControllerTest` 已覆盖登录、刷新、登出，见 `LoginControllerTest.java:45-134`；补充网关过滤器/下游 header 的测试。
   - 验收：登录、刷新、登出、401、`X-User-Id`、订单列表/顾客个人信息。

### 5.3 Phase 1：把 Sa-Token 演示做完整

1. **打开权限校验**
   - 在管理端接口上使用 `StpUtil.checkPermission` 或 `@SaCheckPermission`；网关侧恢复 `checkPermission` 之前先确认 `AuthWebClient` 能正常拿到权限。
   - 给角色/权限种子数据补齐，确保 `admin123` 有管理权限。
2. **前端按后端权限渲染**
   - 管理端登录后调用 `/auth/user/info` 获取 roles/permissions，替换 `Login.vue` 中硬编码的“管理员”，见 `Login.vue:37-41`。
   - 路由守卫增加角色/权限判断，不再只检查 token 是否存在，见 `router/index.js:58-69`。
3. **演示会话能力**
   - 增加 token 信息/在线会话页面；演示同账号多端、踢人下线、refresh 轮换。
   - 明确 `is-share`、`is-concurrent` 的演示语义，见 `goodskill-common.yml:82-84`。
4. **验收**
   - 无权限用户访问管理接口返回 403；管理员正常；踢人后旧 token 失效；refresh 旧 token 不可复用。

### 5.4 Phase 2：OAuth2.1 / OIDC 旁路 Demo（可选）

1. **依赖与隔离**
   - 引入 Boot 4 的 `spring-boot-starter-security-oauth2-authorization-server`（坐标以实际 BOM 为准）。
   - 新增 `oauth2-demo` profile；新增独立 `SecurityFilterChain`，用 `securityMatcher` 只匹配 OAuth2 路径。
   - 自定义登录页 `/oauth2-login`，避免与现有 `POST /login` 冲突。
2. **客户端注册**
   - `RegisteredClientRepository` 先用内存实现（Demo 足够）。
   - 注册一个 SPA public client：`authorization_code`、`refresh_token`、PKCE、redirect URI、scopes `openid profile`。
3. **用户与 claims**
   - 用 `UserDetailsService` 适配现有 `UserService.findByUserAccount` + `checkPassword`，见 `UserServiceImpl.java:93-102`、`129-132`。
   - 把 `locked` 映射为账号锁定；token customizer 加入 `userId`、`username`、`roles`。
4. **OIDC（建议开启）**
   - 配置 `openid` scope、userinfo、discovery、JWKS。
   - 验证 `/.well-known/openid-configuration`、`/oauth2/jwks`、`/userinfo`。
5. **Demo 前端**
   - 在管理端加一个独立路由 `/oauth2-demo`，用 PKCE 走授权码；不要改动现有登录页。
   - 或者用一个静态 HTML/Postman 演示，降低前端改造量。
6. **网关处理**
   - 方案 A（推荐 Demo）：OAuth2 端点直连 auth-service（本地启动或补充 compose 服务并映射 19081），网关不参与，避免过滤器/响应包装问题。
   - 方案 B：网关增加 `/oauth2/**`、`/.well-known/**` 路由与白名单，并让 `ResponseWrapperFilter` 排除这些路径；只对 Demo 资源接口启用 JWT resource server。
7. **验收**
   - 浏览器访问 authorize → 登录 → 同意 → 回调带 code → 换 token → 调 userinfo；refresh 成功；无效 token 返回 401。
   - 现有 `/api/auth/login`、管理端登录、秒杀链路不受影响。

### 5.5 Phase 3：是否收敛（可选，不建议现在做）

只有在以下条件同时满足时才考虑：

- 明确要长期维护 OAuth2/OIDC，而不是一次性演示；
- 前端愿意改造成标准 OIDC 客户端；
- 网关愿意承担 JWT resource server + 注销/黑名单策略；
- 能接受 Sa-Token 被替换后的会话/踢人能力变化。

收敛步骤：

1. 网关全局启用 JWT resource server，映射 claims 到 `X-User-Id`。
2. `/api/auth/login` 改为 legacy 适配器，签发 JWT，保持响应结构。
3. 两个前端切换到 Bearer；保留 Sa-Token 路径一段时间做回滚。
4. 补登出/吊销策略（短期 access token + refresh 吊销 + 可选黑名单）。
5. 删除 Sa-Token 依赖与配置。

### 5.6 不建议做的部分

- **不做 password grant**：OAuth 2.1 已移除，SAS 不支持；自定义 grant 不是标准 OAuth2。
- **不把全部下游服务改成 resource server**：当前下游只信 `X-User-Id`，改造成本大、收益低；认证边界留在网关即可。
- **不为 OAuth2 新建微服务**：`goodskill-auth` 已独立；新建服务违反“不重写架构”。
- **不把外部 IdP 作为主线**：网络、回调、secret 管理在演示/CI 环境不稳定；可以作为可选彩蛋。
- **不在网关全局同时启用 Sa-Token 与 Spring Security**：两套过滤器会互相干扰；必须按路径隔离或分阶段切换。
- **不为了 OIDC 重写两个前端**：先用最小 Demo 页/Postman 验证协议，再决定是否接入管理端。
- **不把 localStorage 当作长期 token 方案**：Demo 可接受，但 OAuth2 SPA 更建议 memory/sessionStorage + refresh 轮换，或 BFF + HttpOnly Cookie。

---

## 6. 关键文件 / 行号索引

| 文件 | 关键行 | 用途 |
|---|---|---|
| `goodskill-auth/auth-service/src/main/java/com/goodskill/auth/controller/LoginController.java` | 55-66、75-91、93-110、112-120 | 登出、登录、刷新、返回结构 |
| `goodskill-auth/auth-service/src/main/java/com/goodskill/auth/service/impl/AuthTokenFacadeImpl.java` | 22-34、37-43、46-53 | access/refresh token 创建、解析、删除、登出 |
| `goodskill-auth/auth-service/src/main/java/com/goodskill/auth/config/AuthTokenProperties.java` | 10-15 | refresh token 7 天默认值 |
| `goodskill-auth/auth-service/src/main/java/com/goodskill/auth/service/impl/UserServiceImpl.java` | 47-54、93-102、129-132 | 注册、按账号查询、BCrypt 校验 |
| `goodskill-auth/auth-service/src/main/java/com/goodskill/auth/config/EncryptConfig.java` | 12-16 | BCryptPasswordEncoder |
| `goodskill-auth/auth-service/src/main/java/com/goodskill/auth/config/StpInterfaceImpl.java` | 43-84 | 角色/权限加载 |
| `goodskill-auth/auth-service/src/main/java/com/goodskill/auth/controller/UserController.java` | 130-157 | 用户信息、权限/角色查询接口 |
| `goodskill-auth/auth-service/src/main/resources/application.yml` | 1-7、23-27 | 端口 19081、refresh 配置、MySQL |
| `goodskill-auth/auth-service/pom.xml` | 21-28 | Sa-Token + Redis 依赖 |
| `goodskill-gateway/src/main/java/com/goodskill/gateway/config/SaTokenConfiguration.java` | 33-68（重点 48、52、61） | 网关全局鉴权、`X-User-Id`、权限注释、401 判断 |
| `goodskill-gateway/src/main/java/com/goodskill/gateway/config/GatewayConfiguration.java` | 23-25 | `/api/auth/**` 路由与 StripPrefix |
| `goodskill-gateway/src/main/java/com/goodskill/gateway/filter/ResponseWrapperFilter.java` | 66-82 | 统一响应包装，OAuth2 需排除 |
| `goodskill-gateway/src/main/resources/application.yml` | 41-47、93-108 | CORS、白名单 |
| `goodskill-gateway/pom.xml` | 76-85 | Sa-Token reactor + Redis |
| `goodskill-common.yml` | 73-86 | Sa-Token token-name/timeout/is-share/token-style |
| `goodskill-ui/src/utils/auth.js` | 1-45 | 管理端 token 存储键 |
| `goodskill-ui/src/utils/request.js` | 44-60、72-108 | refresh 单飞、请求头、401 重试 |
| `goodskill-ui/src/views/Login.vue` | 25-42 | 登录调用与跳转 |
| `goodskill-ui/src/router/index.js` | 58-69 | 路由守卫（仅检查 token） |
| `goodskill-customer-ui/src/api/index.js` | 3-4、129-146 | `USE_MOCK`、登录 mock |
| `goodskill-customer-ui/src/utils/request.js` | 10-23、31-45 | `access_token` 请求头、无 401 刷新 |
| `goodskill-customer-ui/src/stores/index.js` | 55、64 | `access_token` 存储 |
| `goodskill-common/goodskill-core/core-util/.../HeaderUtil.java` | 16-22 | 下游读取 `X-User-Id` |
| `goodskill-common/goodskill-core/core-util/.../UserInfoUtil.java` | 13-17 | 下游用户 ID 工具 |
| `goodskill-order-provider/.../OrderController.java` | 37-41、58-61 | 订单列表/取消使用 `UserInfoUtil` |
| `goodskill-seckill-provider/.../SeckillCustomerController.java` | 53-54 | 秒杀下单使用 `UserInfoUtil` |
| `goodskill-common/goodskill-core/core-orm/.../FieldMetaObjectHandler.java` | 18-28 | MyBatis 自动填充 `createUser/updateUser` |
| `goodskill-auth/auth-service/.../entity/UserAuthAccount.java` | 20-46 | 第三方账号绑定模型 |
| `goodskill-web/src/main/sql/seckill.sql` | 264-280 | `user_auth_account` 表与 gitee/github 种子数据 |
| `README.md` | 289-291、340 | 管理端测试账号、顾客端认证说明 |

---

## 7. 验证清单

### 7.1 编译 / 单测（不要求全链路中间件）

```bash
# 单模块 + 依赖模块
mvn -pl goodskill-auth/auth-service -am -DskipTests package
mvn -pl goodskill-auth/auth-service -am test

# 网关编译
mvn -pl goodskill-gateway -am -DskipTests package
```

说明：

- 认证相关单测主要是 `LoginControllerTest`、`AuthTokenFacadeImplTest`、`UserServiceImplTest` 等，不依赖完整 Nacos/MySQL。
- 运行时 Nacos、MySQL 是强依赖；Redis 是 Sa-Token 登录的强依赖，不能按“可选”处理。
- 本机拉不起全部中间件时，以“单模块编译 + 单测 + 可选本地最小依赖”为准，不把全链路起不来当缺陷。

### 7.2 现有链路手工验收

1. `POST /api/auth/login` 正确账号 → `code=0`，返回 accessToken/refreshToken。
2. 错误密码 → `code=500`，不签发 token。
3. 带 `access_token` 访问受保护接口 → 200；不带 → 401。
4. 访问下游订单/顾客信息接口 → 下游能拿到正确 `X-User-Id`（修复后）。
5. `POST /api/auth/refresh` → 返回新 accessToken + 新 refreshToken；旧 refreshToken 不可再用。
6. `POST /api/auth/logout` → 旧 token 失效。
7. 无权限用户访问管理接口 → 403（如果 Phase 1 启用权限校验）。

### 7.3 OAuth2 Demo 验收（如果做 Phase 2）

1. `GET /.well-known/openid-configuration` → 200，issuer/endpoints 正确。
2. `GET /oauth2/jwks` → 200，包含公钥。
3. 浏览器访问 `/oauth2/authorize?...` → 跳转登录页；登录/同意后回调带 `code`。
4. 用 `code + code_verifier` 换 token → 返回 `access_token`、`id_token`、`refresh_token`。
5. `GET /userinfo` with Bearer → 返回 `sub`、`userId`、`username`、`roles`。
6. refresh token 换新 token；旧 refresh 按策略失效。
7. 无效/过期 token → 401，且响应不被网关包装成 `Result`。

---

## 8. 参考

- Spring Security 7 migration：<https://docs.spring.io/spring-security/reference/7.1/migration/index.html>
- Spring Authorization Server getting started：<https://docs.spring.io/spring-authorization-server/reference/getting-started.html>
- Spring Boot 4 OAuth2 starter 命名变化（OpenRewrite recipe 可参考）：<https://github.com/openrewrite/rewrite-spring>
- OAuth 2.1 草案（password grant 移除、PKCE 要求）：<https://datatracker.ietf.org/doc/draft-ietf-oauth-v2-1/>
- Sa-Token 官方文档：<https://sa-token.cc/>

> 注：Boot 4 / Security 7 仍在演进，具体 starter 坐标、SAS API 以实际依赖树和官方文档为准；本报告只做选型分析，不包含代码改动。
