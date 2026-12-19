# goodsKill 演示环境 功能测试报告

| 项目 | 内容 |
|---|---|
| 报告编号 | QA-FR-20261219-01 |
| 报告版本 | v1.0 |
| 测试日期 | 2026-12-19 |
| 测试对象 | goodsKill 演示环境（代码基线 `1187aaf`，main 分支） |
| 测试类型 | 接口功能测试 + 页面功能测试（含关键异常分支） |
| 执行角色 | 测试工程师（团队测试） |
| 测试结论 | **有条件通过**：核心业务链路全部通过；3 项 HTTP 状态码契约问题需修复后回归，2 项风险未覆盖 |

---

## 1. 测试范围、环境与执行方式

### 1.1 测试范围

| 模块 | 覆盖内容 |
|---|---|
| 管理端 | 登录（正确/错误密码）、用户列表、商品列表/详情、订单列表/详情、令牌刷新、用户管理页、订单管理页、秒杀模拟页 |
| 秒杀模拟 | 同步锁、Redisson、RabbitMQ、Redis+Mongo 四种策略；库存/请求数校验；重复执行重置 |
| 顾客端 | 登录、活动列表/详情、exportSeckillUrl、执行秒杀、我的订单、订单详情、首页与下单页 |
| 异常分支 | 无 token、错误 token、错误 md5、重复下单、库存不足、缺少参数、参数非法 |

不在本轮范围：支付回调、AI 问答、Canal/Job、Seata、性能与安全渗透测试。

### 1.2 测试环境

| 项 | 值 |
|---|---|
| 网关 | `http://localhost` |
| 管理端 | `http://localhost:5173` |
| 顾客端 | `http://localhost:5174` |
| 测试账号 | `admin123 / aa123456` |
| 依赖组件 | MySQL、Redis、RabbitMQ、MongoDB、Nacos 已启动；MinIO（19000）未启动 |
| 演示环境本地改动 | 顾客端关闭 mock（`USE_MOCK=false`）、新增 `UserIdHeaderFilter`（均未入库，见 RISK-02） |
| 执行工具 | 接口：curl + python3 自动化脚本；页面：浏览器人工/自动化操作 |

### 1.3 执行方式

- 接口：执行交付脚本，未做任何修改，命令 `BASE=http://localhost bash qa/api-functional-test.sh`，脚本退出码 `1`。
- 脚本指纹：SHA-256 `4a72e7e9210d81ca028714bd176498e2ff0dd375e025f8565612d541c219e600`（与共享目录副本一致）。
- 页面：按方案 V01-V10 逐项在浏览器操作，结合接口响应与页面提示判定。

### 1.4 数据副作用

| 数据 | 变化 |
|---|---|
| 活动 1000（iphone6） | B01-B05 与 V06 多次重置库存并清空成功记录；最终库存 0、成功记录 3 条（V06 任务 9） |
| 活动 1005（小米max2） | C05 与 V09 各新增 1 笔成功记录与订单；V09 订单号 `2134164924009459712` |
| Mongo 订单 | 新增 2 笔（接口 1 笔、页面 1 笔），可在管理端订单列表看到 |
| 用户数据 | 无新增（V03 仅打开新增/编辑弹窗后取消） |
| Redis | `SECKILL_TASK_ID_COUNTER` 递增，活动缓存被反复重建 |

建议后续回归使用独立活动 ID 与测试账号，避免污染演示数据。

---

## 2. 结果汇总

### 2.1 总览

| 维度 | 用例数 | PASS | FAIL | SKIP | 通过率（执行项） |
|---|---|---|---|---|---|
| 接口 | 30 | 27 | 3 | 0 | 90.0% |
| 页面 | 10 | 8 | 0 | 2 | 100%（8/8 执行项） |
| 合计 | 40 | 35 | 3 | 2 | 92.1%（35/38 执行项） |

失败用例：A04、D01、D07，均为“未登录请求返回 HTTP 200”，同一根因（DEF-01）。

### 2.2 接口用例明细

| 编号 | 结果 | 关键结果 |
|---|---|---|
| A01 管理员登录（正确） | PASS | code=0，返回 accessToken/refreshToken |
| A02 管理员登录（错误密码） | PASS | code=500，msg=用户名或密码错误 |
| A03 用户列表 | PASS | code=0，records 非空 |
| A04 用户列表（无 token） | **FAIL** | HTTP 200，`code=500,msg=未能读取到有效 token`，期望 401 |
| A05 用户列表（错误 token） | PASS | HTTP 401 |
| A06 商品列表 | PASS | code=0，records 非空 |
| A07 商品详情（id=1） | PASS | code=0，goodsId=1 |
| A08 订单列表 | PASS | code=0，records/total 正常 |
| A09 订单详情 | PASS | HTTP 200，响应包含订单号 |
| B01 同步锁 5/10 | PASS | 成功数 5，库存 0 |
| B02 Redisson 5/10 | PASS | 成功数 5，库存 0 |
| B03 RabbitMQ 5/10 | PASS | 成功数 5，库存 0 |
| B04 Redis+Mongo 5/10 | PASS | 成功数 5（Mongo 订单），DB 库存仍为 5，符合设计 |
| B05 重复执行重置 3/10 | PASS | 成功数 3，库存 0，未累加上一轮结果 |
| B06 库存参数为 0 | PASS | code=500，参数校验失败 |
| B07 缺少 seckillId | PASS | code=500，参数校验失败 |
| C01 顾客登录 | PASS | code=0，取得新 token |
| C02 活动列表 | PASS | code=0，records 非空且含 1005 |
| C03 活动详情 | PASS | code=0，name/number 正常 |
| C04 exportSeckillUrl | PASS | exposed=true，md5 32 位且与本地计算一致 |
| C05 执行秒杀 | PASS | code=0，返回 orderId，state=1 |
| C06 我的订单 | PASS | 命中 C05 新订单（userId 透传可用） |
| C07 订单详情 | PASS | HTTP 200，包含订单号 |
| D01 无 token 查订单 | **FAIL** | HTTP 200，`code=500,msg=未能读取到有效 token`，期望 401 |
| D02 错误 token 查订单 | PASS | HTTP 401 |
| D03 错误 md5 下单 | PASS | code=500，msg=秒杀地址已失效 |
| D04 重复下单 | PASS（有缺陷） | code=500，msg=秒杀失败，库存不足（语义问题，见 DEF-04） |
| D05 库存不足 | PASS | code=500，msg 含库存不足 |
| D06 缺少 md5 | PASS | code=500，系统异常提示，未落单 |
| D07 未登录执行秒杀 | **FAIL** | HTTP 200，`code=500,msg=未能读取到有效 token`，期望 401 |

### 2.3 页面用例明细

| 编号 | 结果 | 关键结果 |
|---|---|---|
| V01 管理端登录 | PASS | 空输入提示“请输入用户名和密码”；错误密码提示“用户名或密码错误”；登录跳 `/dashboard`；刷新保持登录 |
| V02 令牌刷新 | PASS | accessToken 失效后 refresh 200 并重放；refresh 失效跳 `/login` |
| V03 用户管理 | PASS | 44 条数据；搜索 admin 命中；分页正常；新增/编辑弹窗可打开并取消 |
| V04 图片上传 | SKIP | MinIO 未启动，本轮不上传文件 |
| V05 订单管理 | PASS | 列表、订单号/手机号筛选、详情弹窗正常 |
| V06 秒杀模拟页 | PASS | 同步锁库存 3/请求 5，任务 9，成功 3；耗时图表 canvas 渲染；WebSocket 日志 11 条 |
| V07 顾客端登录 | PASS（有缺陷） | 正确登录跳首页；错误密码显示通用“登录失败，请稍后重试”（见 DEF-02） |
| V08 顾客端首页/详情 | PASS（有缺陷） | 7 个商品卡片，详情 `/goods/1005`；前 4 张图片加载失败（见 DEF-03），后 3 张占位图正常 |
| V09 顾客端下单 | PASS | 下单成功，订单号 `2134164924009459712`，订单列表可见 |
| V10 双账号隔离 | SKIP | 环境仅 admin123 可登录，见 RISK-01 |

---

## 3. 缺陷清单

### 3.1 汇总

| 编号 | 标题 | 严重级别 | 类型 | 影响用例 |
|---|---|---|---|---|
| DEF-01 | 未登录请求返回 HTTP 200 而非 401 | 中 | 接口契约/鉴权语义 | A04、D01、D07 |
| DEF-02 | 顾客端登录失败提示未透传后端原因 | 低 | 错误处理/体验 | V07 |
| DEF-03 | 顾客端部分商品图片加载失败 | 低 | 环境/演示数据 | V08 |
| DEF-04 | 重复下单返回“库存不足”，提示语义错误 | 低 | 可诊断性/幂等语义 | D04 |

### 3.2 DEF-01 未登录请求返回 HTTP 200 而非 401（中）

- **影响用例**：A04（用户列表）、D01（订单列表）、D07（执行秒杀），3 个未登录场景全部复现。
- **现象**：不带 `access_token` 调用需登录接口，HTTP 状态码为 200，响应体为 `{"code":500,"msg":"未能读取到有效 token","data":null}`。
- **复现步骤**：

```bash
curl -i "http://localhost/api/auth/user/list?page=1&size=10"
curl -i "http://localhost/api/order/list?pageNum=1&pageSize=10"
curl -i -X POST "http://localhost/api/seckill/customer/execute?seckillId=1005&userPhone=13900000000&md5=任意值"
```

- **期望**：HTTP 401，响应体给出未登录原因。
- **实际**：HTTP 200 + `code=500`；接口仍被拦截、未返回业务数据，因此不构成越权访问。
- **根因**：网关统一鉴权异常处理按错误文案做字符串匹配，只对“token 无效 / 未提供token / token已过期”设置 401。当前 Sa-Token 对“请求未携带 token”给出的文案是“未能读取到有效 token”，未命中白名单，走了默认分支返回 200。错误 token 场景（A05、D02）文案为“token 无效”，因此 401 正常，也印证了该根因。相关代码：[SaTokenConfiguration.java](file:///workspace/goodsKill-8tkkb9p1/goodskill-gateway/src/main/java/com/goodskill/gateway/config/SaTokenConfiguration.java#L57-L67)。
- **修复建议**：不要依赖错误文案，改为按异常类型判断（`e instanceof NotLoginException` 时统一 `setStatusCode(401)`）；或至少补充“未能读取到有效 token”等文案。修复后回归 A04/D01/D07，并确认前端 401 拦截跳登录行为正常。
- **备注**：该问题影响客户端与监控对“未认证”的识别；若前端依赖 HTTP 401 触发跳登录，缺失 token 时只会弹错误而不会跳转。

### 3.3 DEF-02 顾客端登录失败提示未透传后端原因（低）

- **影响用例**：V07。
- **现象**：输入错误密码，顾客端提示“登录失败，请稍后重试”，而管理端/后端实际返回“用户名或密码错误”。
- **复现步骤**：顾客端 `http://localhost:5174/login` 输入 `admin123 / 错误密码`，点击登录。
- **期望**：提示“用户名或密码错误”，与管理端一致。
- **实际**：通用网络错误提示，用户无法区分“密码错”和“服务异常”。
- **根因**：顾客端响应拦截器用 `res.message` 判断错误信息，而后端字段是 `msg`，取到空值后抛出通用 `Error`，登录页 catch 再统一显示“登录失败，请稍后重试”。相关代码：[request.js](file:///workspace/goodsKill-8tkkb9p1/goodskill-customer-ui/src/utils/request.js#L33-L45)、[LoginView.vue](file:///workspace/goodsKill-8tkkb9p1/goodskill-customer-ui/src/views/LoginView.vue#L132-L138)。
- **修复建议**：统一读取 `res.msg || res.message`；登录页 catch 优先展示 `err.message`，无法获取时再回退通用文案。建议两套前端共用同一错误处理约定。

### 3.4 DEF-03 顾客端部分商品图片加载失败（低）

- **影响用例**：V08。
- **现象**：首页 7 个商品中前 4 张图片加载失败（破图/占位），后 3 张正常。
- **复现步骤**：启动顾客端 → 打开首页 → 观察商品卡片图片；或直接访问失败图片 URL。
- **期望**：商品图片全部可展示，或有统一占位图兜底。
- **实际**：4/7 图片请求失败。
- **根因**：MinIO/OSS（19000）未启动；同时商品 `photo_url` 中存在历史本机绝对路径（如 `/Users/heng/...`），即使 MinIO 启动也无法映射。属于环境与演示数据问题，非本次代码逻辑缺陷。
- **修复建议**：演示前启动 MinIO 并迁移历史 `photo_url` 为对象 Key/相对路径；前端对加载失败统一使用占位图，避免破图。

### 3.5 DEF-04 重复下单返回“库存不足”，提示语义错误（低）

- **影响用例**：D04。
- **现象**：同一手机号对同一活动连续下单，第二次返回 `{"code":500,"msg":"秒杀失败，库存不足"}`，而实际库存充足。
- **复现步骤**：先成功下单一次（C05），再用同一 `userPhone`、同一正确 `md5` 调 `POST /api/seckill/customer/execute`。
- **期望**：明确提示“请勿重复下单/您已参与过本活动”，或幂等返回首次订单。
- **实际**：统一按“库存不足”处理，误导用户与排障。
- **根因**：`success_killed` 以 `(seckill_id, user_phone)` 为主键，重复插入触发唯一键冲突；`reduceNumber` 捕获所有异常并返回 0，上层据此统一返回库存不足。相关代码：[SeckillServiceImpl.java](file:///workspace/goodsKill-8tkkb9p1/goodskill-seckill-provider/goodskill-service/src/main/java/com/goodskill/service/impl/dubbo/SeckillServiceImpl.java#L182-L211)、[SeckillCustomerController.java](file:///workspace/goodsKill-8tkkb9p1/goodskill-seckill-provider/goodskill-service/src/main/java/com/goodskill/service/controller/SeckillCustomerController.java#L63-L66)。
- **修复建议**：单独捕获 `DuplicateKeyException` 并返回“重复下单”；或下单前查询 `success_killed` 做幂等判断；库存不足与重复下单使用不同返回码/文案。

---

## 4. 风险与未覆盖项

### RISK-01 多账号订单隔离未验证（中，风险）

- **现状**：环境仅 `admin123` 可登录（历史账号 `test01` 等仍为 MD5 密码，与 BCrypt 校验不兼容），V10 无法执行。
- **已知信息**：C06 能命中新订单，说明在当前演示环境的 `UserIdHeaderFilter` 下 `userId` 透传可用；但“A 用户看不到 B 用户订单”未被实测。
- **风险**：订单按 `userId` 过滤是顾客端的核心数据隔离逻辑，缺少双账号验证无法确认无串单。
- **建议**：通过 `/api/auth/register` 或种子数据创建第二个 BCrypt 账号，分别下单后交叉查询“我的订单”，并抽查 Mongo 订单的 `userId` 字段；将该场景加入回归。

### RISK-02 演示环境存在未入库的本地改动（中，风险）

- **现状**：顾客端 `USE_MOCK=false` 与网关 `UserIdHeaderFilter` 为演示环境本地改动，仓库代码仍为 `USE_MOCK=true` 且无该 Filter。
- **影响**：直接使用仓库代码无法复现本轮页面结果；若后续换环境部署，可能出现“顾客端全部 mock、订单 userId 为空”等问题。
- **建议**：将两处改动以正式分支/PR 入库并补充说明，或在部署文档中明确演示环境补丁；入库后重跑本报告 V07-V10 与 C06。

### 其他说明

- B04 库存保持 5 属于 Redis+Mongo 策略的既有设计（该策略不扣 DB 库存），成功数通过 Mongo 订单统计，判定为符合预期，非缺陷。
- 本报告未覆盖：支付回调、MQ 堆积/重复消费、并发压测、权限越权、MinIO 上传（V04 跳过）。

---

## 5. 总体结论

1. **核心链路可用**：登录、用户/商品/订单列表、4 种秒杀策略（5/10 均成功 5）、重复执行重置（3/10 成功 3）、顾客端下单与订单查询、参数校验、令牌刷新均通过，未发现超卖、少卖、脏数据或阻断性缺陷。
2. **接口 27/30 通过**，3 个失败为同一根因的 HTTP 状态码契约问题（DEF-01），业务数据仍被正确拦截，无越权风险。
3. **页面 8/8 执行项通过**，V04（MinIO 未启动）与 V10（缺少第二账号）按计划跳过。
4. 结论：**有条件通过**。修复 DEF-01 并完成 V10 双账号隔离验证后，可判定为通过。

### 建议的下一步优先级

| 优先级 | 事项 | 说明 |
|---|---|---|
| P1 | 修复 DEF-01 并回归 A04/D01/D07 | 改为按 `NotLoginException` 类型返回 401，同时确认前端 401 跳登录 |
| P1 | 完成 V10 双账号订单隔离验证 | 新建 BCrypt 测试账号，交叉验证“我的订单”与 Mongo `userId` |
| P1 | 处理 RISK-02 | 将 `USE_MOCK=false`、`UserIdHeaderFilter` 入库，保证环境可复现 |
| P2 | 修复 DEF-02 登录错误提示 | 统一 `msg` 字段读取与错误文案 |
| P2 | 修复 DEF-04 重复下单提示 | 区分重复下单与库存不足，建议幂等返回首次订单 |
| P2 | 处理 DEF-03 图片问题 | 启动 MinIO、迁移历史图片路径，前端加占位图兜底 |
| P3 | 补充自动化回归 | 将本脚本纳入流水线，增加双账号隔离与图片可用性检查 |

---

## 6. 附件

| 文件 | 路径 |
|---|---|
| 测试方案 | `qa/api-functional-test-plan.md` |
| 接口测试脚本 | `qa/api-functional-test.sh` |
| 本报告 | `qa/functional-test-report.md` |
