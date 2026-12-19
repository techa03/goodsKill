# goodsKill 演示环境 页面与接口功能测试方案

## 1. 范围与前提

- 被测环境：网关 `http://localhost`，管理端 `http://localhost:5173`，顾客端 `http://localhost:5174`；账号 `admin123 / aa123456`。
- 本方案只覆盖功能验证，不启动服务、不改代码、不提交。
- 统一约定（来自仓库代码）：
  - 所有请求经网关 `/api/**` 转发，各服务由网关 `StripPrefix=2` 去掉前缀（`/api/auth/** -> goodskill-auth`、`/api/seckill/** -> goodskill-seckill`、`/api/order/** -> goodskill-order`、`/api/web/** -> goodskill-web`）。
  - 登录后令牌放在请求头 `access_token`；`/api/web/**` 与 `/api/auth/login|refresh|register` 为免登录白名单。
  - 业务状态看响应体 `code`：`0` 成功，`500` 失败；业务失败与参数校验失败通常仍是 HTTP 200。未登录/令牌无效由网关返回 HTTP 401。
  - 秒杀成功数统一用 `GET /api/seckill/getSuccessKillCount?seckillId=`：数据库策略统计 `success_killed`，Redis+Mongo 策略回退统计 Mongo 订单数。
- 数据影响：
  - 秒杀模拟会对活动 `1000` 重置库存并清空成功记录，属于预期行为。
  - 顾客端下单会在活动 `1005` 上真实产生 1 条订单（每次执行脚本 1 条），请勿在生产环境运行。

## 2. 被测接口清单

| 用途 | 方法 | 路径（经网关） | 鉴权 | 说明 |
|---|---|---|---|---|
| 登录 | POST | `/api/auth/login` | 否 | body `{username,password}`，返回 `accessToken`/`refreshToken` |
| 用户列表 | GET | `/api/auth/user/list?page=1&size=10&keyword=` | 是 | 返回 `data.records`/`data.total` |
| 商品列表 | GET | `/api/seckill/goods/list?page=1&size=10&keyword=` | 是 | 管理端商品管理 |
| 商品详情 | GET | `/api/seckill/goods/{id}` | 是 | 管理端 |
| 订单列表（管理） | GET | `/api/order/admin/list?page=1&size=10` | 是 | 支持订单号/秒杀ID/手机号/状态/时间筛选 |
| 订单详情（管理） | GET | `/api/order/admin/detail?id={orderId}` | 是 | |
| 秒杀模拟 | POST | `/api/web/sychronized`、`/redisson`、`/rabbitmq`、`/redisReactiveMongo` | 否 | body `{seckillId,seckillCount,requestCount}`，立即返回任务ID，异步执行 |
| 商品/活动列表（顾客） | GET | `/api/seckill/getSeckillList?pageNum=1&pageSize=50` | 是 | 返回 `data.records` |
| 活动详情（顾客） | GET | `/api/seckill/getById?seckillId=` | 是 | 返回 `number`（库存）等 |
| 暴露秒杀地址 | POST | `/api/seckill/exportSeckillUrl?seckillId=` | 是 | 返回 `exposed`、`md5` |
| 执行秒杀 | POST | `/api/seckill/customer/execute?seckillId=&userPhone=&md5=` | 是 | 校验 md5，再扣减库存并创建订单 |
| 我的订单 | GET | `/api/order/list?pageNum=1&pageSize=10` | 是 | 按当前登录人过滤 |
| 订单详情（顾客） | GET | `/api/order/detail/{orderId}` | 是 | |
| 秒杀成功数 | GET | `/api/seckill/getSuccessKillCount?seckillId=` | 是 | 结果校验的权威计数 |

## 3. 测试用例清单

### A. 管理端

| 编号 | 前置条件 | 步骤 | 预期结果 |
|---|---|---|---|
| A01 | 服务与网关已启动，账号可用 | POST `/api/auth/login`，body `{"username":"admin123","password":"aa123456"}` | HTTP 200；`code=0`；`data.accessToken` 非空；`data.refreshToken` 非空 |
| A02 | 同上 | POST `/api/auth/login`，密码改为 `wrong-password` | HTTP 200；`code=500`；`msg` 含“用户名或密码错误”；不返回 token |
| A03 | 已登录 | GET `/api/auth/user/list?page=1&size=10`，带 `access_token` | HTTP 200；`code=0`；`data.records` 为数组且至少有 1 条；`data.total>=1` |
| A04 | 未登录 | 不带 `access_token` 调 GET `/api/auth/user/list?page=1&size=10` | HTTP 401；响应体含未提供 token 的错误信息 |
| A05 | 已登录 | 带 `access_token: invalid-token-for-qa` 调同一接口 | HTTP 401；不返回用户数据 |
| A06 | 已登录 | GET `/api/seckill/goods/list?page=1&size=10` | HTTP 200；`code=0`；`data.records` 为数组，`data.total>=1` |
| A07 | 已登录，商品 1 存在 | GET `/api/seckill/goods/1` | HTTP 200；`code=0`；`data.goodsId=1`；`data.name` 非空 |
| A08 | 已登录 | GET `/api/order/admin/list?page=1&size=10` | HTTP 200；`code=0`；`data.records` 为数组；`data.total` 为数字 |
| A09 | A08 返回至少 1 条订单 | 取首条 `id`，GET `/api/order/admin/detail?id={id}` | HTTP 200；响应体包含该订单号；无 5xx |

### B. 秒杀模拟（基准库存 5、请求 10）

| 编号 | 前置条件 | 步骤 | 预期结果 |
|---|---|---|---|
| B01 | 活动 1000 存在；已登录（仅用于查计数） | POST `/api/web/sychronized`，body `{"seckillId":1000,"seckillCount":5,"requestCount":10}`；轮询成功数 | HTTP 200 且 `code=0` 并返回任务ID；成功数最终为 `5`；DB 库存 `number=0`；无超卖（不会 >5） |
| B02 | 同上，Redisson/Redis 可用 | POST `/api/web/redisson`，参数同上 | 成功数为 `5`；DB 库存 `number=0`；无超卖 |
| B03 | 同上，RabbitMQ 可用 | POST `/api/web/rabbitmq`，参数同上 | 成功数为 `5`；DB 库存 `number=0`；消息积压处理完成后计数稳定 |
| B04 | 同上，Mongo 可用 | POST `/api/web/redisReactiveMongo`，参数同上 | 成功数为 `5`（计数回退到 Mongo 订单数）；该策略不扣 DB 库存，`number` 仍为 `5`，属预期 |
| B05 | B01 已完成 | 再次 POST `/api/web/sychronized`，库存改为 `3`、请求 `10`（用不同库存区分新旧结果，等价于重复执行） | 成功数为 `3`（而不是上一轮残留的 `5` 或累加的 `8`）；DB 库存 `number=0`，证明上一轮的库存与成功记录已被重置 |
| B06 | 已启动 | POST `/api/web/sychronized`，body `{"seckillId":1000,"seckillCount":0,"requestCount":10}` | 不进入秒杀执行；`code=500` 且 `msg` 含“参数校验失败” |
| B07 | 已启动 | POST `/api/web/sychronized`，body 缺少 `seckillId` | 不进入秒杀执行；`code=500` 且 `msg` 含“参数校验失败”（seckillId 不能为空） |

### C. 顾客端

| 编号 | 前置条件 | 步骤 | 预期结果 |
|---|---|---|---|
| C01 | 服务可用 | POST `/api/auth/login`，使用 `admin123/aa123456` 重新登录 | HTTP 200；`code=0`；拿到新的 `accessToken` |
| C02 | 已登录 | GET `/api/seckill/getSeckillList?pageNum=1&pageSize=50` | `code=0`；`data.records` 非空；包含活动 `1005` |
| C03 | 已登录 | GET `/api/seckill/getById?seckillId=1005` | `code=0`；`data.name` 非空；`data.number` 为数字；`data.startTime/endTime` 存在 |
| C04 | 已登录；活动在有效期内 | POST `/api/seckill/exportSeckillUrl?seckillId=1005` | `code=0`；`data.exposed=true`；`data.md5` 为 32 位字符串，且与本地按 `MD5(seckillId + "/" + 固定盐)` 计算一致 |
| C05 | C04 成功 | POST `/api/seckill/customer/execute?seckillId=1005&userPhone={本次唯一手机号}&md5={C04 的 md5}` | `code=0`；`data.orderId` 非空；`data.seckillId=1005`；`data.state=1` |
| C06 | C05 成功 | GET `/api/order/list?pageNum=1&pageSize=10` | `code=0`；`data.records` 中包含 C05 的 `orderId`（允许 2 秒内最终一致，脚本重试一次） |
| C07 | C05 成功 | GET `/api/order/detail/{C05 的 orderId}` | HTTP 200；响应体包含该订单号及秒杀价/商品名等字段；无 5xx |

### D. 异常分支

| 编号 | 前置条件 | 步骤 | 预期结果 |
|---|---|---|---|
| D01 | 未登录 | 不带令牌 GET `/api/order/list?pageNum=1&pageSize=10` | HTTP 401；不返回订单数据 |
| D02 | 已登录 | 带错误令牌 `access_token: invalid-token-for-qa` 调同一接口 | HTTP 401 |
| D03 | 已登录；活动 1005 在有效期内 | POST `/api/seckill/customer/execute`，参数合法但 `md5=badmd5` | `code=500`；`msg` 含“秒杀地址已失效”；不产生订单、不扣库存 |
| D04 | C05 已用手机号 P 成功下单 | 用同一手机号 P、正确 md5 再次执行秒杀 | `code!=0`，不产生第二条成功记录。注意：当前实现因主键冲突返回“秒杀失败，库存不足”，提示不准确，按“失败且不重复落单”判定通过，同时记录提示文案问题 |
| D05 | 活动 1001 库存为 0 且在有效期内 | 先 GET `/api/seckill/getById?seckillId=1001` 确认 `number=0`；再 POST execute，使用本地计算的正确 md5 和唯一手机号 | `code=500`；`msg` 含“库存不足”；不产生订单。若库存不为 0 则跳过并说明 |
| D06 | 已登录 | POST `/api/seckill/customer/execute?seckillId=1005&userPhone={唯一手机号}`，不带 `md5` | 非成功响应（`code!=0`，当前为“系统异常，请稍后重试”）；不产生订单 |
| D07 | 未登录 | 不带令牌 POST `/api/seckill/customer/execute`，参数合法 | HTTP 401；请求不进入秒杀逻辑 |

## 4. 脚本说明

文件：`qa/api-functional-test.sh`（与本方案同目录）

- 依赖：`bash`、`curl`、`python3`（仅用于解析 JSON 和计算 md5），无需 `jq`。把 `qa/` 目录复制到被测沙箱后直接运行即可。
- 运行：

```bash
BASE=http://localhost bash qa/api-functional-test.sh
```

- 可配置变量（环境变量前缀）：

| 变量 | 默认值 | 说明 |
|---|---|---|
| `BASE` | `http://localhost` | 网关地址；也可指向单服务端口 |
| `ADMIN_USER` / `ADMIN_PASS` | `admin123` / `aa123456` | 登录账号 |
| `MOCK_SECKILL_ID` | `1000` | 秒杀模拟使用的活动 |
| `CUSTOMER_SECKILL_ID` | `1005` | 顾客端下单使用的活动 |
| `EMPTY_STOCK_SECKILL_ID` | `1001` | 库存不足用例使用的活动（初始库存 0） |
| `STOCK` / `REQUESTS` | `5` / `10` | 模拟库存与请求数 |
| `MOCK_WAIT` | `120` | 单个策略等待成功数的超时秒数 |

- 输出：逐条打印 `[编号] PASS/FAIL 描述`，下一行给出关键响应（HTTP 状态、code、任务ID、成功数、库存等）；FAIL 额外打印响应体片段；最后汇总 `PASS/FAIL/SKIP` 并以退出码 `0/1` 表示是否全部通过。
- 执行顺序：A -> B -> C -> D。B 会重置活动 1000，C/D 使用活动 1005/1001，互不干扰。
- 典型耗时：4 个策略各需等待异步完成，整体约 2-5 分钟（RabbitMQ/Mongo 最慢）。

## 5. 脚本无法覆盖、需要浏览器人工验证

| 编号 | 页面 | 验证内容 | 无法脚本化的原因 |
|---|---|---|---|
| V01 | 管理端登录页 | 空输入提示、错误密码提示文案、登录成功跳转 `/dashboard`、刷新后保持登录 | 前端表单校验与路由跳转 |
| V02 | 管理端全局 | 访问令牌过期后自动调用 `/api/auth/refresh` 并重放原请求；refresh 也失效时跳回登录页 | 依赖 localStorage 与拦截器时序 |
| V03 | 用户管理页 | 列表渲染、关键字搜索、分页、新增/编辑/删除弹窗与确认、批量删除 | DOM 交互与弹窗状态 |
| V04 | 商品管理页 | 列表渲染、图片预览（OSS/MinIO）、上传、编辑、删除 | 文件选择与图片加载 |
| V05 | 订单管理页 | 多条件筛选（订单号/秒杀ID/手机号/用户ID/状态/时间段）、详情、删除 | 表单与抽屉交互 |
| V06 | 秒杀模拟页 | 策略下拉、库存/请求数输入校验、任务进度轮询、耗时图表、WebSocket 实时日志 | SockJS/STOMP、Chart.js 渲染 |
| V07 | 顾客端登录页 | 使用 `admin123/aa123456` 能否登录、错误提示、跳转首页 | 顾客端源码 `USE_MOCK=true` 时走本地 mock（mock 只认 `test03/aa123456`），必须人工确认运行版本是否关闭 mock |
| V08 | 顾客端首页/详情 | 商品卡片、详情、库存/倒计时、图片展示 | 页面渲染 |
| V09 | 顾客端下单/订单 | 点击“立即秒杀”后的暴露地址、下单成功提示、订单列表/详情/取消、支付跳转 | 需要页面会话与交互；若仍为 mock，下单不落库，必须核对后端数据 |
| V10 | 双账号订单隔离 | 用两个不同账号分别下单后查看“我的订单”，确认只能看到自己的订单 | 需要两个账号的浏览器会话 |

## 6. 代码审阅发现的风险点（执行时重点确认）

1. 顾客端 `goodskill-customer-ui/src/api/index.js` 中 `USE_MOCK = true` 是硬编码，页面所有请求返回本地 mock，不会调用后端；若演示环境未改造，顾客端页面测试只能验证 UI，不能验证接口联调。
2. 网关 `SaTokenConfiguration` 中 `request.mutate().header(X-User-Id, ...)` 的结果没有写回 exchange，`X-User-Id` 可能不会透传给下游；若如此，订单 `userId` 为空，顾客“我的订单”按用户隔离会失效（可能串单）。建议用双账号验证并查 Mongo 订单的 `userId` 字段。
3. 重复下单时数据库唯一键冲突被 `reduceNumber` 吞掉，统一返回“秒杀失败，库存不足”，提示语义不准确（D04 会记录该现象）。
4. 参数校验失败与业务失败大多返回 HTTP 200，仅 `code=500`，脚本与后续断言都必须以 `code` 为准。
5. Redis+Mongo 策略只操作 Redis 计数与 Mongo 订单，不扣减数据库库存；因此该策略不能用 `seckill.number` 判断结果，需用 Mongo 订单数。
6. 秒杀任务的耗时统计使用静态 `StopWatch`，多个任务并发时任务信息可能互相覆盖；脚本不依赖 `task-info`，只以成功数为判据。
7. `/api/**` 路由来自 Nacos 动态配置；如果环境只起了服务未导入路由，接口会 404。执行时若大量用例同时失败，先检查网关路由。
8. 管理端商品图片依赖 MinIO/OSS，图片 404 只影响展示，不影响列表接口结论。

## 7. 结果回报格式（执行后填写）

| 编号 | 结果 | HTTP | code | 关键响应/证据 | 备注 |
|---|---|---|---|---|---|
| A01 |  |  |  |  |  |
| ... |  |  |  |  |  |

对每个 FAIL 附：现象、复现步骤（脚本用例编号 + 命令）、期望、实际、影响范围、严重级别。
