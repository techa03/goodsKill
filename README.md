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

目前实现了几种秒杀方案，通过`SeckillMockController`提供测试接口

聚合网关Openapi文档地址: `http://localhost/doc.html#/home`（需要开启网关服务）

Spring Boot Admin应用监控地址: `http://www.goodskill.com:19031`, 登录用户名密码：user/123456

* 场景一：Sychronized同步锁实现
* 场景二：Redisson分布式锁实现
* 场景三：ActiveMQ实现(已废弃)
* 场景四：Kafka消息队列实现
* 场景五：数据库原子性更新
* 场景六：实时等待秒杀处理结果(已废弃)
* 场景七：ZooKeeper分布式锁
* 场景八：使用Redis进行秒杀商品减库存操作，秒杀结束后异步发送MQ，使用MongoDB完成数据落地
* 场景九：Spring Cloud Stream实现
* 场景十：Sentinel限流+数据库原子性更新（需搭配sentinel控制台配置资源名`limit`的流控规则）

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
| Nacos | 3.2.1 | 18080（控制台）/ 8848（服务端） | nacos:nacos（控制台，默认关闭鉴权） |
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
| MinIO | latest | 19000（API，容器 9000）/ 19001（控制台） | root:password |
| Seata | 2.0.0 | 7091 8091  | seata:seata（控制台） |
| Grafana OTel LGTM | latest | 3000 (Grafana UI) / 4317 (OTLP gRPC) / 4318 (OTLP HTTP) | admin:admin（Grafana 控制台） |

## 🎯 快速开始

* 项目根目录`goodsKill`中执行

```
  mvn clean install
  或
  #跳过单元测试
  mvn clean install -DskipTests
```

* 启动中间件：推荐直接使用 docker-compose[^2] 启动全部依赖：

```bash
  docker-compose up -d
```

  手动启动时，快速开始最少需要启动 `nacos`、`mysql`、`redis`、`rabbitmq`、`kafka`、`zookeeper`、`mongo`（订单服务 `OrderApplication` 依赖 MongoDB）；`elasticsearch`、`seata-server`、`minio`、`postgres-ai`、`grafana-lgtm` 按需启动。

[^2]: 需要安装docker-desktop https://www.docker.com/products/docker-desktop/

* 初始化数据库：脚本位于 `goodskill-web/src/main/sql`，请按以下顺序执行：

  1. `nacos_config.sql`：创建 Nacos 库 `gs_config`（Nacos 3.x 表结构），并预置公共配置 `goodskill-common-connection.yml`、`goodskill-common.yml`、网关动态路由 `goodskill-gateway-routes`，以及 Seata 命名空间 `bca6fe13-8ddd-4721-b753-022fe3beabd8` 下的 `seataServer.properties`、`service.vgroupMapping.my_test_tx_group`。
  2. `seata_server.sql`：创建 Seata Server 使用的 `seata_server` 库及表（脚本可重复执行）。
  3. `seckill.sql`：创建业务主库 `seckill` 与分库 `seckill_01`，初始化全部业务表及演示数据（脚本内已包含建库与 `USE seckill`）。
  4. `procedure.sql`：在 `seckill` 库创建秒杀存储过程 `execute_seckill`（可选）。

  手工执行示例：

  ```bash
  mysql -h127.0.0.1 -uroot -pPassword123 < goodskill-web/src/main/sql/nacos_config.sql
  mysql -h127.0.0.1 -uroot -pPassword123 < goodskill-web/src/main/sql/seata_server.sql
  mysql -h127.0.0.1 -uroot -pPassword123 < goodskill-web/src/main/sql/seckill.sql
  mysql -h127.0.0.1 -uroot -pPassword123 < goodskill-web/src/main/sql/procedure.sql
  ```

> ⚠️ 使用 docker-compose 启动 MySQL 时会按 `01-nacos_config.sql` → `02-seata_server.sql` → `03-seckill.sql` → `04-procedure.sql` 的顺序自动执行上述脚本，无需再手工执行；如之前启动过旧版本 MySQL 容器，请先执行 `docker-compose down -v` 清理旧数据卷后重新启动，避免旧数据目录导致初始化脚本跳过。

* 配置host

```text
 127.0.0.1       kafka
 127.0.0.1       nacos
 127.0.0.1       redis
 127.0.0.1       mysql
 127.0.0.1       zookeeper
 127.0.0.1       mongo
 127.0.0.1       elasticsearch
 127.0.0.1       rabbitmq
 127.0.0.1       logstash
 127.0.0.1       postgres
 127.0.0.1       minio
 ##如果网关服务部署在远程机器，此处改为相应的远程机器ip
 127.0.0.1       www.goodskill.com
```

* Nacos 配置检查：使用 docker-compose 启动时，`nacos_config.sql` 已把以下配置写入 `gs_config` 库，无需手工创建；如使用已有 Nacos 实例，请确认 `DEFAULT_GROUP` 下存在 `goodskill-common-connection.yml`（中间件公共配置，参考根目录同名文件）、`goodskill-common.yml`（服务公共配置，参考根目录同名文件）、`goodskill-gateway-routes`（网关动态路由 JSON），以及命名空间 `bca6fe13-8ddd-4721-b753-022fe3beabd8`、`SEATA_GROUP` 下的 `seataServer.properties` 和 `service.vgroupMapping.my_test_tx_group`。Nacos 控制台地址为 `http://localhost:18080`，服务端地址为 `nacos:8848`（需按上文配置 host）。

* main方法运行`OrderApplication`类(订单服务)

* main方法运行`SeckillApplication`类(秒杀管理服务提供者)

* main方法运行`SampleWebApplication`类(模拟秒杀web服务)

* 发送一个秒杀模拟请求：
秒杀活动id 1000，商品数量10，执行20次购买操作，使用sychronized同步锁执行，例如：

可直接使用以下命令发送模拟秒杀请求，每个秒杀活动seckillId对应唯一的一个商品id，每次执行接口时会有一个库存初始化动作，接口执行完成后可重复调用

**使用sychronized同步锁执行**

```bash
curl -X POST "http://www.goodskill.com:8080/sychronized" \
-H "accept: */*" -H "Content-Type: application/json" -d \
"{ \"requestCount\": 20, \"seckillCount\": 10, \"seckillId\": 1000}"
```

**使用Redisson分布式锁执行**

```bash
curl -X POST "http://www.goodskill.com:8080/redisson" \
-H "accept: */*" -H "Content-Type: application/json" -d \
"{ \"requestCount\": 20, \"seckillCount\": 10, \"seckillId\": 1000}"
```

**使用Redisson分布式锁执行，支持动态配置后台线程池核心线程数以及最大线程数**

```bash
curl --location --request POST 'http://www.goodskill.com:8080/limit' \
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

请求默认异步执行，可在控制台查看执行日志，如果最终成功交易笔数等于商品数量10则表示没有出现超卖或者少卖问题

## 🤖️ 使用AI机器人聊天服务

基于 Spring AI Alibaba 构建的简易秒杀机器人服务，可以通过机器人服务完成服务调用，目前支持开启秒杀活动、输出活动耗时情况，以及知识库问答功能。

详细的环境配置和 API 介绍请参考 [goodskill-ai/README.md](goodskill-ai/README.md)。

## 🕹️️ 启动其他可选项目步骤

在快速开始部分基础上增加以下步骤即可启动一个完整项目

* 进入`goodskill-gateway`模块，通过`GatewayBootApplication`类main方法启动服务网关，统一通过网关访问各个服务。其中 `goodskill-admin`、`goodskill-common`、`goodskill-ai` 路由在网关 `application.yml` 中静态配置，其余路由由 `nacos_config.sql` 预置的 `goodskill-gateway-routes` 动态下发：

| 访问路径 | 对应服务 |
|---|---|
| `http://www.goodskill.com/api/order/**` | `goodskill-order` 服务 |
| `http://www.goodskill.com/api/seata/**` | `goodskill-seata` 服务 |
| `http://www.goodskill.com/api/seckill/**` | `goodskill-seckill` 服务 |
| `http://www.goodskill.com/api/auth/**` | `goodskill-auth` 服务 |
| `http://www.goodskill.com/api/web/**` | `goodskill-web` 服务 |
| `http://www.goodskill.com/api/common/**` | `goodskill-common` 服务 |
| `http://www.goodskill.com/api/ai/**` | `goodskill-ai` 服务 |

* 已集成`Sentinel`限流组件，支持`nacos`配置中心方式推送限流规则，使用时需启动`Sentinel`控制台，并以`18088`端口启动，docker环境暂不支持。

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
* 防止业务状态被随意更改，保证状态的可控更新；

### 状态机流程图

![image](docs/shortcut/状态机.png)

## 📚分库分表情况说明

| 表 | 数据库 | 是否分库 | 分库字段 | 是否分表 | 分表字段 |
|---|---|---|---|---|---|
| success_killed | MySQL | 是（同一服务器中，分为seckill和seckill_01两个库） | seckill_id | 是（分为success_killed_0、success_killed_1两张表） | user_phone |

> 📢 其他表均未分库分表，默认使用seckill作为主库
>
> 说明：`seckill.sql` 会同时初始化 `seckill.success_killed_0/1` 与 `seckill_01.success_killed_0/1` 四张分表。当前 `goodskill-seckill-provider/goodskill-service` 默认注释了 ShardingSphere 数据源配置、直接连接 `seckill` 库；如需启用分库分表，放开 `application.yml` 中的 ShardingSphere 配置并启用 `sharding-sphere.yml` 即可。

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
