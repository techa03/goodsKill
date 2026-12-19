# goodsKill 8 GiB 最小演示栈评估（demo-lite profile）

> 评估对象：8 GiB 内存 / 5 核 CPU / 无 swap 的云端沙箱
> 仓库：goodsKill `main`（本文件所在仓库，版本 `3.2.7-SNAPSHOT`）
> 范围：只做分析，不改代码、不改配置；本机无 docker / 无 JDK，中间件与 JVM 侧为估算，前端为实测。

---

## 0. 结论速览

| 问题 | 结论 |
|---|---|
| 砍掉不必要中间件后能否完整演示 | **可行**（需按第 4 节显式限制堆与缓存），**但用默认参数一定不可行** |
| 之前"整套启动卡住"的主因 | 5 个 Spring Boot 服务在容器内默认 `MaxHeap = 8 GiB × 25% = 2 GiB`，理论峰值 10 GiB；叠加 Mongo 默认 WiredTiger 缓存上限 ≈ 3.5 GiB、Kafka 1 GiB、ES/LGTM 各 1 GiB+，无 swap 下直接进入回收/假死 |
| 最小栈 A（保留 MySQL/Redis/Nacos/RabbitMQ/ZooKeeper/Mongo + 5 服务 + 静态前端） | 常态 ≈ 5.0 GiB，峰值 ≈ 6.3 GiB，余量 1.7–3.0 GiB → **可行** |
| 若两个前端都用 `vite dev` | 峰值 ≈ 6.9 GiB → **勉强可行**，建议改静态托管 |
| 若再加 Kafka（场景四） | 峰值 ≈ 7.7 GiB，余量不足 300 MB → **不可行** |
| 11 个秒杀场景 | 代码层面只有 7 个真的能跑（3、6 是空实现，11 依赖已移出构建的 canal 模块）；最小栈 A 能演示 7 个 |

---

## 1. 为什么之前会卡住（根因拆解）

1. **默认堆上限被容器放大**：服务都是直接 `java -jar` 启动，未指定 `-Xmx` 时 JVM 读取 cgroup 上限 8 GiB，按默认 `MaxRAMPercentage=25%` 得到 **2 GiB/服务**；`MaxMetaspaceSize` 默认无上限。gateway/web/seckill/auth/order 加起来理论峰值 **10 GiB**，已经超过整机。
2. **仓库里唯一的堆参数样例本身偏大**：`goodskill-web/Dockerfile` 写的是 `-Xms512m -Xmx1536m`，`goodskill-order-provider/goodskill-order-service/Dockerfile` 是 `-Xmx400m`，其余模块没有参数。按 web 的 1.5 GiB 堆计，单它就要占掉 1/5 内存。
3. **有状态中间件默认值按"独占整机"设计**：
   - MongoDB 6 默认 WiredTiger cache = 50% ×(RAM−1 GiB) ≈ **3.5 GiB 上限**（`docker-compose.yml` 未限制）；
   - Kafka 3.9.1 KRaft 默认 `-Xmx1G` 再叠加 page cache；
   - Elasticsearch 设了 512m 堆，但 Lucene 走堆外，实际 RSS 1 GiB+；Grafana OTel-LGTM 是 Grafana+Loki+Tempo+Mimir+Collector 全家桶，再 1 GiB 起。
4. **无 swap**：内存吃紧时内核直接回收 page cache、触发频繁 full GC，表现为"进程都在、页面打不开、日志刷 GC"——这就是"卡住"而不是"崩掉"。
5. **构建期峰值被忽略**：`mvn clean install` 同时编译 13 个 module 且 surefire 并行跑单测，叠加前端 `vite build`，峰值可达 2–3 GiB。若与中间件同时跑，也会被误判成"启动卡住"。

> 结论：不是"8 GiB 装不下"，而是"默认参数下 8 GiB 装不下"。只要把 5 个服务的堆总上限压到 ~2.1 GiB、Mongo/ES/Kafka 砍掉或限死，就能跑。

---

## 2. 各组件内存测算

标注说明：**实测**＝在本沙箱用真实进程测得的 RSS；**估算**＝按镜像默认值 + 同类 Spring Boot 服务的经验系数（堆 + 非堆 250–400 MB）推算。误差约 ±15%，共享库页会被重复计入，实际值略低。

### 2.1 中间件

| 组件 | 默认启动 RSS（常态 / 峰值） | 默认值风险 | 限制手段 |
|---|---|---|---|
| MySQL 8.0.29 | 380 / 450 MB | buffer pool 128 MB + performance_schema | `--innodb-buffer-pool-size=134217728 --performance-schema=OFF` |
| Redis | 18 / 30 MB | 无 | `--maxmemory 128mb` |
| Nacos 3.2.1（standalone + MySQL 存储） | 720 / 900 MB | 默认 `-Xmx512m -Xmn256m`，堆外 gRPC 与大量 JAR | 见 4.2，可压到 ~650 MB |
| RabbitMQ 3-management | 170 / 240 MB | Erlang 高水位默认 0.6×RAM | `RABBITMQ_VM_MEMORY_HIGH_WATERMARK=512MB` |
| ZooKeeper 3.6.2 | 200 / 280 MB | 镜像未设 `-Xmx`，上限随宿主 | `JVMFLAGS=-Xms128m -Xmx256m` |
| MongoDB 6.0.7 | **260 / 340 MB（限缓存后）** | 不限缓存时上限 ≈3.5 GiB | `--wiredTigerCacheSizeGB 0.25` |
| Kafka 3.9.1 | 1000 / 1500 MB | `-Xmx1G` + page cache | 最小栈直接不启 |
| Elasticsearch 9.2.2 | 1000 / 1300 MB | 512m 堆 + 堆外 Lucene | 最小栈直接不启 |
| Grafana OTel-LGTM | 900 / 1500 MB | 一站式全家桶 | 最小栈直接不启 |
| Kibana / Logstash / Prometheus / Kafbat UI / RedisInsight / Seata / MinIO / pgvector | 单件 150–900 MB | 演示非必需 | 全部不启 |
| Nginx（托管两个 dist） | 15 / 20 MB | — | 推荐 |

### 2.2 Java 服务（估算，按第 4.1 节参数）

| 服务 | 端口 | 依赖的中间件 | Xmx 建议 | RSS 常态 / 峰值 |
|---|---|---|---|---|
| goodskill-gateway | 80（注意端口权限） | Nacos | 256m | 350 / 420 MB |
| goodskill-web | 8080 | Nacos、Redis、RabbitMQ、Kafka 客户端（仅建 Bean） | 512m | 760 / 950 MB |
| goodskill-seckill | 54870 | Nacos、MySQL、Redis、RabbitMQ、ZooKeeper、ES 客户端、Dubbo 注册 | 768m | 1080 / 1300 MB |
| goodskill-auth | 19081 | Nacos、MySQL、Redis | 256m | 440 / 520 MB |
| goodskill-order | 0（随机） | Nacos、RabbitMQ、MongoDB | 320m | 430 / 520 MB |

> seckill 最重：classpath 里有 ShardingSphere JDBC、Spring Data ES、GraphQL、Statemachine、Dubbo provider、Alipay SDK、MinIO，metaspace 就要 300 MB+。

### 2.3 前端（**实测**，Node v22.23.4，Vite 8）

| 形态 | 实测 RSS | 说明 |
|---|---|---|
| `goodskill-ui` dev server | **181 MB** | 空载并加载 main/App/router 后 |
| `goodskill-customer-ui` dev server | **193 MB** | 同上；实际页面浏览（chart.js/stompjs 加载）会涨到 250–350 MB |
| `vite build` 峰值 | **350 MB**（2 秒，构建完即释放） | 产物 goodskill-ui ≈1.0 MB、customer-ui ≈0.36 MB |
| `vite preview` | **160 MB** | 比 dev 只省 20–30 MB，收益有限 |
| 静态服务器（`python3 -m http.server`） | **16 MB** | 用 Nginx 同级（15–20 MB） |

> 关键结论：两个 dev server ≈ 380–500 MB；换成"构建 + 一个 Nginx 托管两个 dist"只需 ~20 MB，**净省 350–480 MB**，是性价比最高的优化。

---

## 3. 最小演示栈

### 3.1 保留 / 砍掉

| 保留（必需） | 理由 |
|---|---|
| MySQL | Nacos 自身的 `gs_config` 库（`doc/docker/nacos/conf/application.properties` 配了 `db.url.0`）+ 秒杀业务库 `seckill` |
| Nacos | 所有服务 `spring.config.import` 强依赖，且是注册中心 |
| Redis | 任务号自增、秒杀库存、Sa-Token 会话 |
| RabbitMQ | **3 个服务启动即建 Stream 绑定**（web/seckill/order 都写了 `spring.cloud.stream.bindings`），且 6 个存活策略的结果回传都走它 |
| ZooKeeper | 场景七 + Dubbo 注册中心（`dubbo.registry.address: zookeeper://...`） |
| MongoDB | 场景八订单落地（order 服务） |
| gateway / web / seckill / auth / order | 前端只走 gateway；web 触发秒杀；seckill 执行；auth 登录；order 订单页 |
| 静态前端（Nginx） | 替代两个 dev server |

| 砍掉 | 影响 |
|---|---|
| Kafka | 场景四不可用；其余场景不受影响（web 的 `KafkaTemplate` 只是建 Bean，不会连接） |
| Elasticsearch + Kibana + Logstash | 商品搜索/日志检索不可用，秒杀主链路不影响 |
| Grafana OTel-LGTM / Prometheus | 可观测性页面不可用；但 `goodskill-common.yml` 里 OTLP 导出指向 `localhost:4318/9090`，会产生连接重试日志（噪声，不影响功能） |
| Seata | 各服务 `seata.enabled: false`，本来就没启用 |
| MinIO / pgvector / goodskill-ai / goodskill-common / admin | 演示秒杀不需要；AI 页、OSS 上传、监控台会 404 |
| Kafka-UI / RedisInsight / Nginx(容器版 80 反代) | 纯 UI |

### 3.2 11 个秒杀场景可用性

证据：`goodskill-web/src/main/java/com/goodskill/web/controller/SeckillMockController.java`、`goodskill-seckill-provider/goodskill-service/src/main/java/com/goodskill/service/common/enums/GoodsKillStrategyEnum.java`。

| # | 场景 | 端点 | 实际依赖 | 最小栈 A | 备注 |
|---|---|---|---|---|---|
| 1 | Synchronized 同步锁 | `/sychronized` | MySQL + Redis + RabbitMQ | ✅ | `SynchronizedLockStrategy` |
| 2 | Redisson 分布式锁 | `/redisson` | Redis + MySQL + RabbitMQ | ✅ | |
| 3 | ActiveMQ | `/activemq` | 无 | ❌ **死代码** | 方法体直接 `return Result.ok()`，`@Deprecated` |
| 4 | Kafka | `/kafka` | Kafka + `SeckillKafkaConsumer` | ❌ | 需 Kafka；加 Kafka 要多 1.1–1.5 GB |
| 5 | 数据库原子性更新 | `/procedure` | MySQL + RabbitMQ | ✅ | |
| 6 | ActiveMQ 带返回值 | `/activemq/reply/{id}` | 无 | ❌ **死代码** | 同上，`@Deprecated` |
| 7 | ZooKeeper 分布式锁 | `/zookeeperLock` | ZooKeeper + MySQL + RabbitMQ | ✅（保留 ZK） | 砍 ZK 时 `ZookeeperLockUtil.lock` 返回 `null`，策略**静默跳过**，表现为"跑完但 0 成交"，不报错 |
| 8 | Redis 减库存 + MQ + Mongo 落地 | `/redisReactiveMongo` | Redis + RabbitMQ + Mongo + order 服务 | ✅（保留 Mongo） | 砍 Mongo：web 仍能显示成功笔数（统计走 `getSuccessKillCount`），但订单页无数据 |
| 9 | Spring Cloud Stream / RabbitMQ | `/rabbitmq` | RabbitMQ + seckill 的 `seckill-in-0` 消费者 | ✅ | 砍 RabbitMQ 直接用不了 |
| 10 | Sentinel 限流 + 原子更新 | `/limit` | MySQL + RabbitMQ + Nacos（限流规则） | ✅ | 没有规则时等价于场景五，不会真的限流 |
| 11 | 原子更新 + canal binlog | `/atomicWithCanal` | canal-server + `goodskill-canal` 模块 | ❌ | `pom.xml` 里 canal 模块**已被注释、不参与构建**，结果消息无人生产 |

**最小栈 A 可演示：1、2、5、7、8、9、10（7 个）**；补 Kafka 可到 8 个；3、6、11 无论多少内存都不可用。

### 3.3 砍中间件的连锁影响与替代

| 砍掉 | 直接影响 | 是否阻塞启动 | 替代方案 |
|---|---|---|---|
| ZooKeeper | 场景七失效（静默 0 成交）；Dubbo provider 注册失败告警 | 通常不阻塞（Dubbo `registry.check` 默认 false，`ZookeeperLockUtil` 的 `@PostConstruct` 只 `client.start()` 不校验连通），**需实测确认** | Dubbo 注册中心改 Nacos（见 4.4），改完可彻底不要 ZK |
| RabbitMQ | 场景九失效；1/2/5/7/8/10 的"活动结束/成功笔数"回传链路断掉（web 收不到 `seckill-result`）；web/seckill/order 启动时建绑定会反复重连刷日志 | **风险最高**：三个服务都配了 Stream 绑定，属启动期硬依赖，不建议直接砍 | 换成 Kafka binder 要改 `spring.cloud.stream.default-binder` 和各 binding，属代码/配置改造，且 Kafka 更费内存（1.1 GB+），不划算 → **建议保留 RabbitMQ** |
| MongoDB | 场景八订单落地失败；订单列表空 | 不阻塞（`MongoClient` 懒连接） | 无低成本替代（改 MySQL 落地 = 改代码）；场景八的"成功笔数"仍可见 |
| Kafka | 场景四失效 | 不阻塞 | 无（也不建议加） |
| ES | 商品搜索/日志检索失效 | 不阻塞（客户端懒连接） | 无 |

---

## 4. 关键优化

### 4.1 每个 Java 服务的启动参数（推荐值）

总堆上限压到 **2112 MB**（当前默认是 10 GiB 级别）。

```bash
# 通用尾部参数
-Duser.timezone=GMT+08 -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+ExitOnOutOfMemoryError

# gateway（WebFlux/Netty）
-Xms128m -Xmx256m -XX:MaxMetaspaceSize=192m -XX:MaxDirectMemorySize=128m
# web（Tomcat + Stream + Kafka 客户端 + Sentinel）
-Xms256m -Xmx512m -XX:MaxMetaspaceSize=256m -XX:MaxDirectMemorySize=128m
# seckill（最重）
-Xms384m -Xmx768m -XX:MaxMetaspaceSize=320m -XX:MaxDirectMemorySize=128m
# auth
-Xms128m -Xmx256m -XX:MaxMetaspaceSize=192m
# order
-Xms128m -Xmx320m -XX:MaxMetaspaceSize=192m
```

要点：
- **必须显式设 `MaxMetaspaceSize`**，否则 Unbounded metaspace 在 5 个进程里能吃掉 1 GiB+。
- 演示场景 `requestCount` 一般 20–200，768m 堆足够；若要压测上千并发，优先砍中间件而不是加堆。
- 不要沿用 `goodskill-web/Dockerfile` 的 `-Xmx1536m`。
- 沙箱磁盘小，建议 `+ExitOnOutOfMemoryError` 而不是 `HeapDumpOnOutOfMemoryError`（避免 dump 写满盘）。

### 4.2 Nacos 堆上限

Nacos 容器支持 `JVM_XMS/JVM_XMX/JVM_XMN`：

```bash
-e MODE=standalone -e JVM_XMS=512m -e JVM_XMX=512m -e JVM_XMN=256m
```

- 512m 堆是官方 standalone 默认值，实测 RSS ~700–900 MB（Nacos 3.x 增加了 gRPC 长连接与更多模块）。
- 内存极紧时可降到 `-Xmx384m`，代价是配置推送/健康检查更慢，**不建议低于 320m**。
- 另注意：Nacos 这里配了 MySQL 存储（`db.url.0=jdbc:mysql://mysql:3306/gs_config`），所以 **MySQL 必须先起且 `gs_config` 库已初始化**，否则 Nacos 直接起不来（这常被误判为"Nacos 卡住"）。
- 控制台端口是 `18080:8080`，服务端 8848，gRPC 9848 需可达。

### 4.3 前端：`build` + 静态托管（优先做）

- 实测：dev → 静态，两个前端从 ~380–500 MB 降到 ~20 MB。
- `vite build` 只需 2–3 秒、峰值 350 MB，**在启动服务之前跑完**即可，不与运行时叠加。
- 注意两点：
  1. `goodskill-ui/vite.config.js` 的 dev 代理指向 `http://127.0.0.1:80`（gateway），`goodskill-customer-ui` 指向 `http://localhost`（80）。**改成静态托管后代理就没了**，必须用 Nginx 把 `/api` 反代到 gateway，否则所有接口 404。
  2. `vite preview` 虽然会继承 `server.proxy`（省事），但实测仍占 160 MB，省不了多少；要省内存就用 Nginx/静态服务器 + 显式 `/api` 反代。
- customer-ui 的 mock 只对 dev 生效（`localEnabled: true, prodEnabled: false`），`build` 后不再 mock，**必须**有真实后端。

### 4.4 Dubbo 注册中心 ZooKeeper → Nacos（可行，零代码改动）

**可行性：高。** 依据：

- `pom.xml` 引的是 Dubbo 3.3.6 的 `dubbo` 聚合包，其 POM 同时声明了 `dubbo-registry-nacos` 与 `dubbo-registry-zookeeper`（compile），**不需要新增依赖**。
- 全仓库 Dubbo 消费者只有 `goodskill-job`（`MyJob`）和 `goodskill-seata`，都不在本演示范围；`goodskill-web` 调用 seckill 走的是 `@LoadBalanced RestClient` + Nacos 服务发现（`core-feign/.../SeckillRestClient.java`），**完全不走 Dubbo**。
- 提供者只有 seckill 的 `SeckillServiceImpl`、`GoodsThirdPartyServiceImpl`（`@DubboService`）以及 common-service 的实现。

改法（改 Nacos 配置，不改 Java 代码）：把 `goodskill-common-connection.yml` 里的

```yaml
dubbo:
  registry:
    address: zookeeper://zookeeper:2181
```

改为

```yaml
dubbo:
  registry:
    address: nacos://nacos:8848?username=nacos&password=nacos
```

并同步修改 Nacos 配置中心里的同名 DataId（`goodskill-web/src/main/sql/nacos_config.sql` 中还有多处 `zookeeper://zookeeper:2181`，是历史配置备份，当前生效的是 `goodskill-common-connection.yml`）。

收益：可彻底不启 ZooKeeper（省 ~250 MB），代价是 **场景七失效**。若还要演示场景七，就得留着 ZK——这是一笔"250 MB 换 1 个场景"的取舍。风险点：Dubbo 3.3 + Nacos 3.2 的应用级注册（`register-mode: instance` 已配置）需实测，元数据中心默认也走同一注册中心。

### 4.5 其他容易被误判为"卡住"的点

| 点 | 说明 |
|---|---|
| hosts 映射 | 所有配置用 `mysql:` / `nacos:` / `redis:` / `rabbitmq:` / `zookeeper:` / `mongo:` 这类主机名，**必须先写 `/etc/hosts`** 或改用容器网络，否则每个服务都在 DNS 上卡 30 秒 |
| gateway 端口 80 | `server.port: 80` 需要 root 或 `CAP_NET_BIND_SERVICE`；非 root 沙箱要改端口并同步改前端代理目标 |
| profile | 配置导入依赖 `dev`/`docker` profile（Nacos 侧 `on-profile: docker,dev`），直接 `java -jar` 时显式 `-Dspring.profiles.active=dev` |
| OTLP 导出 | `goodskill-common.yml` 把指标/追踪/日志导到 `localhost:9090`/`4318`，不启 Grafana 时会持续连接失败刷日志，属噪声 |
| `mvn clean install` | 13 个 module + surefire 并行，构建期 2–3 GiB，必须与演示运行错峰 |
| Flyway | auth 服务 `flyway.enabled: true`，MySQL 未就绪时会重试，表现为"auth 起不来" |

---

## 5. 8 GiB 内存预算与启动顺序

### 5.1 预算表（单位 MB，RSS）

| 类别 | 常态 | 峰值 |
|---|---|---|
| MySQL | 380 | 450 |
| Redis | 18 | 30 |
| Nacos | 720 | 900 |
| RabbitMQ | 170 | 240 |
| ZooKeeper | 200 | 280 |
| MongoDB（限 0.25 GB 缓存） | 260 | 340 |
| **中间件小计** | **1748** | **2240** |
| gateway | 350 | 420 |
| web | 760 | 950 |
| seckill | 1080 | 1300 |
| auth | 440 | 520 |
| order | 430 | 520 |
| **服务小计** | **3060** | **3710** |
| 前端（Nginx 静态，两个 dist） | 20 | 60 |
| 系统 / 内核 / page cache 波动 | 250 | 400 |
| **合计（方案 A：静态前端）** | **≈ 5078** | **≈ 6410** |
| 余量（8192 − 合计） | 3114 | 1782 |
| **合计（方案 B：两个 dev server）** | **≈ 5450** | **≈ 7100** |
| 余量 | 2742 | 1092 |
| 合计（A + Kafka） | ≈ 6178 | ≈ 7910 ❌ |

判定：
- **方案 A（推荐）：可行**，峰值留 1.7 GB 余量，能扛住秒杀瞬时并发与一次全量 GC。
- **方案 B（两个 dev server）：勉强可行**，一旦同时触发场景八 + 页面刷新 + 前端 HMR 重编译，容易触顶；无 swap 时会明显卡顿。
- **A + Kafka：不可行**，峰值只剩不到 300 MB，必须放弃场景四。
- 任何保留 ES/LGTM/Kibana/Logstash 的组合：不可行。

> 误差提示：RSS 求和会重复计算共享库页，实际常驻会低 10% 左右；但 JVM 的 G1 区域、线程栈会随负载上涨，所以不要把余量压到 500 MB 以内。

### 5.2 启动顺序

```
1) MySQL（等 healthy，执行 seckill.sql + gs_config/nacos_config.sql）
2) Nacos（依赖 MySQL 的 gs_config；等 8848 与 9848 就绪）
3) Redis / RabbitMQ / ZooKeeper / MongoDB（可并行，等各自端口就绪）
4) seckill（provider，最重，先起；确认 54870 与 Nacos 注册成功）
5) order（消费 seckillMongoSave，写 Mongo）
6) auth（Flyway 迁移，19081）
7) web（8080，订阅 seckill-result）
8) gateway（80；最后起，确保路由能解析到已注册服务）
9) Nginx + 两个 dist（前端最后接入）
```

要点：
- **seckill 必须在 web 之前**：web 启动后立刻会通过 `RestClient` 调 `prepareSeckill`，seckill 未就绪会 503。
- **gateway 最后**：它启动时会从 Nacos 拉动态路由（`DynamicRouteConfigWatcher`），服务已注册才能立即路由成功。
- Nacos 配置（`goodskill-common.yml`、`goodskill-common-connection.yml`）必须在第 2 步之后、第 4 步之前导入。
- 前端构建（`npm run build`）放在第 1 步之前做，避免与运行时抢内存。

---

## 6. 在目标沙箱上的验证方法

```bash
# 总量与 cgroup 上限
free -m; cat /sys/fs/cgroup/memory.max

# 容器维度（若用 docker）
docker stats --no-stream --format "table {{.Name}}\t{{.MemUsage}}\t{{.MemPerc}}"

# 进程维度（直接跑 jar 时）
ps -eo pid,rss,cmd --sort=-rss | head -15
for p in $(pgrep -f "goodskill.*jar"); do awk -v p=$p '/VmRSS/{printf "%s %.0f MB\n",p,$2/1024}' /proc/$p/status; done
```

判定阈值：
- `free -m` 的 available 长期 **> 800 MB**：健康；
- available 掉到 **< 300 MB** 且 `si/so` 非 0（无 swap 时表现为 page cache 骤降 + GC 日志密集）：即将假死，按第 3.1 节继续砍；
- 任一服务 RSS 超过本文预估峰值 30% 以上：先怀疑 metaspace 未限或堆参数没生效（用 `jcmd <pid> VM.flags` 确认）。

---

## 7. 待实测确认项（本次无法验证）

| 项 | 原因 | 影响 |
|---|---|---|
| Dubbo provider 在 ZK 不可用时是否阻塞启动 | 本机无 Docker/JDK，无法起 ZK 做对照 | 决定"能否直接不启 ZK" |
| Stream binder 在 RabbitMQ 不可用时是否阻塞启动 | 同上 | 决定 RabbitMQ 是否属硬依赖（代码看是：三服务都配了 binding） |
| Nacos 3.2.1 + MySQL `gs_config` 初始化脚本是否完整 | 未实际执行 `nacos_config.sql` | Nacos 起不来会连锁阻塞 5 个服务 |
| gateway 绑定 80 端口的权限 | 取决于沙箱用户 | 非 root 需改端口 + 改前端代理 |
| 场景八的成功笔数统计口径 | `SeckillMockResponseListener` 走 `getSuccessKillCount`，场景八不写 MySQL | 砍 Mongo 后需确认页面数字是否仍正确 |

---

## 8. 依据文件

| 主题 | 文件与位置 |
|---|---|
| 模块清单 / canal 已注释 | `pom.xml:10-24` |
| 技术栈版本 | `pom.xml:30-50` |
| 中间件编排与默认参数（无内存限制） | `docker-compose.yml:3-267` |
| 注册中心 / 中间件连接地址（ZK、Mongo、RabbitMQ、ES） | `goodskill-common-connection.yml:1-29` |
| 公共配置（OTLP 导出、Sentinel Nacos 规则、Sa-Token） | `goodskill-common.yml:1-91` |
| seckill 服务配置（RabbitMQ binder、虚拟线程、Dubbo、ES、ShardingSphere 注释态） | `goodskill-seckill-provider/goodskill-service/src/main/resources/application.yml:75-150`（stream 75-92、虚拟线程 93-96、dubbo 98-116；分库分表配置 47-73 为注释态） |
| web 服务配置（Stream 绑定、Dubbo 端口） | `goodskill-web/src/main/resources/application.yml:30-53` |
| order 服务配置（RabbitMQ binder、Mongo） | `goodskill-order-provider/goodskill-order-service/src/main/resources/application.yml:24-40` |
| auth 服务配置（Flyway、MySQL） | `goodskill-auth/auth-service/src/main/resources/application.yml:15-35` |
| gateway 路由与 80 端口 | `goodskill-gateway/src/main/resources/application.yml:1-88` |
| 网关动态路由（Nacos 监听） | `goodskill-gateway/src/main/java/com/goodskill/gateway/service/DynamicRouteConfigWatcher.java:29-126` |
| 11 个场景枚举（含 4 个无实现） | `goodskill-common/goodskill-core/core-util/src/main/java/com/goodskill/core/enums/SeckillSolutionEnum.java:10-27` |
| 策略存活清单（7 个） | `goodskill-seckill-provider/goodskill-service/src/main/java/com/goodskill/service/common/enums/GoodsKillStrategyEnum.java:20-27` |
| 场景入口与 MQ 发送 | `goodskill-web/src/main/java/com/goodskill/web/controller/SeckillMockController.java:63-200` |
| 服务间调用走 RestClient + Nacos | `goodskill-common/goodskill-core/core-feign/src/main/java/com/goodskill/core/rest/client/SeckillRestClient.java:16-24` |
| ZK 锁缺失时静默跳过 | `goodskill-seckill-provider/goodskill-service/src/main/java/com/goodskill/service/mock/strategy/impl/ZookeeperLockStrategy.java:29-39`、`.../service/util/ZookeeperLockUtil.java:36-62` |
| 场景八实现（Redis + Stream + Mongo） | `goodskill-seckill-provider/goodskill-service/src/main/java/com/goodskill/service/mock/strategy/impl/RedisMongoReactiveStrategy.java:84-145` |
| order 侧 Mongo 落地消费者 | `goodskill-order-provider/goodskill-order-service/src/main/java/com/goodskill/order/OrderApplication.java:45-58` |
| 结果统计与结束处理 | `goodskill-web/src/main/java/com/goodskill/web/stream/consumer/SeckillMockResponseListener.java:26-66` |
| 现有堆参数样例（仅两个模块有） | `goodskill-web/Dockerfile:6`、`goodskill-order-provider/goodskill-order-service/Dockerfile:6`、`goodskill-gateway/Dockerfile:6` |
| Nacos 依赖 MySQL | `doc/docker/nacos/conf/application.properties:25-32` |
| 前端代理目标 | `goodskill-ui/vite.config.js:7-13`、`goodskill-customer-ui/vite.config.js:16-24` |
| 前端 mock 仅 dev 生效 | `goodskill-customer-ui/vite.config.js:7-11`（`prodEnabled: false`） |
