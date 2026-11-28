-- 登录账号表：一个学生对应一个账号（1:1），管理员账号不关联学生
drop table if exists `user`;

create table `user` (
  id           bigint       not null auto_increment comment '账号ID',
  username     varchar(50)  not null comment '登录名（学号）',
  password     varchar(100) not null comment 'BCrypt 哈希',
  role         varchar(20)  not null default 'STUDENT' comment 'STUDENT / ADMIN',
  student_id   bigint       default null comment '关联学生，管理员为空',
  status       tinyint      not null default 1 comment '1 正常 0 禁用',
  create_time  datetime     not null default current_timestamp comment '创建时间',
  update_time  datetime     not null default current_timestamp
      on update current_timestamp comment '更新时间',
  primary key (id),
  unique key uk_username (username),
  unique key uk_student (student_id),
  constraint fk_user_student foreign key (student_id) references student (student_id)
) comment = '登录账号表';

-- 初始密码统一为 123456（BCrypt 哈希）
insert into `user` (username, password, role, student_id) values
('admin',   '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'ADMIN',   null),
('2024001', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 1),
('2024002', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 2),
('2024003', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 3),
('2024004', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 4),
('2024005', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 5),
('2024006', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 6),
('2024007', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 7),
('2024008', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 8),
('2024009', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 9),
('2024010', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 10),
('2024011', '$2a$10$ajjQ88YDeaqjNIP8qpOXye8Y.AfDHv/B3B8GwDWX2ji.PfPaU8tYm', 'STUDENT', 11);

-- 说明：
-- 1. 建表顺序：course.sql → student.sql → user.sql → student_course.sql
-- 2. 登录名统一用学号（student_sno），姓名不唯一，不能当账号
-- 3. 初始密码 123456，生产环境应改成随机密码并强制首次修改
