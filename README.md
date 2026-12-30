# purchase-system 采购申请管理系统

> 个人 Java / Spring Boot 练手与回顾项目，持续更新中。
> 每次提交都会在本文件底部的 [更新记录](#更新记录) 中追加一条，方便回顾学习轨迹。

## 项目简介

一个基于 Spring Boot + MyBatis + MySQL 的采购申请管理后端，覆盖了从「写接口」到「分层架构、统一响应、全局异常、参数校验、动态 SQL 分页、事务控制」的常见后端开发要点。不做前端页面，接口通过 Postman / curl 测试。

## 技术栈

| 技术 | 版本 | 说明 |
|---|---|---|
| JDK | 21 | 语言版本（pom 中 `java.version=21`） |
| Spring Boot | 4.2.1 | Web 框架、自动配置 |
| MyBatis Spring Boot Starter | 4.1.0 | 持久层（注意与 Spring Boot 4 对应，3.x 是给 Boot 3 的） |
| MySQL | 8.x | 数据库，驱动 `mysql-connector-j` |
| Lombok | 由 Boot 管理 | `@Data/@Getter/@Setter`，已在 `maven-compiler-plugin` 配置注解处理器 |
| Bean Validation | `spring-boot-starter-validation` | `@Valid`、`@NotBlank`、`@Min` 等参数校验 |
| Spring Boot DevTools | 由 Boot 管理 | 开发期热更新（改代码保存后自动重启） |
| Maven Wrapper | `mvnw` / `mvnw.cmd` | 无需本机安装 Maven |

## 已实现功能

- 采购申请的增、删、改、查（单条、全量列表）
- 条件分页查询（商品名模糊、申请人模糊、状态精确，动态 SQL + 分页）
- 统一响应结构 `Result<T>` 与分页结构 `PageResult<T>`
- 全局异常处理：参数校验异常、业务异常、兜底异常分开处理
- 事务控制示例：创建采购申请 + 扣减库存，异常时整体回滚（`@Transactional`）
- 开发期热更新：基于 `spring-boot-devtools`，修改代码保存后自动重启应用

## 项目结构

```
src/main/java/com/example/purchasesystem
├── PurchaseSystemApplication.java      # 启动类（放在最外层包，保证组件扫描范围）
├── common
│   ├── Result.java                     # 统一响应 { code, message, data }
│   └── PageResult.java                 # 分页响应 { total, pageNum, pageSize, records }
├── controller
│   ├── HelloController.java            # 入门测试接口
│   └── PurchaseController.java         # 采购申请接口
├── dto
│   ├── PurchaseCreateDTO.java          # 新增请求体（带校验注解）
│   ├── PurchaseUpdateDTO.java          # 修改请求体（id 必填，status 可选）
│   └── PurchasePageDTO.java            # 分页查询条件（pageNum/pageSize 有默认值）
├── entity
│   └── PurchaseApply.java              # 采购申请实体
├── exception
│   ├── BusinessException.java          # 业务异常（可预期错误，message 返回给前端）
│   └── GlobalExceptionHandler.java     # @RestControllerAdvice 全局异常处理
├── mapper
│   ├── PurchaseMapper.java             # 采购申请 Mapper（注解式 SQL + XML 动态 SQL）
│   └── ProductStockMapper.java         # 库存 Mapper（扣减库存）
└── service
    └── PurchaseService.java            # 业务逻辑

src/main/resources
├── application.yml                     # 端口、数据源、MyBatis 配置
└── mapper/PurchaseMapper.xml           # 动态 SQL：countByCondition / selectPage
```

## 快速开始

### 1. 环境要求

- JDK 21 及以上（本机开发使用 JDK 25 也可运行）
- MySQL 8.x，已启动并监听 `localhost:3306`
- 无需安装 Maven，直接使用项目自带 `mvnw`

### 2. 初始化数据库

```sql
CREATE DATABASE IF NOT EXISTS purchase_system
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE purchase_system;

-- 采购申请表
CREATE TABLE IF NOT EXISTS purchase_apply (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  product_name  VARCHAR(100) NOT NULL,
  quantity      INT          NOT NULL,
  specification VARCHAR(255)     NULL,
  applicant     VARCHAR(50)      NULL,
  status        VARCHAR(20)      NULL DEFAULT 'PENDING',
  created_at    DATETIME         NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
);

-- 库存表
CREATE TABLE IF NOT EXISTS product_stock (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  product_name VARCHAR(100) NOT NULL,
  stock        INT          NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);

-- 示例数据（事务测试接口用到的商品）
INSERT INTO product_stock (product_name, stock) VALUES ('笔记本电脑', 100), ('显示器', 300);
```

### 3. 修改数据库连接

编辑 `src/main/resources/application.yml`，把用户名密码改成自己本机的：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/purchase_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: "123456"
```

### 4. 启动

IDEA 中直接运行 `PurchaseSystemApplication`，或命令行：

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux / Git Bash
./mvnw spring-boot:run
```

启动成功后服务地址：`http://localhost:8080`

### 5. 开发期热更新（可选，推荐）

项目已引入 `spring-boot-devtools`，配合 IDEA 两个设置即可改完代码保存后自动重启：

1. **设置 → 构建、执行、部署 → 编译器**：勾选「自动构建项目」（*Build project automatically*）
2. **设置 → 高级设置**：勾选「即使开发的应用程序当前正在运行，也允许自动启动 make」（*Allow auto-make to start even if developed application is currently running*）
3. 重新运行一次 `PurchaseSystemApplication`

之后修改 Controller / Service / Mapper / `application.yml` 等，按 `Ctrl + S` 保存（或 `Ctrl + F9` 编译），控制台出现 `Restarting due to ... class path change`，1～2 秒后新代码即可生效。注意：需通过 IDEA 的 Run/Debug 启动才生效；新增 Maven 依赖或改数据库表结构仍需手动处理；devtools 为 `optional`，打包运行时会自动排除，不会带到生产环境。

## 接口一览

统一前缀：`/api/purchase`，返回结构见下方「响应格式」。

| 方法 | 路径 | 说明 | 请求参数 / 请求体 |
|---|---|---|---|
| GET | `/api/purchase/count` | 采购申请总数 | 无 |
| GET | `/api/purchase/list` | 全部采购申请（按 id 倒序） | 无 |
| GET | `/api/purchase/listPage` | 条件分页查询 | Query：`pageNum`（默认 1）、`pageSize`（默认 10，最大 100）、`productName`、`applicant`、`status` |
| GET | `/api/purchase/{id}` | 按 id 查询单条 | 路径参数 id |
| POST | `/api/purchase/create` | 新增采购申请（初始状态 PENDING） | JSON，见下方示例 |
| POST | `/api/purchase/update` | 修改采购申请 | JSON，`id` 必填，`status` 可不传（不传保持原状态） |
| DELETE | `/api/purchase/{id}` | 删除采购申请 | 路径参数 id |
| POST | `/api/purchase/transaction-test` | 事务回滚演练（创建申请 + 扣库存后模拟异常） | JSON，同新增 |

另有入门测试接口：`GET /api/hello`。

### 请求体示例

新增 / 事务测试：

```json
{
  "productName": "笔记本电脑",
  "quantity": 10,
  "specification": "i7/16G/512G",
  "applicant": "张三"
}
```

修改：

```json
{
  "id": 1,
  "productName": "打印机",
  "quantity": 10,
  "specification": "激光黑白打印机",
  "applicant": "张三",
  "status": "PENDING"
}
```

### 响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

分页接口的 `data`：

```json
{
  "total": 11,
  "pageNum": 1,
  "pageSize": 10,
  "records": []
}
```

### 业务码约定

> HTTP 状态码统一为 200，业务结果看响应体里的 `code`。

| code | 含义 | 示例 message |
|---|---|---|
| 200 | 成功 | `操作成功` / `查询成功` |
| 400 | 参数校验失败或业务规则不满足 | `商品名称不能为空`、`每页数量必须在1到100之间` |
| 404 | 数据不存在 | `采购申请不存在，id=99999` |
| 500 | 未预期的系统异常 / 模拟失败 | `服务器内部错误` |

## 事务测试说明

`POST /api/purchase/transaction-test` 用于验证 `@Transactional` 回滚：

1. 插入一条采购申请
2. 按申请的商品和数量扣减 `product_stock.stock`
3. 主动抛出 `BusinessException(500, "模拟保存操作日志失败")`

正常情况下接口返回 `{"code":500,"message":"模拟保存操作日志失败"}`，此时查库会发现 `purchase_apply` 没有新增记录、`product_stock` 库存没有减少，说明前两步被一起回滚。把 `quantity` 改成大于库存的数，会走到「库存不足，无法创建采购申请」（code 400），同样整体回滚。

## 学习要点速查

- **分层**：Controller 接请求 → Service 写业务/事务 → Mapper 只碰数据库，Controller 不直接调 Mapper
- **依赖注入**：构造器注入 + `final` 字段；`@Resource` / `@Autowired` 的区别
- **注解区分**：`@RestController` 写接口、`@Service` 业务层；`@GetMapping` / `@PostMapping` / `@DeleteMapping` 语义
- **DTO 与实体分离**：DTO 不继承实体，避免字段遮蔽导致校验/映射异常
- **统一响应与异常**：`Result<T>` + `GlobalExceptionHandler`，业务错误抛 `BusinessException`，意外错误兜底为「服务器内部错误」
- **MyBatis 动态 SQL**：XML `<where>` + `<if>`，注意 `namespace` / `resultType` 写全限定名，XML 放在 `resources/mapper` 下
- **事务**：`@Transactional(rollbackFor = Exception.class)` 标在 Service 公有方法上；同类自调用不经过代理；扣库存用带条件的 `UPDATE ... WHERE stock >= #{quantity}` 防止超卖
- **环境坑**：Spring Boot 4 需搭配 `mybatis-spring-boot-starter` 4.x；JDK 23+ 默认不跑类路径上的注解处理器，Lombok 要在 `maven-compiler-plugin` 配 `annotationProcessorPaths`
- **重复代码处理**：DTO → 实体映射抽成私有方法 `toEntity`，`createPurchaseWithStock` 直接复用 `create(dto)`；同类自调用不经过代理，但外层已在事务中，事务仍生效
- **热更新**：`spring-boot-devtools` + IDEA 自动编译，本质是监听 classpath 变化后自动重启上下文

## 更新记录

> 约定：每次提交后在此处追加一条，格式为 `- 日期 类型: 说明（commit 短哈希）`，类型可用 `feat` / `fix` / `refactor` / `docs` / `chore`。

- 2026-12-30 feat: 引入 `spring-boot-devtools` 支持开发期热更新（fc4cdcb）
- 2026-12-30 docs: 编写 README，梳理项目结构、接口、启动方式与学习记录（116fd27）
- 2026-12-30 feat: Spring 事务管理 `@Transactional` 演练示例；同时提取 `toEntity` 复用 DTO→实体映射、`createPurchaseWithStock` 复用 `create` 逻辑（6e00368）
- 2026-12-30 chore: 初始化采购管理系统（Spring Boot + MyBatis），内含采购申请 CRUD、条件分页、统一响应、全局异常处理（bd4a957）

<!--
新增提交模板：

- YYYY-MM-DD feat: 一句话说明改了什么（commit 短哈希）
-->
