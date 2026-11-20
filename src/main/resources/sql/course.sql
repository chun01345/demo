drop table course;
create table course (
  course_id          bigint       not null auto_increment comment '主键ID',
  course_name        varchar(20)  not null comment '课程名',
  course_teacher     varchar(20)  not null comment '教师',
  course_time        int          not null comment '时间',
  course_description varchar(100) default null comment '描述',
  course_create_time datetime not null default current_timestamp comment '创建时间',
  course_update_time datetime not null default current_timestamp
      on update current_timestamp comment '更新时间',
  primary key (course_id)
)comment='课程表';

insert into course (course_name,course_teacher, course_time, course_description) values
('Java程序设计', '张三', 160, '这是一门关于Java的课程'),
('数据库系统', '李四', 120, '这是一门关于数据库的课程'),
('数据结构', '王五', 120, '这是一门关于数据结构的课程'),
('计算机网络', '赵六', 160, '这是一门关于计算机网络的课程'),
('软件工程', '孙七', 120, '这是一门关于软件工程的课程');


