drop table if exists student;

CREATE TABLE IF NOT EXISTS student (
  student_id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  student_sno         VARCHAR(20)  NOT NULL COMMENT '学号',
  student_name        VARCHAR(50)  NOT NULL COMMENT '姓名',
  student_password VARCHAR(100) DEFAULT NULL COMMENT '登录密码（加密存储）',
  student_age         INT          NOT NULL COMMENT '年龄',
  student_major       VARCHAR(50)  DEFAULT NULL COMMENT '专业',
  enroll_date DATE         DEFAULT NULL COMMENT '入学日期',
  student_telephone   VARCHAR(20)  DEFAULT NULL COMMENT '电话号码',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
      ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

  PRIMARY KEY (student_id),
  UNIQUE KEY uk_sno (student_sno) -- 学号唯一
)COMMENT = '学生表';


-- 初始化数据
INSERT INTO student (student_sno, student_name,student_password, student_age, student_major, student_telephone, enroll_date) VALUES
        ('2024001', '张三', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 19, '计算机科学与技术',       '12345678901', '2024-09-01'),
        ('2024002', '李四', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 20, '软件工程',               '12345678901', '2024-09-01'),
        ('2024003', '王五', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 18, '人工智能',               '12345678901', '2024-09-01'),
        ('2024004', '赵六', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 21, '数据科学与大数据技术',   '12345678901', '2024-09-01'),
        ('2024005', '孙七', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 19, '网络工程',               '12345678901', '2024-09-01'),
        ('2024006', '周八', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 20, '信息安全',               '12345678901', '2024-09-01'),
        ('2024007', '吴九', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 18, '电子信息工程',           '12345678901', '2024-09-01'),
        ('2024008', '郑十', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 22, '计算机科学与技术',       '12345678901', '2024-09-01'),
        ('2024009', '陈晨', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 19, '软件工程',               '12345678901', '2024-09-01'),
        ('2024010', '刘洋', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 20, '人工智能',               '12345678901', '2024-09-01'),
        ('2024011', '黄磊', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 21, '数学与应用数学',         '12345678901', '2024-09-01');
