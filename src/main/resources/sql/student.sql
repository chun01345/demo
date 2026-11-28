drop table if exists student;

CREATE TABLE IF NOT EXISTS student (
  student_id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  student_sno         VARCHAR(20)  NOT NULL COMMENT '学号',
  student_name        VARCHAR(50)  NOT NULL COMMENT '姓名',
  student_age         INT          NOT NULL COMMENT '年龄',
  student_major       VARCHAR(50)  DEFAULT NULL COMMENT '专业',
  enroll_date DATE         DEFAULT NULL COMMENT '入学日期',
  student_telephone   VARCHAR(20)  DEFAULT NULL COMMENT '电话号码（唯一，用于验证码登录）',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
      ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

  PRIMARY KEY (student_id),
  UNIQUE KEY uk_sno (student_sno),   -- 学号唯一
  UNIQUE KEY uk_phone (student_telephone) -- 手机号唯一，验证码登录按手机号找人
)COMMENT = '学生表';


-- 初始化数据（登录密码在 user 表，学生表只存业务数据）
INSERT INTO student (student_sno, student_name, student_age, student_major, student_telephone, enroll_date) VALUES
        ('2024001', '张三', 19, '计算机科学与技术',       '13800000001', '2024-09-01'),
        ('2024002', '李四', 20, '软件工程',               '13800000002', '2024-09-01'),
        ('2024003', '王五', 18, '人工智能',               '13800000003', '2024-09-01'),
        ('2024004', '赵六', 21, '数据科学与大数据技术',   '13800000004', '2024-09-01'),
        ('2024005', '孙七', 19, '网络工程',               '13800000005', '2024-09-01'),
        ('2024006', '周八', 20, '信息安全',               '13800000006', '2024-09-01'),
        ('2024007', '吴九', 18, '电子信息工程',           '13800000007', '2024-09-01'),
        ('2024008', '郑十', 22, '计算机科学与技术',       '13800000008', '2024-09-01'),
        ('2024009', '陈晨', 19, '软件工程',               '13800000009', '2024-09-01'),
        ('2024010', '刘洋', 20, '人工智能',               '13800000010', '2024-09-01'),
        ('2024011', '黄磊', 21, '数学与应用数学',         '13800000011', '2024-09-01');
