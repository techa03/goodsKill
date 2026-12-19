# 秒杀策略矩阵（存量梳理）

> 适用范围：`goodskill-seckill-provider`（策略实现）与 `goodskill-web`（模拟入口）。
> 目的：改造前统一“11 个场景 / 7 个策略实现”的真实依赖、存活状态与去留建议，避免误删或重复改造。
> 说明：本表以当前代码为准；场景三、六为历史遗留空实现，场景十一的 canal 模块已停用。

## 一、场景总表

| 场景 | 入口（goodskill-web） | 策略枚举 | 实现类 | 运行时依赖 | 状态 | 建议 |
|---|---|---|---|---|---|---|
| 一 同步锁 | `POST /sychronized` | `SYCHRONIZED` | `mock/strategy/impl/SynchronizedLockStrategy` | MySQL、Redis（任务号）、RabbitMQ（结果回传）、Nacos | 可用，仅单机有效 | 保留 |
| 二 Redisson 分布式锁 | `POST /redisson` | `REDISSON_LOCK` | `RedissonStrategy` | MySQL、Redis、RabbitMQ、Nacos | 可用 | 保留 |
| 三 ActiveMQ | `POST /activemq` | 无 | 空实现（`@Deprecated`） | 无 | 已废弃 | 保留占位，不再维护 |
| 四 Kafka | `POST /kafka` | `KAFKA_MQ` | `SeckillKafkaConsumer` + `SeckillProcedureExecutor` | MySQL、Redis、Kafka、RabbitMQ、Nacos | 可用 | 保留 |
| 五 数据库原子更新 | `POST /procedure` | `ATOMIC_UPDATE` | `SeckillProcedureExecutor` | MySQL、Redis、RabbitMQ、Nacos | 可用；**不是存储过程** | 保留，修正文案 |
| 六 实时返回结果 | `POST /activemq/reply/{seckillId}` | 无 | 空实现（`@Deprecated`） | 无 | 已废弃 | 保留占位，不再维护 |
| 七 ZooKeeper 分布式锁 | `POST /zookeeperLock` | `ZOOKEEPER_LOCK` | `ZookeeperLockStrategy` + `ZookeeperLockUtil` | MySQL、Redis、ZooKeeper、RabbitMQ、Nacos | 可用（P0 已修复抢锁失败仍执行的问题） | 保留 |
| 八 Redis 减库存 + Mongo 落地 | `POST /redisReactiveMongo` | `REDIS_MONGO_REACTIVE` | `RedisMongoReactiveStrategy` | MySQL、Redis、RabbitMQ、MongoDB、goodskill-order 服务、Nacos | 可用，依赖链最长 | 保留，文档标注依赖 |
| 九 Spring Cloud Stream | `POST /rabbitmq` | `RABBIT_MQ` | `StreamBridge` → `seckill-in-0` | MySQL、Redis、RabbitMQ、Nacos | 可用 | 保留 |
| 十 Sentinel 限流 | `POST /limit` | `SENTINEL_LIMIT` | `SentinelLimitStrategy` | MySQL、Redis、RabbitMQ、Nacos（流控规则 data-id）、Sentinel 控制台 | 可用（P0 已修复 blockHandler 签名）；未配规则时等同场景五 | 保留，补规则说明 |
| 十一 Canal | `POST /atomicWithCanal` | `ATOMIC_CANAL` | `AtomicWithCanalStrategy` | MySQL、Redis、RabbitMQ、Nacos | canal 模块已注释停用，实现为本地锁对照演示 | 保留并标注“非真实 canal” |

补充：

- 所有入口都会先向 Redis 写入 `SECKILL_TASK_ID_COUNTER`，因此**即使只演示场景一也必须有 Redis**。
- 场景三、六的接口只返回 `Result.ok()`，用于保持对外契约与 UI 列表完整，不属于可演示能力。
- 场景十一不再发送“活动结束”结果消息，控制台不会出现最终成功笔数，属于预期行为。

## 二、7 个策略实现

| 实现类 | 兜底并发控制 | 分布式可用 | 备注 |
|---|---|---|---|
| `SynchronizedLockStrategy` | JVM `synchronized` + 本地 Map | 否 | 与场景十一实现几乎重复 |
| `RedissonStrategy` | Redisson `RLock` | 是 | 锁粒度为 seckillId |
| `SeckillProcedureExecutor` | DB `update ... where number > 0` | 是 | 名字含 Procedure，但不是存储过程 |
| `ZookeeperLockStrategy` | ZooKeeper 临时顺序节点 | 是 | 依赖 `zookeeper_ip` 配置 |
| `RedisMongoReactiveStrategy` | Redis Lua 计数 + Redisson 锁 | 是 | 计数依赖 order 服务落 Mongo 后回查 |
| `SentinelLimitStrategy` | Sentinel 流控 + DB 原子更新 | 是 | 规则需在 Nacos 配置 `goodskill-seckill-flow-rules` |
| `AtomicWithCanalStrategy` | JVM `synchronized` + 本地 Map | 否 | 原 canal 方案已停用，保留作对照 |

## 三、停用模块与保留策略

| 模块 | 现状 | 处理 |
|---|---|---|
| `goodskill-canal` | 根 `pom.xml` 中已注释，不参与构建 | 保留目录，不再维护；场景十一改为本地锁说明 |
| `goodskill-chat-provider` | 根 `pom.xml` 中已注释，不参与构建 | 保留目录，不再维护 |
| `goodskill-job` | 参与构建，但 ElasticJob 不支持 Spring Boot 4，无法启动 | 保留并在 README 标注“不可启动”，后续单独立项处理 |

## 四、本次死代码清理记录

以下代码已确认无引用后删除：

- `goodskill-service`：`controller/SeckillController`（Thymeleaf 视图接口，无模板文件，访问必然 404/500）及其单测
- `goodskill-service`：`SeckillMapper.reduceNumberOptimized` 及 `SeckillMapper.xml` 中对应语句
- `goodskill-service`：`pojo/vo/PageVO`、`pojo/vo/UserVO`
- `core-util`：`enums/SeckillStatEnum`、`enums/ActivityEvent`、`pojo/dto/AuthResponseDTO`、`util/GenerateProjectTreeUtil`

保留未删、但已无调用：

- `goodskill-web/src/main/sql/procedure.sql`：历史存储过程脚本，当前无 Java 调用；作为教学资料保留，后续确认后删除。
- `SeckillMockController` 场景三、六的空实现：保留接口占位。

## 五、回归网现状（goodskill-web）

| 测试类 | 状态 | 原因 | 建议 |
|---|---|---|---|
| `SeckillMockControllerTest` | `@Disabled` | 依赖线程池异步时序，断言依赖 `Thread.sleep`，结果不稳定 | 不改造成本高于收益，保持禁用；后续用可控 `TaskExecutor` 重写 |
| `MockMvcExampleTests` | `@Disabled` | `@SpringBootTest` 需要 Nacos/MySQL/Redis 等真实中间件 | 保持禁用，作为手工验证脚本参考 |

其它模块的 `@Disabled`（Kafka、ZooKeeper、多数据源、`BaseServiceConfigForTest`）均因强依赖外部中间件而禁用，未改动。

## 六、遗留问题（本次未改）

- `spring.profiles.active: dev` 在多个 `application.yml` 中存在，但仓库内没有 `application-dev.yml`；由于 Nacos 中存在 `*-dev` data-id，直接移除会改变配置来源，暂不修改。
- 分库分表（ShardingSphere）依赖仍在，但 `application.yml` 中的数据源配置为普通 MySQL，`sharding-sphere.yml` 未启用；README 的“支持数据库分库分表”描述需后续统一。
- `nacos_config.sql` 仍是旧版配置（含 JSP/OAuth2/旧服务名），与当前应用不匹配，建议由演示栈脚本统一生成。
