# 学生选课管理（Spring Boot + MyBatis）

一个基于 Spring Boot + MyBatis + MySQL 的学生 / 课程管理示例，覆盖分层开发、DTO/VO 解耦、自定义校验注解、统一响应、全局异常、CORS、resultMap 多表映射、分页查询，基于 JWT + BCrypt 的登录鉴权，以及 RabbitMQ 异步同步 Elasticsearch。

## 技术栈

| 组件 | 版本 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 3.5.16 |
| MyBatis Starter | 3.0.5 |
| MySQL | 5.7 |
| JWT | java-jwt 4.6.2 |
| 密码加密 | hutool BCrypt 5.8.48 |
| 缓存 | Spring Cache + Redis（Lettuce 连接池） |
| 消息队列 | RabbitMQ（spring-boot-starter-amqp） |
| 搜索 | Spring Data Elasticsearch 5.5 |
| 分词插件 | analysis-ik（外部插件，版本需与 ES 一致） |
| 连接池 | HikariCP（数据源）、commons-pool2（Redis） |
| 代码简化 | Lombok |
| API 文档 | springdoc-openapi 2.8.17 |
| 构建 | Maven |

依赖：`spring-boot-starter-web`、`mybatis-spring-boot-starter`、`mysql-connector-j`、`spring-boot-starter-validation`、`spring-boot-starter-cache`、`spring-boot-starter-data-redis`、`commons-pool2`、`spring-boot-starter-amqp`、`spring-boot-starter-data-elasticsearch`、`springdoc-openapi-starter-webmvc-ui`、`knife4j-openapi3-jakarta-spring-boot-starter`、`java-jwt`、`hutool-all`、`lombok`、`spring-boot-starter-test`。

> 项目已从 Spring Boot 4 降到 3.5；接口文档使用 springdoc-openapi 2.8.17（访问 `/swagger-ui/index.html`），同时引入了 Knife4j 5.0.0 的 starter。

## 目录结构

```
src/main/java/com/example/demo/
├── DemoApplication.java          启动类（@MapperScan）
├── annotation/
│   ├── Phone.java                手机号校验注解（FIELD + PARAMETER）
│   ├── validation/PhoneValidator.java  手机号校验器：11 位数字，13/14/15/17/18/19 开头
│   ├── validation/RoleChecker.java     角色判断：方法上的 @Role 优先，其次类上的
│   └── Role.java                 角色注解，拦截器据此做鉴权
├── common/
│   ├── Code.java                 响应码常量（200 / 400 / 401 / 403 / 404 / 500）
│   ├── Result.java               统一响应体 {code, msg, data}
│   ├── PageResult.java           分页结构 {total, page, size, totalPages, list}
│   ├── ResultControllerAdvice.java  全局异常处理（异常 → HTTP 状态码 + 统一响应）
│   ├── interceptors/JwtInterceptor.java  登录拦截器：校验 token 与角色
│   └── utils/JwtUtils.java       生成 / 校验 JWT 双令牌
├── config/
│   ├── CacheConfig.java          Redis 缓存：TTL 抖动、JSON 序列化、异常降级
│   ├── RabbitMqConfig.java       RabbitMQ 队列声明 + JSON 消息转换器
│   ├── SwaggerConfig.java        OpenAPI 文档信息 + Bearer 认证
│   └── WebConfig.java            拦截器、全局 CORS、/uploads/** 静态映射、/api/v1 前缀
├── controller/                   6 个，按资源划分
│   ├── StudentController.java    学生 CRUD、分页、详情（DTO 入参、VO 出参）
│   ├── CourseController.java     课程 CRUD
│   ├── UserController.java       登录、注册、刷新令牌、验证码
│   ├── MeController.java         学生个人中心：我的课程、选课、退课
│   ├── StudentSearchController.java  基于 ES 的搜索与索引重建
│   └── UploadPhotoController.java   图片上传（返回可访问 URL）
├── entity/                       Student / Course / User
├── es/                           Elasticsearch 旁路，MySQL 仍是主库
│   ├── StudentDoc.java           索引文档：姓名/专业 ik_max_word，学号 keyword
│   ├── StudentSearchRepository.java
│   ├── StudentSearchService.java / StudentSearchServiceImpl.java  NativeQuery + 高亮 + 重建索引
│   ├── StudentSavedEvent.java / StudentDeletedEvent.java  领域事件
│   └── StudentSearchSyncListener.java  事务提交后发送 RabbitMQ 同步消息
├── exception/                    BusinessException / SystemException
├── mapper/                       Student / Course / User / Enrollment（接口）
├── mq/                           RabbitMQ 同步消息与消费者
│   ├── StudentSyncMessage.java   学生同步消息（SAVE / DELETE）
│   └── StudentSyncConsumer.java  @RabbitListener 消费消息写 / 删 ES
├── object/
│   ├── dto/                      course、login、student 三组入参（Save/Update/Query）
│   ├── vo/                       StudentVO、StudentCourseVO、StudentDetailVO、CourseVO 等 6 个
│   └── converter/                StudentandCourseConverter
└── service/                      5 组接口 + impl（Student / Course / User / Enrollment / UploadPhoto）

src/main/resources/
├── application.yml               数据源 + Redis + RabbitMQ + ES + MyBatis + 上传目录
├── logback.xml                   日志配置
├── mapper/                       4 个 MyBatis XML：Student / Course / User / Enrollment
├── sql/                          建表与初始化脚本：course / student / user / student_course，reset.sql 用于清空四张表
└── static/cors-test.html         跨域 + JWT 验证页
```

## 数据库

库名 `demo_db`，四张表：

| 表 | 说明 |
| --- | --- |
| `student` | 学生数据（`student_id` 主键，`uk_sno` 学号唯一，`uk_phone` 手机号唯一，不存密码） |
| `user` | 登录账号（`id` 主键，`uk_username` 登录名唯一，`uk_student` 关联学生，`password` 存 BCrypt 哈希） |
| `course` | 课程（`course_id` 主键） |
| `student_course` | 学生选课中间表（`uk_sc(student_id, course_id)` 联合唯一，两个外键） |

索引策略：

- `student.uk_sno`：学号唯一，防止重复录入；
- `student_course.uk_sc`：同一学生同一门课只能选一次，同时可加速按 `student_id` 的查询；
- 两个外键 `student_course_ibfk_1/2`：InnoDB 自动创建，分别支撑按学生、按课程的关联查询。

初始化顺序（`student_course` 有外键指向另外两张表，必须先拆再建）：

```sql
-- 1. 先删中间表，避免外键阻塞后续 drop
drop table if exists student_course;

-- 2. 依次执行
source src/main/resources/sql/course.sql;
source src/main/resources/sql/student.sql;
source src/main/resources/sql/user.sql;
source src/main/resources/sql/student_course.sql;
```

> 也可以在 IDEA 的数据库控制台里按同样顺序执行这四个文件。

`user.sql` 里的初始密码是 BCrypt 哈希，明文统一为 **`123456`**，导入后即可用学号 `2024001 / 123456` 登录；管理员账号是 `admin / 123456`。

## 配置

`application.yml` 关键项：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/demo_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 1234
  servlet:
    multipart:            # 文件上传大小限制，超限由全局异常处理器转成 400
      max-file-size: 5MB
      max-request-size: 10MB
  rabbitmq:
    host: 127.0.0.1
    port: 5672
    username: admin
    password: 123456
    virtual-host: /

mybatis:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.example.demo.entity
  configuration:
    map-underscore-to-camel-case: true

file:
  upload-dir: ./uploads   # 相对项目根目录，启动时自动创建；换机器只改这一行
```

- `serverTimezone=Asia/Shanghai` 解决时区问题
- `type-aliases-package` 让 XML 里可以写 `Student`、`Course` 这种短别名
- `map-underscore-to-camel-case` 负责 `create_time → createTime` 这类自动映射
- `StudentCourseVO`、`CourseVO` 不在 `entity` 包下，XML 里使用全限定名
- `file.upload-dir` 用相对路径，`uploads/` 已在 `.gitignore` 里；要放别处就写绝对路径，例如 `D:/uploads/demo`
- RabbitMQ 管理页：`http://localhost:15672`，本地演示账号 `admin / 123456`

## 运行

```bash
# 方式一
mvn spring-boot:run

# 方式二：打包后运行
mvn -DskipTests package
java -jar target/*.jar
```

启动后监听 `http://localhost:8080`。

## API 文档

启动后访问：

- Swagger UI：`http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`

接口通过 `@Tag`、`@Operation`、`@Schema` 注解生成文档，可在线调试。文档路径已在拦截器中放行，无需 token 即可打开。

## 认证与鉴权（JWT 双令牌）

### 1. 登录拿 token

```http
POST /api/v1/users/login
Content-Type: application/json

{ "userName": "2024001", "password": "123456" }
```

```json
{
  "code": 200,
  "msg": "登录成功",
  "data": {
    "tokenType": "Bearer",
    "accessToken": "eyJhbGciOiJIUzI1NiJ9....",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9....",
    "expiresIn": 7200
  }
}
```

登录逻辑：按登录名查 `user` 表 → `BCrypt.checkpw` 校验密码 → 检查账号状态 → 签发两个 HS256 JWT（`type` 分别为 `access` / `refresh`）。

| 字段 | 说明 |
| --- | --- |
| accessToken | 调业务接口用，有效期 2 小时 |
| refreshToken | 只能用来换新 access，有效期 7 天 |
| tokenType | 固定 `Bearer`，前端拼 `Authorization: Bearer <accessToken>` |
| expiresIn | access 剩余有效期（秒），前端据此提前刷新 |

### 2. 携带 token 访问

标准写法：

```http
GET /api/v1/students
Authorization: Bearer <accessToken>
```

接口只接受以上标准写法，不支持 `token` 请求头或 `?token=` 查询参数。

### 3. 刷新 access token

access 过期时（401 `token 已过期`），用 refresh 换新的 access，不用重新登录：

```http
POST /api/v1/users/refresh
Content-Type: application/json

{ "refreshToken": "<登录返回的 refreshToken>" }
```

```json
{
  "code": 200,
  "msg": "刷新成功",
  "data": {
    "tokenType": "Bearer",
    "accessToken": "eyJhbGciOiJIUzI1NiJ9....",
    "expiresIn": 7200
  }
}
```

两种误用都会被拒绝：

| 错误用法 | 结果 |
| --- | --- |
| 用 access 调 `/api/v1/users/refresh` | 401（`type` 不是 refresh） |
| 用 refresh 调业务接口 | 401（`type` 不是 access） |

### 4. 拦截规则

`WebConfig` 中拦截 `/**`，放行以下路径：

| 放行路径 | 说明 |
| --- | --- |
| `/api/v1/users/login` | 登录 |
| `/api/v1/users/register` | 注册 |
| `/api/v1/users/refresh` | 刷新（靠 refresh 自身校验，不需要 access） |
| `/api/v1/users/code`、`/api/v1/users/login/code` | 发送登录验证码、验证码登录 |
| `/v3/api-docs/**`、`/swagger-ui/**`、`/swagger-ui.html`、`/doc.html`、`/swagger-resources/**`、`/webjars/**` | API 文档 |
| `/uploads/**` | 上传文件的静态访问（图片要能被 `<img>` 直接加载，故不拦） |
| `/cors-test.html`、`/favicon.ico` | 跨域验证页与站点图标 |
| `/error` | 错误转发 |

其余请求都会经过 `JwtInterceptor` 校验，token 缺失或无效时返回 **HTTP 401**：

```json
{ "code": 401, "msg": "token 无效", "data": null }
```

`OPTIONS` 预检请求直接放行，不会被拦截。

### 5. token 校验失败提示

| 情况 | msg |
| --- | --- |
| 未携带 token / 无法解析 / 签名错误 / 算法或类型不匹配 | token 无效 |
| 已过期 | token 已过期 |
| 其他未预期的校验异常（兜底） | 未登录或 token 无效 |

> 密钥当前写在 `JwtUtils.SECRET`，生产环境应改为配置项并定期更换。

### 6. 验证码登录（Redis）

需要本地 Redis（`application.yml` 里 `spring.data.redis` 已配置）。流程分两步：

**第一步：发送验证码**

```http
POST /api/v1/users/code?phone=13800000001
```

```json
{ "code": 200, "msg": "验证码已发送", "data": "857168" }
```

- 验证码 6 位数字，存 Redis，**5 分钟过期**
- 同一手机号 **60 秒内只能发一次**（`SET NX EX` 原子限流）
- 演示环境把验证码放在 `data` 里返回；生产环境应调用短信服务商，**不要返回 code**

**第二步：用验证码登录**

```http
POST /api/v1/users/login/code
Content-Type: application/json

{ "phone": "13800000001", "code": "857168" }
```

成功返回和密码登录一样的双 token。验证码校验通过后立即从 Redis 删除，**只能用一次**。

| 情况 | HTTP | msg |
| --- | --- | --- |
| 验证码不存在 / 已用掉 | 400 | 验证码已过期，请重新获取 |
| 验证码不对 | 400 | 验证码错误 |
| 手机号未注册 | 400 | 该手机号未注册 |
| 60 秒内重复发送 | 400 | 发送太频繁，请 1 分钟后再试 |

> 手机号到账号的映射靠 `student.student_telephone`（已加唯一索引 `uk_phone`）；初始数据为 `13800000001` ~ `13800000011`，对应学号 `2024001` ~ `2024011`。

## 缓存（Spring Cache + Redis）

课程数据读多写少，用 Spring Cache 注解 + Redis 做缓存，业务代码只加注解。

### 1. 配置

- `pom.xml` 引入 `spring-boot-starter-cache`
- `config/CacheConfig` 上 `@EnableCaching`，并定义 `RedisCacheManager`
- 值用 JSON 序列化（Spring Boot 3 用 Jackson 2，选 `GenericJackson2JsonRedisSerializer`）
- key 前缀 `demo:cache:`，列表 10 分钟、详情 30 分钟

### 2. 注解

| 方法 | 注解 | 效果 |
| --- | --- | --- |
| `listAll()` | `@Cacheable(cacheNames="course:list", key="'all'")` | 课程列表缓存 10 分钟 |
| `getById(id)` | `@Cacheable(cacheNames="course:item", key="#id")` | 单个课程缓存 30 分钟 |
| `save(course)` | `@CacheEvict(cacheNames="course:list", key="'all'")` | 新增后清空列表缓存 |
| `update(course)` | `@Caching(evict = {列表, 详情 #course.courseId})` | 更新后清列表 + 对应详情 |
| `delete(id)` | `@Caching(evict = {列表, 详情 #id})` | 删除后清列表 + 对应详情 |

Redis 里的 key：

```
demo:cache:course:list::all
demo:cache:course:item::1
```

### 3. 验证

```bash
# 第一次查列表：日志出现 SQL
curl -s http://127.0.0.1:8080/api/v1/courses -H "Authorization: Bearer <accessToken>"
# 第二次：没有 SQL，直接命中缓存
```

```bash
redis-cli -a Redis@2026
keys demo:cache:*
ttl demo:cache:course:list::all

# 调一次更新接口后，keys 应为空；下次查询重新查库并回填
```

实测结果：首次查询 1 条 SQL，第二次 0 条；更新后缓存被清空，下一次查询重新产生 SQL。

### 4. 注意

- **自调用不生效**：同类里 `this.getById()` 不经过代理，注解失效
- **序列化**：Spring Boot 3 用 Jackson 2，选 `GenericJackson2JsonRedisSerializer`；如果以后升到 Boot 4 则要换成 `GenericJacksonJsonRedisSerializer`
- **一致性**：先更新数据库，再删缓存；不要反过来
- **Redis 未启动时**：课程缓存读写会失败，但已由 `CacheErrorHandler` 降级为直接查库，接口仍可用；验证码登录强依赖 Redis，仍不可用
- 已实现 `CacheErrorHandler`（`CacheConfig#errorHandler`）：Redis 不可用时只记 WARN 日志并回落数据库，接口不会 500

## 搜索（Elasticsearch）

学生数据同步到 ES，支持按姓名、学号、专业关键字检索，姓名命中会返回高亮片段。

### 1. 配置

```yaml
spring:
  elasticsearch:
    uris: http://127.0.0.1:9200
```

### 2. 同步机制

学生数据的新增、修改、删除通过 RabbitMQ 异步同步到 ES：

```text
StudentServiceImpl 写 MySQL
  → 发布 StudentSavedEvent / StudentDeletedEvent
  → StudentSearchSyncListener（AFTER_COMMIT，事务提交后才执行）
  → RabbitTemplate → 默认交换机 "" → student.sync.queue
  → StudentSyncConsumer（@RabbitListener）
       ├─ SAVE   → repository.save(message.doc())
       └─ DELETE → repository.deleteById(message.studentId())
```

- 新增 / 修改学生：发布 `StudentSavedEvent`，消息带完整学生快照（`StudentDoc.from(student)`）
- 删除学生：发布 `StudentDeletedEvent`，消息只带 `studentId`
- 监听器使用 `@TransactionalEventListener(phase = AFTER_COMMIT)`：事务提交成功后才发消息，回滚不会发
- `RabbitMqConfig` 声明持久化队列 `student.sync.queue`，并注册 `Jackson2JsonMessageConverter`；消息体是 `StudentSyncMessage` 序列化后的 JSON，用 `action` 区分 `SAVE` / `DELETE`
- 发送消息失败只记 WARN 日志，不影响 MySQL 主流程（MySQL 是主库，ES 是旁路）
- 当前最简版只用默认交换机直发队列，未配置重试和死信队列；消费异常时消息按 RabbitMQ 默认行为重新入队

### 3. 接口

| 方法 | 路径 | 需登录 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/v1/search/students?keyword=张&pageNum=1&pageSize=10` | 是 | 关键字搜索，返回 total + 高亮列表 |
| POST | `/api/v1/search/rebuild` | 是 | 全量重建索引，返回同步条数 |

### 4. 注意

- ES 必须先启动，否则搜索接口报连接失败
- RabbitMQ 必须先启动，否则学生同步消息发不出去（会记 WARN 日志）
- 首次启动、或数据与索引不一致时，先调一次 `/api/v1/search/rebuild`
- 索引名与字段定义见 `StudentDoc`（`@Document`）

## 接口清单

除登录、注册、刷新、发送验证码和验证码登录接口外，其余接口都需要 `Authorization: Bearer <accessToken>`。

### 登录与注册

| 方法 | 路径 | 需登录 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/v1/users/login` | 否 | 登录，入参 `LoginDTO` |
| POST | `/api/v1/users/register` | 否 | 注册，入参 `RegisterDTO`，同时创建学生与账号 |
| POST | `/api/v1/users/refresh` | 否 | 用 refreshToken 换新 accessToken |
| POST | `/api/v1/users/code?phone=13800000001` | 否 | 发送验证码（Redis 存储，5 分钟有效） |
| POST | `/api/v1/users/login/code` | 否 | 验证码登录，入参 `CodeLoginDTO` |

`LoginDTO` 字段：

| 字段 | 类型 | 必填 | 校验 |
| --- | --- | --- | --- |
| userName | String | 是 | 非空 |
| password | String | 是 | 非空 |

### 学生

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/v1/students` | 新增学生（只写 `student` 表，不创建登录账号） |
| GET | `/api/v1/students` | 学生列表，返回 `StudentVO` 数组 |
| GET | `/api/v1/students/{id}` | 按 ID 查询，不存在返回「学生不存在」 |
| PUT | `/api/v1/students` | 修改，入参 `StudentUpdateDTO` |
| DELETE | `/api/v1/students/{id}` | 删除，不存在返回「要删除的学生不存在」 |
| GET | `/api/v1/students/page?pageNum=1&pageSize=10` | 分页查询，支持 `studentName`、`studentMajor`、`minAge`、`maxAge`，`pageSize` 上限 100 |
| GET | `/api/v1/students/{id}/courses` | 该学生的选课与成绩（三表联查） |
| GET | `/api/v1/students/{id}/detail` | 学生详情，含选课列表（`<collection>` 一对多嵌套映射） |
| GET | `/api/v1/students/check-phone?phone=13800138000` | 方法参数校验演示 |

`StudentSaveDTO` 字段（后台新增学生）：

| 字段 | 类型 | 必填 | 校验 |
| --- | --- | --- | --- |
| studentSno | String | 是 | 非空，≤20 字符 |
| studentName | String | 是 | 非空，≤50 字符 |
| studentAge | Integer | 是 | 1 ~ 150 |
| studentMajor | String | 否 | ≤50 字符 |
| studentEnrollDate | String | 否 | `yyyy-MM-dd` |
| studentTelephone | String | 否 | `@Phone`：11 位，13/14/15/17/18/19 开头 |

`StudentUpdateDTO` 在此基础上多一个必填的 `studentId`，不涉及密码。后台新增学生只写 `student` 表，不创建登录账号；需要账号时仍通过 `/api/v1/users/register` 注册。

### 课程

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/v1/courses` | 课程列表 |
| GET | `/api/v1/courses/{id}` | 按 ID 查询，不存在返回「课程不存在」 |
| POST | `/api/v1/courses` | 新增 |
| PUT | `/api/v1/courses` | 修改，不存在返回「要更新的课程不存在」 |
| DELETE | `/api/v1/courses/{id}` | 删除；有学生选修时被外键拦截，返回「该课程还有学生选修，不能删除」 |

### 文件上传

| 方法 | 路径 | 需登录 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/v1/uploadPhoto` | 是 | 表单上传图片，字段名必须为 `file`，返回完整访问 URL |
| GET | `/uploads/{fileName}` | 否 | 上传结果的静态访问入口（映射到 `file.upload-dir` 磁盘目录） |

## 统一响应

所有接口返回同一结构：

```json
{ "code": 200, "msg": "查询成功", "data": {} }
```

`code` 与 HTTP 状态码同义：200 成功，4xx / 5xx 失败，具体原因看 `msg`。

| code | HTTP | 场景 |
| --- | --- | --- |
| 200 | 200 | 成功（查询 / 新增 / 修改 / 删除 / 登录 / 上传） |
| 400 | 400 | 参数校验、业务规则不通过（学号重复、外键冲突、密码错误等） |
| 401 | 401 | 未登录、token 无效或已过期 |
| 403 | 403 | 角色不足，无权限访问 |
| 404 | 404 | 资源或接口不存在 |
| 500 | 500 | 系统 / 数据库异常，不暴露堆栈 |

失败示例：

```json
{ "code": 400, "msg": "手机号格式不正确", "data": null }
```

分页返回示例：

```json
{
  "code": 200,
  "msg": "查询成功",
  "data": {
    "total": 11,
    "page": 2,
    "size": 5,
    "totalPages": 3,
    "list": []
  }
}
```

## 参数校验

- `@Phone`：11 位数字，以 13/14/15/17/18/19 开头，默认提示「手机号格式不正确」
  - 用在 DTO 字段上：`@Valid @RequestBody StudentSaveDTO` 触发
  - 用在方法参数上：接口类加 `@Validated` 后由 `check-phone` 演示
- DTO 上的 `@NotBlank`、`@NotNull`、`@Min`、`@Max`、`@Size` 负责非空与范围校验
- 校验失败统一返回 HTTP 400 + 首个字段的错误提示

## 异常处理

`ResultControllerAdvice` 统一转换为 `{code, msg, data}`：

| 异常 | HTTP | 说明 |
| --- | --- | --- |
| `BusinessException` | 400 | 业务规则不通过，携带业务码 |
| `MethodArgumentNotValidException` | 400 | `@RequestBody` 校验失败 |
| `ConstraintViolationException` | 400 | 方法参数校验失败 |
| `HttpMessageNotReadableException` | 400 | 请求体不是合法 JSON |
| `MethodArgumentTypeMismatchException` | 400 | 路径 / 查询参数类型不对 |
| `MaxUploadSizeExceededException` | 400 | 文件超过 `multipart.max-file-size` |
| `MissingServletRequestPart` / `MissingServletRequestParameter` | 400 | 表单里没有 `file` 字段 |
| `JWTVerificationException` | 401 | token 验签失败或类型不匹配 |
| `NoResourceFoundException` | 404 | 接口 / 静态资源不存在 |
| `DataAccessException` | 500 | 数据库异常，日志记录详细堆栈 |
| `SystemException` | 500 | 返回具体的系统异常码和提示信息 |
| 其他 `Exception` | 500 | 兜底提示「系统繁忙，请稍后再试」 |

业务校验放在 Service 层：更新/删除影响 0 行、按 ID 查不到、学号或手机号重复（`DuplicateKeyException`）、分页条数超过 100 都会抛 `BusinessException`，由 `ResultControllerAdvice` 转成 400 + 统一响应。

## 跨域

`config/WebConfig.addCorsMappings` 全局配置：

```java
registry.addMapping("/**")
        .allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")
        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
        .allowedHeaders("Content-Type", "Authorization")
        .allowCredentials(true)
        .maxAge(3600);
```

- 允许来源：`http://localhost:*`、`http://127.0.0.1:*`（开发环境本机任意端口，包含前端 `http://127.0.0.1:5500`）
- 允许请求头：`Content-Type`、`Authorization`
- 允许携带 Cookie / 凭证（`allowCredentials(true)`）
- 预检结果缓存 1 小时
- `OPTIONS` 预检由拦截器直接放行，不会返回 401

### 验证页

`src/main/resources/static/cors-test.html` 是验证「跨域 + JWT」的静态页面，有两种打开方式：

| 方式 | 访问地址 | 验证内容 |
| --- | --- | --- |
| 应用自带 | `http://127.0.0.1:8080/cors-test.html` | 同源，验证登录 / token / 401 |
| 前端端口 | `http://127.0.0.1:5500/cors-test.html` | 跨域，验证 CORS 与 Cookie |

5500 方式：在 `src/main/resources/static` 目录执行 `python -m http.server 5500`，或用 VS Code 的 Live Server 打开该文件（`127.0.0.1` 和 `localhost` 都在白名单内，推荐使用 `127.0.0.1`）。

点「一键验证」，页面依次执行：登录拿 token → 带 token 请求 → 不带 token 请求（预期 401），日志里三步都显示 ✔ 即通过，控制台不应出现 CORS 报错。页面里每个请求都用 `credentials: 'include'` 发出，用来验证 `allowCredentials(true)` 是否生效。

## 文件上传

文件落在本地磁盘，对外通过静态资源映射提供访问地址流：

```
上传请求 → 校验（非空 / ≤5MB / 后缀白名单）→ UUID 重命名 → ${file.upload-dir}/xxx.png
                                                              ↓
                              GET http://localhost:8080/uploads/xxx.png ← /uploads/** 映射
```

- 目录由 `file.upload-dir` 指定，默认 `./uploads`（相对项目根目录），首次上传时自动创建；`uploads/` 已加入 `.gitignore`
- 代码里会把该路径转成**绝对路径**再落盘：Servlet 的 `transferTo` 会把相对路径解析到临时目录，不转会存错地方
- 文件名用 UUID 重命名，既避免覆盖旧文件，也不受原始文件名里的路径影响
- 后缀白名单：`jpg` / `jpeg` / `png` / `gif`；大小上限 5MB（`multipart.max-file-size` 与 Service 里各校验一次）
- 返回的 `data` 是完整 URL，可直接放进 `<img src>`（无需 token）

命令行验证：

```bash
# 1. 登录拿 token
curl -s -X POST http://localhost:8080/api/v1/users/login \
  -H "Content-Type: application/json" \
  -d '{"userName":"2024001","password":"123456"}'

# 2. 上传（-F 的字段名必须是 file）
curl -s -X POST http://localhost:8080/api/v1/uploadPhoto \
  -H "Authorization: Bearer <accessToken>" \
  -F "file=@D:/test.png"

# 3. 访问返回的 URL
curl -I http://localhost:8080/uploads/<返回的文件名>
```

成功响应：

```json
{ "code": 200, "msg": "上传成功", "data": "http://localhost:8080/uploads/9f3c....png" }
```

| 情况 | HTTP | msg |
| --- | --- | --- |
| 没有 `file` 字段 | 400 | 缺少文件参数 file |
| 空文件 | 400 | 文件不能为空 |
| 后缀不在白名单 | 400 | 只支持 jpg/jpeg/png/gif |
| 超过 5MB | 400 | 文件不能超过 5MB / 文件超过大小限制 |

## 测试

```bash
mvn test
```

当前自动化测试如下：

| 测试类 | 数量 | 内容 |
| --- | --- | --- |
| `DemoApplicationTests` | 1 | Spring 上下文加载 |
| `StudentServiceTest` | 7 | 列表、按 ID 查询、完整 CRUD、更新不存在、删除不存在、详情（一对多）、详情不存在 |
| `UserServiceTest` | 3 | 登录成功、密码错误抛异常、注册后登录 |
| `SpringJwtTest` | 2 | 生成 JWT、验签并断言 payload |
| `StudentApiTest` | 11 | 登录、密码错误、Bearer 鉴权、角色权限、注册校验、分页超限、refresh 换新 access |
| `StudentSearchApiTest` | 3 | ES 搜索与重建接口 |
| `UploadPhotoTest` | 6 | 上传成功 + 落盘、后缀白名单、空文件、缺 file 字段、未带 token 401、返回的 `/uploads/**` 能访问 |
| `CacheErrorHandlerTest` | 4 | 缓存读写异常降级 |
| `CacheSerializationTest` | 2 | 缓存 JSON 序列化往返 |
| `CacheTtlTest` | 1 | 缓存 TTL 抖动 |

`StudentServiceTest` 连接真实数据库，`@Transactional` 自动回滚。运行前需保证 MySQL 已启动且 `demo_db` 已初始化。
`UploadPhotoTest` 把上传目录临时指向 `target/test-uploads`，不会污染项目根目录的 `uploads/`。
