drop table if exists student_course;
create table student_course (
  id          bigint       not null auto_increment comment '主键ID',
  student_id  bigint       not null comment '学生ID',
  course_id   bigint       not null comment '课程ID',
  score       decimal(10,2) default null comment '分数',
# 同一个学生同一门课只能选一次
  unique key uk_sc (student_id, course_id),
# 关联学生表和课程表
  CONSTRAINT student_course_ibfk_1 FOREIGN KEY (student_id) REFERENCES student (student_id),
  CONSTRAINT student_course_ibfk_2 FOREIGN KEY (course_id)  REFERENCES course (course_id),
  primary key (id)
)comment='学生课程表中间表';


insert into student_course (student_id, course_id, score)
values (1, 1, 90.50),
       (7, 2, 85.00),
       (2, 1, 78.00),
       (6, 3, 92.50),
       (3, 2, 88.00),
       (3, 4, 95.00),
       (10, 1, 85.00),
       (6, 2, 90.50),
       (9, 4, 88.00),
       (5, 1, 92.50),
       (8, 4, 88.00),
       (11, 3, 92.50),
       (7, 3, 85.00),
       (11, 5, 90.50);

/*
# 通过学生id排序
# 隐式内连接
select s.student_id, s.student_name,
c.course_name,
e.score
from student s,course c,student_course e
where e.course_id = c.course_id  and e.student_id = s.student_id
order by s.student_id;

# 显式内连接
select s.student_id, s.student_name,
c.course_name,
e.score
from student s
inner join student_course e on e.student_id = s.student_id
inner join course c on e.course_id = c.course_id
order by s.student_id;
# inner 关键字可以省略


# 左外连接，包含所有学生信息
select s.*,
c.course_name,
e.score
from student s
left join student_course e on e.student_id = s.student_id
left join course c on e.course_id = c.course_id
order by s.student_id;

# 右外连接，包含所有课程信息
select s.student_id, s.student_name,
c.course_name,
e.score
from student s
right join student_course e on e.student_id = s.student_id
right join course c on e.course_id = c.course_id
order by s.student_id;


# 自连接
# 如果找班长，班长的班长是 1
# 自连接的表别名必须不同
# select s1.*, s2.student_name as class_leader
# from student s1
# left join student s2 on s1.class_leader = s2.student_id;


# 联合查询
# 两个条件生效，合并结果
select *
from student_course
where student_id = 1
# 去重
union
# 不去重
# union all
select *
from student_course
where course_id = 1;

# 标量子查询

select student_id from student_course
where student_course.course_id =
      (select course_id from course where course_name = 'Java程序设计');
select student.student_name from student where student.student_id =
                               (select student_id from student_course
                                                  where student_course.course_id =
                                                        (select course_id from course where course_name = '软件工程'));


# 列子查询
# in
# select student.student_name from student where student.student_id =
#                                        (select student_id from student_course
#                                         where student_course.course_id =
#                                               (select course_id from course where course_name = 'Java程序设计'));
select student.student_name from student where student.student_id in
                                       (select student_id from student_course
                                        where course_id =
                                              (select course_id from course where course_name = 'Java程序设计'));

# 行子查询

select student.* from student where student.student_id in
                                       (select student_id from student_course
                                        where student_course.course_id =
                                              (select course_id from course where course_name = '软件工程'));


# 表子查询
select student.* from student where student.student_id in
                                       (select student_id from student_course
                                        where course_id =
                                              (select course_id from course where course_name = 'Java程序设计'));

select *
from student;
select * from course;
select *
from student_course;
*/