# 学生选课管理（Spring Boot + MyBatis）

一个基于 Spring Boot + MyBatis + MySQL 的学生 / 课程管理示例，覆盖分层开发、自定义校验注解、统一响应、全局异常、CORS、resultMap 多表映射与分页查询。

## 技术栈

| 组件 | 版本 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 4.0.9 |
| MyBatis Starter | 4.0.1 |
| MySQL | 5.7 |
| 构建 | Maven |

依赖只保留必要项：`spring-boot-starter-web`、`mybatis-spring-boot-starter`、`mysql-connector-j`、`spring-boot-starter-validation`、`spring-boot-starter-test`。

## 目录结构

```
src/main/java/com/example/demo/
├── DemoApplication.java              启动类（@MapperScan("com.example.demo.mapper")）
├── annotation/
│   ├── Phone.java                    自定义手机号校验注解（FIELD + PARAMETER）
│   └── validation/PhoneValidator.java 校验器：11 位，13/14/15/17/18/19 开头
├── common/
│   ├── Result.java                   统一响应体 {code, message, data}
│   ├── PageResult.java               分页结构 {total, page, size, totalPages, list}
│   └── ResultControllerAdvice.java   全局异常处理
├── controller/
│   ├── Code.java                     响应码常量
│   ├── StudentController.java        学生接口
│   └── CourseController.java         课程接口
├── entity/
│   ├── Student.java                  学生实体
│   ├── Course.java                   课程实体
│   └── StudentCourseVo.java          学生-课程-分数 查询结果
├── exception/                        业务异常 / 系统异常
├── mapper/                           StudentMapper、CourseMapper
├── service/                          接口 + impl 实现
└── CORS/Cors.java                    全局跨域配置

src/main/resources/
├── application.yml                   数据源 + MyBatis 配置
├── mapper/StudentMapper.xml          学生 SQL（含 resultMap、分页、三表联查）
├── mapper/CourseMapper.xml           课程 SQL
└── sql/                              建表与初始化脚本
```

## 数据库

库名 `demo_db`，三张表：

| 表 | 说明 |
| --- | --- |
| `student` | 学生（student_id 主键，学号唯一） |
| `course` | 课程 |
| `student_course` | 学生选课中间表（联合唯一键 `uk_sc(student_id, course_id)`，两个外键） |

初始化顺序（`student_course` 有外键指向另外两张表，必须先拆再建）：

```sql
-- 1. 先删中间表，避免外键阻塞后续 drop
drop table if exists student_course;

-- 2. 依次执行
source src/main/resources/sql/course.sql;
source src/main/resources/sql/student.sql;
source src/main/resources/sql/student_course.sql;
```

> 也可以在 IDEA 的数据库控制台里按同样顺序执行这三个文件。

## 配置

`application.yml` 关键项：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/demo_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 1234

mybatis:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.example.demo.entity
  configuration:
    map-underscore-to-camel-case: true
```

- `serverTimezone=Asia/Shanghai` 解决时区问题
- `type-aliases-package` 让 XML 里可以写 `Student`、`Course` 这种短别名
- `map-underscore-to-camel-case` 负责 `create_time → createTime` 这类自动映射

## 运行

```bash
# 方式一
mvn spring-boot:run

# 方式二：打包后运行
mvn -DskipTests package
java -jar target/*.jar
```

启动后默认监听 `http://localhost:8080`。

## 接口清单

### 学生

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/students` | 学生列表 |
| GET | `/students/{id}` | 按 ID 查询，不存在返回「学生不存在」 |
| POST | `/students` | 新增（`@Valid` 校验手机号） |
| PUT | `/students` | 修改 |
| DELETE | `/students/{id}` | 删除 |
| GET | `/students/page?pageNum=1&pageSize=5` | 分页查询 |
| GET | `/students/{id}/courses` | 该学生的选课与成绩（三表联查） |
| GET | `/students/check-phone?phone=13800138000` | 方法参数校验演示 |

### 课程

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/course` | 课程列表 |
| GET | `/course/{id}` | 按 ID 查询 |
| POST | `/course` | 新增 |
| PUT | `/course` | 修改 |
| DELETE | `/course/{id}` | 删除（有学生选修时返回「该课程还有学生选修，不能删除」） |

## 统一响应

所有接口返回同一结构：

```json
{ "code": 20014, "message": "查询成功", "data": {} }
```

| code | 含义 |
| --- | --- |
| 20011 / 20012 / 20013 / 20014 | 新增 / 删除 / 修改 / 查询成功 |
| 20015 ~ 20018 | 对应的失败 |
| 400 | 参数校验失败 |
| 99999 | 未预期异常（兜底） |

分页返回示例：

```json
{
  "code": 20014,
  "message": "查询成功",
  "data": {
    "total": 11,
    "page": 2,
    "size": 5,
    "totalPages": 3,
    "list": []
  }
}
```

## 校验与异常

- `@Phone`：11 位数字，以 13/14/15/17/18/19 开头，默认提示「手机号格式不正确」
  - 用在实体字段上：`@Valid @RequestBody Student` 触发
  - 用在方法参数上：接口类加 `@Validated` 后由 `check-phone` 演示
- 全局异常处理覆盖：`BusinessException`、`SystemException`、`MethodArgumentNotValidException`、`ConstraintViolationException`、`DataAccessException`、`Exception`

## 测试

```bash
mvn test
```

包含 1 个上下文加载测试 + 5 个 Service 层 CRUD 测试（连接真实数据库，`@Transactional` 自动回滚）。运行前需保证 MySQL 已启动且 `demo_db` 已初始化。
