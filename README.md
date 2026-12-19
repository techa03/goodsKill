# 前言

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Java CI with Maven](https://github.com/techa03/goodsKill/actions/workflows/maven.yml/badge.svg?branch=main)](https://github.com/techa03/goodsKill/actions/workflows/maven.yml)
[![codecov](https://codecov.io/gh/techa03/goodsKill/branch/main/graph/badge.svg)](https://codecov.io/gh/techa03/goodsKill)
[![CodeQL](https://github.com/techa03/goodsKill/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/techa03/goodsKill/actions/workflows/codeql.yml)

项目命名为 **goodsKill** 一方面有商品秒杀的意思(好像有点chinglish的味道)，另外也可理解为 **good skill**，本项目就是希望搭建一套完整的项目框架，把一些好的技术和开发技巧整合进来（偏向于后端技术），方便学习和查阅。另外需要注意的是，实际项目中并不是使用越多技术栈越好，过多的技术栈引入会带来额外的维护成本以及使用成本。

本项目为模拟秒杀项目，提供统一秒杀模拟请求接口，技术上整体采用SpringMVC + Mybatis持久层框架，采用Dubbo3.x+原生RestClient完成服务间接口调用，服务注册发现以及配置中心使用Nacos，支持数据库分库分表、分布式事务，使用状态机完成数据状态间的转换（基于Spring Statemachine实现）。

集成了Spring AI服务，可以通过AI机器人完成模拟秒杀动作。

已集成基于 OpenTelemetry 的全链路可观测性能力，通过 Grafana OTel LGTM（内置 OpenTelemetry Collector / Grafana / Loki / Mimir / Tempo）一站式实现指标、日志、分布式追踪的统一观测。

本项目基于最新Spring Cloud 2025.x + Spring Boot 4.x + JDK21体系构建，目前比较简陋且有很多不完善的地方，真实的秒杀场景远比本项目中的实现方式复杂，本项目省略了真实场景中的部分技术实现细节，目前仅作学习参考之用，如果觉得本项目对你有帮助的请多多star支持一下👍~~~~。

> 附：码云项目链接 `https://gitee.com/techa/goodsKill`，clone速度慢的用码云仓库拉吧，不定期同步到码云~

## ✨ 技术选型

| 使用的工具或框架 | 名称 | 官网 |
|---|---|---|
| Spring Boot | Spring Boot框架 | https://spring.io/projects/spring-boot |
| MyBatis-Plus | MyBatis增强工具 | https://mp.baomidou.com/ |
| ZooKeeper | 分布式协调服务 | http://zookeeper.apache.org/ |
| Redis | 分布式缓存数据库 | https://redis.io/ |
| Kafka | 消息队列 | http://kafka.apache.org/ |
| RabbitMQ | 消息队列 | https://www.rabbitmq.com/ |
| MongoDB | Mongo数据库 | https://www.mongodb.com/ |
| MySQL | MySQL数据库 | https://www.mysql.com/ |
| PostgreSQL | PostgreSQL数据库 | https://www.postgresql.org/ |
| Elasticsearch | 全文搜索引擎 | https://www.elastic.co |
| Sharding-JDBC | 分库分表组件 | https://shardingsphere.apache.org |
| Spring Cloud Alibaba | Cloud Alibaba组件 | https://github.com/alibaba/spring-cloud-alibaba |
| Apache Dubbo | RPC服务远程调用框架 | https://github.com/apache/dubbo |
| Spring Cloud Gateway | 网关组件 | https://spring.io/projects/spring-cloud-gateway |
| Seata | 分布式事务解决方案 | http://seata.io/zh-cn/index.html |
| GraphQL | 一种用于 API 的查询语言 | https://docs.spring.io/spring-graphql/docs/current/reference/html |
| Spring Statemachine | Spring 状态机 | https://spring.io/projects/spring-statemachine |
| Sa-Token | 轻量级权限认证框架 | https://sa-token.cc/ |
| Flyway | 数据库版本控制工具 | https://flywaydb.org/ |
| MinIO | 对象存储服务 | https://min.io/ |
| Spring AI | AI组件 | https://spring.io/projects/spring-ai |
| OpenTelemetry | 可观测性追踪框架 | https://opentelemetry.io/ |

## 📝 项目模块介绍

```
goodsKill
|--goodskill-admin                          ||SpringBoot Admin监控服务端，支持Spring Cloud微服务发现
|--goodskill-ai                             ||AI机器人聊天服务
|--goodskill-gateway                        ||微服务API网关，统一服务鉴权，支持动态路由加载
|--goodskill-order-provider                 ||订单服务提供者
|--goodskill-seckill-provider               ||秒杀服务提供者
|--goodskill-spring-boot-starter            ||项目配置自动装配
|--goodskill-common                         ||公共服务(目前包含minio上传下载功能)
|--goodskill-web                            ||提供秒杀模拟接口访问
|--goodskill-job                            ||elastic-job定时任务
|--goodskill-seata                          ||集成nacos+dubbo+shardingjdbc+seata的分布式事务解决方案示例
|--goodskill-auth                           ||auth登录以及授权模块
|   |--auth-service                         ||基于Sa-Token框架的用户登录授权服务
|--goodskill-ui                             ||前端项目，基于Vue 3 + Vite构建的管理系统
|--goodskill-customer-ui                    ||C端用户前端项目，基于Vue 3 + Vite构建的秒杀商城
```

## 🔥🔥 秒杀方案

目前实现了 11 种秒杀方案（其中场景三、六已废弃，场景十一的 canal 模块已停用），通过`SeckillMockController`提供测试接口

各服务的 OpenAPI 描述可通过 springdoc 的 `/v3/api-docs` 端点获取（默认未集成聚合文档 UI）

Spring Boot Admin应用监控地址: `http://www.goodskill.com:19031`, 登录用户名密码：user/123456

* 场景一：Sychronized同步锁实现
* 场景二：Redisson分布式锁实现
* 场景三：ActiveMQ实现(已废弃)
* 场景四：Kafka消息队列实现
* 场景五：数据库原子性更新（`update set number = number - 1`，并非数据库存储过程）
* 场景六：实时等待秒杀处理结果(已废弃)
* 场景七：ZooKeeper分布式锁
* 场景八：使用Redis进行秒杀商品减库存操作，秒杀结束后异步发送MQ，使用MongoDB完成数据落地
* 场景九：Spring Cloud Stream实现
* 场景十：Sentinel限流+数据库原子性更新（未配置规则时使用本地默认QPS=100兜底）
* 场景十一：本地原子扣减（ConcurrentHashMap+synchronized，Canal 演示已停用），见 [秒杀策略矩阵](docs/seckill-strategy-matrix.md)

<details>
<summary>可在web控台查看秒杀结果，打印信息类似：</summary>

```text
2021-04-14 21:58:59.857  INFO [goodskill-web,df43cc8f59291c48,df43cc8f59291c48] 15808 --- [           main] o.s.w.controller.SeckillMockController   : 秒杀场景二(redis分布式锁实现)开始时间：Wed Apr 14 21:58:59 CST 2021,秒杀id：1000
2021-04-14 21:59:00.094  INFO [goodskill-web,144aa7910cca9520,2821cb8d62c5a908] 15808 --- [AClOSzbugzYng-1] o.s.w.s.c.SeckillMockResponseListener    : 秒杀活动结束，秒杀场景二(redis分布式锁实现)时间：Wed Apr 14 21:59:00 CST 2021,秒杀id：1000
2021-04-14 21:59:00.101  INFO [goodskill-web,144aa7910cca9520,2821cb8d62c5a908] 15808 --- [AClOSzbugzYng-1] o.s.w.s.c.SeckillMockResponseListener    : 最终成功交易笔数统计中。。。
2021-04-14 21:59:01.616  INFO [goodskill-web,144aa7910cca9520,2821cb8d62c5a908] 15808 --- [AClOSzbugzYng-1] o.s.w.s.c.SeckillMockResponseListener    : 最终成功交易笔数统计中。。。
2021-04-14 21:59:03.129  INFO [goodskill-web,144aa7910cca9520,2821cb8d62c5a908] 15808 --- [AClOSzbugzYng-1] o.s.w.s.c.SeckillMockResponseListener    : 最终成功交易笔数：10
2021-04-14 21:59:03.130  INFO [goodskill-web,144aa7910cca9520,2821cb8d62c5a908] 15808 --- [AClOSzbugzYng-1] o.s.w.s.c.SeckillMockResponseListener    : 历史任务耗时统计：StopWatch '': running time = 36159894800 ns
---------------------------------------------
ns         %     Task name
---------------------------------------------
4492195700  012%  秒杀场景四(kafka消息队列实现)
3164155900  009%  秒杀场景八(秒杀商品存放redis减库存，异步发送秒杀成功MQ，mongoDb数据落地)
6219218300  017%  秒杀场景十(Sentinel限流+数据库原子性更新)
9189080600  025%  秒杀场景七(zookeeper分布式锁)
3135926500  009%  秒杀场景五(数据库原子性更新update set num = num -1)
3342791800  009%  秒杀场景九(基于springcloud stream rabbitmq)
3343433700  009%  秒杀场景一(sychronized同步锁实现)
3273092300  009%  秒杀场景二(redis分布式锁实现)
```

</details>

## 🧰 开发环境版本说明

* JDK: OpenJDK21
* Sharding-JDBC: 5.5.0
* SpringCloud: 2025.x.x
* SpringBoot: 4.x.x
* SpringCloudAlibaba: 2025.x.x
* Apache Dubbo: 3.3.x
* 使用的Docker镜像

| 镜像 | 版本 | 端口         | 用户名密码 |
|---|---|------------|---|
| Nacos | 3.2.1 | 18080      | nacos:nacos（控制台） |
| Redis | latest | 6379       | 密码:123456 |
| Kafka | 3.9.1 | 9092       | 无 |
| Kafbat UI | latest | 38080:8080 | 无 |
| Mongo | 6.0.7 | 27017      | 无 |
| MySQL | 8.0.29 | 3306       | root:Password123 |
| Zookeeper | 3.6.2 | 2181       | 无 |
| Elasticsearch | 9.2.2 | 9200 9300  | 无 |
| Kibana | 9.2.2 | 5601       | 无 |
| RabbitMQ | latest | 5672 15672 | 无 |
| PostgreSQL | pgvector/pgvector:pg15 | 5432       | goodskill:Password123 |
| MinIO | latest | 9000       | root:password |
| Seata | 2.0.0 | 7091 8091  | seata:seata（控制台） |
| Grafana OTel LGTM | latest | 3000 (Grafana UI) / 4317 (OTLP gRPC) / 4318 (OTLP HTTP) | admin:admin（Grafana 控制台） |

## 🎯 快速开始

环境要求：JDK 21、Maven 3.9+、Docker / Docker Compose。

* 项目根目录`goodsKill`中执行：

```bash
  mvn clean install
  或
  #跳过单元测试
  mvn clean install -DskipTests
```

### 一条命令启动最小演示栈

```bash
  ./scripts/demo-up
```

该脚本会先构建演示所需模块，再执行 `docker compose --profile demo up -d --build`，启动：

* 中间件：MySQL、Nacos、Redis、ZooKeeper、RabbitMQ、Mongo
* 应用：goodskill-seckill、goodskill-web、goodskill-order、goodskill-auth、goodskill-gateway

说明：

* **ZooKeeper 是 Dubbo 的注册中心，必须启动**；缺少 ZooKeeper 时 seckill/web 无法完成服务发现。
* MySQL 首次启动会自动执行 `goodskill-web/src/main/sql` 下的初始化脚本；其中 `nacos_config.sql` 已由仓库根目录 `goodskill-common.yml`、`goodskill-common-connection.yml` 生成并写入 Nacos 公共配置，无需再到 Nacos 控制台手工添加。修改这两个根目录文件后，执行 `python3 doc/docker/nacos/generate-nacos-config.py` 重新生成 SQL 即可。
* 容器之间通过 compose 服务名互通，**不需要修改 hosts**；只有把应用直接跑在宿主机时才需要把 `nacos`、`mysql`、`redis`、`zookeeper`、`rabbitmq`、`mongo` 指向 `127.0.0.1`。
* 停止：`docker compose --profile demo down`；查看日志：`docker compose logs -f goodskill-web`。
* 如需启动 Kafka、Elasticsearch、Seata、MinIO 等可选组件：`docker compose --profile full up -d`。

启动后主要入口：

| 地址 | 说明 |
|---|---|
| `http://localhost` | 网关（管理端 UI 通过 `/api/web`、`/api/auth`、`/api/seckill`、`/api/order` 访问） |
| `http://localhost:18080/nacos` | Nacos 控制台，用户名密码 `nacos/nacos` |
| `http://localhost:54870` | 秒杀服务直连地址 |
| `http://localhost:8080` | 模拟秒杀 web 服务直连地址 |

前端为独立 Vue 工程，进入 `goodskill-ui` 后执行 `npm install && npm run dev`，默认访问 `http://localhost:5173`。

* 发送一个秒杀模拟请求：
秒杀活动id 1000，商品数量10，执行20次购买操作，使用sychronized同步锁执行，例如：

可直接使用以下命令发送模拟秒杀请求，每个秒杀活动seckillId对应唯一的一个商品id，每次执行接口时会有一个库存初始化动作，接口执行完成后可重复调用

**使用sychronized同步锁执行**

```bash
curl -X POST "http://localhost:8080/sychronized" \
-H "accept: */*" -H "Content-Type: application/json" -d \
"{ \"requestCount\": 20, \"seckillCount\": 10, \"seckillId\": 1000}"
```

**通过网关访问（与管理端 UI 同一路径）**

```bash
curl -X POST "http://localhost/api/web/sychronized" \
-H "accept: */*" -H "Content-Type: application/json" -d \
"{ \"requestCount\": 20, \"seckillCount\": 10, \"seckillId\": 1000}"
```

**使用Redisson分布式锁执行**

```bash
curl -X POST "http://localhost:8080/redisson" \
-H "accept: */*" -H "Content-Type: application/json" -d \
"{ \"requestCount\": 20, \"seckillCount\": 10, \"seckillId\": 1000}"
```

**使用Redisson分布式锁执行，支持动态配置后台线程池核心线程数以及最大线程数**

```bash
curl --location --request POST 'http://localhost:8080/limit' \
--header 'User-Agent: apifox/1.0.0 (https://www.apifox.cn)' \
--header 'Content-Type: application/json' \
--data-raw '{
    "maxPoolSize": 10,
    "seckillId": 1000,
    "corePoolSize": 2,
    "seckillCount": 100,
    "requestCount": 120
}'
```

请求默认异步执行，可在控制台查看执行日志，如果最终成功交易笔数等于商品数量10则表示没有出现超卖或者少卖问题。

### 手工启动（不使用 Docker 运行应用）

1. 启动 MySQL、Nacos、Redis、ZooKeeper、RabbitMQ、Mongo。
2. 执行 `goodskill-web/src/main/sql` 下的 `seckill.sql`、`nacos_config.sql`。
3. 按需把 `nacos`、`mysql`、`redis`、`zookeeper`、`rabbitmq`、`mongo` 加入本机 hosts，指向对应中间件 IP。
4. main 方法依次运行 `OrderApplication`、`SeckillApplication`、`SampleWebApplication`；需要网关和管理端 UI 时再运行 `GatewayApplication`、`AuthServiceApplication`。

## 🤖️ 使用AI机器人聊天服务

基于 Spring AI Alibaba 构建的简易秒杀机器人服务，可以通过机器人服务完成服务调用，目前支持开启秒杀活动、输出活动耗时情况，以及知识库问答功能。

详细的环境配置和 API 介绍请参考 [goodskill-ai/README.md](goodskill-ai/README.md)。

## 🕹️️ 启动其他可选项目步骤

在快速开始部分基础上增加以下步骤即可启动一个完整项目

* 进入`goodskill-gateway`模块，通过`GatewayBootApplication`类main方法启动服务网关，统一通过网关访问各个服务。网关路由统一在 [application.yml](goodskill-gateway/src/main/resources/application.yml) 中维护，Nacos 动态路由默认关闭，避免两处路由来源。

| 访问路径 | 对应服务 |
|---|---|
| `http://localhost/api/order/**` | `goodskill-order` 服务 |
| `http://localhost/api/seata/**` | `goodskill-seata` 服务 |
| `http://localhost/api/seckill/**` | `goodskill-seckill` 服务 |
| `http://localhost/api/auth/**` | `goodskill-auth` 服务 |
| `http://localhost/api/web/**` | `goodskill-web` 服务 |
| `http://localhost/api/common/**` | `goodskill-common` 服务 |
| `http://localhost/api/ai/**` | `goodskill-ai` 服务 |

* 已集成`Sentinel`限流组件，支持`nacos`配置中心方式推送限流规则；未配置资源`limit`的规则时会启用本地默认 QPS=100，避免场景十退化成场景五。需要可视化配置时可启动 Sentinel 控制台（`18088` 端口）。

* Seata分布式事务测试方法见 [Seata分布式事务测试示例运行说明](https://github.com/techa03/goodsKill/tree/main/goodskill-seata/README.md)

* main方法运行`GoodskillAdminApplication`类(微服务健康状态指标监控)

## 🎨 前端项目启动说明

### 管理端前端 (goodskill-ui)

#### 项目位置

管理端前端项目位于 `goodskill-ui` 目录下，基于Vue 3 + Vite构建。

#### 技术栈

* Vue 3 Composition API
* Vite 构建工具
* Axios 网络请求
* Chart.js 图表库
* Stomp.js WebSocket通信
* 响应式设计

#### 启动步骤

* **安装依赖**

```bash
cd goodskill-ui
npm install
```

* **启动开发服务器**

```bash
npm run dev
```

* **访问地址**

开发服务器启动后，可通过以下地址访问前端项目：`http://localhost:5173`

* **登录凭证**
  * 用户名：admin123
  * 密码：aa123456

#### 功能说明

管理端前端项目提供以下功能：

* 用户登录与身份认证
* 用户管理（列表、新增、编辑、删除、状态管理）
* 商品管理（列表、新增、编辑、删除、图片上传）
* 秒杀模拟（多种策略选择、实时日志、执行统计）

### C端用户前端 (goodskill-customer-ui)

#### 项目位置

C端用户前端项目位于 `goodskill-customer-ui` 目录下，是一个面向消费者的秒杀商城前端应用。

#### 技术栈

* Vue 3 Composition API
* Vite 构建工具
* Vue Router 路由管理
* Pinia 状态管理
* Tailwind CSS 样式框架
* Axios 网络请求

#### 启动步骤

* **安装依赖**

```bash
cd goodskill-customer-ui
npm install
```

* **启动开发服务器**

```bash
npm run dev
```

* **访问地址**

开发服务器启动后，可通过以下地址访问前端项目：`http://localhost:5174`

#### 功能说明

C端用户前端项目提供以下功能：

* **用户认证**：登录、注册、退出登录
* **首页展示**：商品分类、热门秒杀商品展示、搜索功能
* **商品详情**：商品信息展示、倒计时秒杀、立即抢购
* **订单管理**：订单列表、订单状态筛选、订单详情查看
* **主题切换**：支持亮色/暗色主题切换
* **响应式设计**：适配桌面端和移动端

## ❓已知问题
* goodskill-job无法正常启动，elasticjob目前不支持springboot4.x，待后续升级


## ❓常见问题

### Q: docker es镜像启动失败？

出现此问题一般为linux环境，运行以下命令即可 `sysctl -w vm.max_map_count=262144`，或者修改/etc/sysctl.conf文件，追加以下配置：

```text
grep vm.max_map_count /etc/sysctl.conf
vm.max_map_count=262144
```

### Q: 项目集成的各个框架之间目前的兼容性如何？

本项目目前依赖的各个主流框架的版本比较新，尚未经过完整测试[^3]。

[^3]: 附 [SpringCloudAlibaba](https://start.aliyun.com/bootstrap.html) 兼容版本说明

### Q: 服务启动控制台报ERROR日志 `no available service found in cluster 'default', please make sure registry config correct and keep your seata server running` 如何解决？

启动`seata-server`服务即可（docker-compose.yml文件中已提供），可参照Seata官网添加nacos相关配置。如未使用分布式事务，可忽略该错误，不影响服务正常运行

### Q: docker-compose无法拉取镜像？

hub.docker被墙，国内可使用阿里云镜像加速器，具体操作见 [阿里云镜像加速器](https://cr.console.aliyun.com/cn-hangzhou/instances/mirrors)

### Q: 使用JDK17以上启动项目失败？

启动时添加以下jvm参数，例如：

```text
--add-opens java.base/java.lang=ALL-UNNAMED
--add-opens java.base/java.util=ALL-UNNAMED
--add-opens java.base/java.util.concurrent=ALL-UNNAMED
--add-opens java.base/java.math=ALL-UNNAMED
--add-opens java.base/sun.reflect.generics.reflectiveObjects=ALL-UNNAMED
```

## 🖲️ 状态机说明

目前秒杀活动状态的控制基于Spring Statemachine状态机实现，使用状态机的优点：

* 统一控制活动状态，便于状态的集中维护；
* 防止业务状态被随意更改，保证状态的可控更新。

> ⚠️ 当前状态机持久化使用进程内内存实现，**仅适用于单机演示，应用重启后状态会丢失，多实例之间也不共享**。`ACTIVITY_RESET` 已支持从 `IN_PROGRESS`、`CALCULATING` 等状态重置，便于演示重复执行。

### 状态机流程图

![image](docs/shortcut/状态机.png)

## 📚分库分表情况说明

| 表 | 数据库 | 是否分库 | 分库字段 | 是否分表 | 分表字段 |
|---|---|---|---|---|---|
| success_killed | MySQL | 是（同一服务器中，分为seckill和seckill_01两个库） | seckill_id | 是（分为success_killed_0,success_kill_1两张表） | user_phone |

> 📢 其他表均未分库分表，默认使用seckill作为主库

### API接口说明

![image](docs/shortcut/%E5%BE%AE%E4%BF%A1%E6%88%AA%E5%9B%BE_20180819224521.png)

## 💻相关页面展示

### 管理端页面

| 登录页面 | 工作台首页 |
|:---:|:---:|
| <img src="docs/shortcut/image-2026-01-29-18-00-41-208.png" width="400"> | <img src="docs/shortcut/image-2026-01-30-00-17-27-581.png" width="400"> |

| 用户管理 | 商品管理 | 秒杀模拟 |
|:---:|:---:|:---:|
| <img src="docs/shortcut/image-2026-01-29-18-01-31-190.png" width="260"> | <img src="docs/shortcut/image-2026-01-29-18-01-52-357.png" width="260"> | <img src="docs/shortcut/image-2026-01-29-18-02-22-212.png" width="260"> |

### C端用户前端页面

| 商城首页 | 商品详情页 | 订单详情页 |
|:---:|:---:|:---:|
| <img src="docs/shortcut/img_3.png" width="260"> | <img src="docs/shortcut/img_4.png" width="260"> | <img src="docs/shortcut/img_5.png" width="260"> |

## 📑数据库表结构

![image](docs/shortcut/model_table.png)

## 📖参考文档

* SpringBoot接入OpenTelemetry：`https://spring.io/blog/2025/11/18/opentelemetry-with-spring-boot`
