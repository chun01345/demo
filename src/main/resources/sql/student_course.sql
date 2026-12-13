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
       (11, 5, 90.50),
       (11, 4, 88.00),
        (11, 2, 88.00),
       (12, 5, 96.00),
       (12, 1, 63.00),
       (12, 2, 70.00),
       (13, 2, 69.00),
       (13, 3, 76.00),
       (13, 4, 83.00),
       (14, 4, 82.00),
       (14, 5, 89.00),
       (14, 1, 96.00),
       (15, 1, 95.00),
       (15, 2, 62.00),
       (15, 3, 69.00),
       (16, 3, 68.00),
       (16, 4, 75.00),
       (16, 5, 82.00),
       (17, 5, 81.00),
       (17, 1, 88.00),
       (17, 2, 95.00),
       (18, 2, 94.00),
       (18, 3, 61.00),
       (18, 4, 68.00),
       (19, 4, 67.00),
       (19, 5, 74.00),
       (19, 1, 81.00),
       (20, 1, 80.00),
       (20, 2, 87.00),
       (20, 3, 94.00),
       (21, 3, 93.00),
       (21, 4, 60.00),
       (21, 5, 67.00),
       (22, 5, 66.00),
       (22, 1, 73.00),
       (22, 2, 80.00),
       (23, 2, 79.00),
       (23, 3, 86.00),
       (23, 4, 93.00),
       (24, 4, 92.00),
       (24, 5, 99.00),
       (24, 1, 66.00),
       (25, 1, 65.00),
       (25, 2, 72.00),
       (25, 3, 79.00),
       (26, 3, 78.00),
       (26, 4, 85.00),
       (26, 5, 92.00),
       (27, 5, 91.00),
       (27, 1, 98.00),
       (27, 2, 65.00),
       (28, 2, 64.00),
       (28, 3, 71.00),
       (28, 4, 78.00),
       (29, 4, 77.00),
       (29, 5, 84.00),
       (29, 1, 91.00),
       (30, 1, 90.00),
       (30, 2, 97.00),
       (30, 3, 64.00),
       (31, 3, 63.00),
       (31, 4, 70.00),
       (31, 5, 77.00),
       (32, 5, 76.00),
       (32, 1, 83.00),
       (32, 2, 90.00),
       (33, 2, 89.00),
       (33, 3, 96.00),
       (33, 4, 63.00),
       (34, 4, 62.00),
       (34, 5, 69.00),
       (34, 1, 76.00),
       (35, 1, 75.00),
       (35, 2, 82.00),
       (35, 3, 89.00),
       (36, 3, 88.00),
       (36, 4, 95.00),
       (36, 5, 62.00),
       (37, 5, 61.00),
       (37, 1, 68.00),
       (37, 2, 75.00),
       (38, 2, 74.00),
       (38, 3, 81.00),
       (38, 4, 88.00),
       (39, 4, 87.00),
       (39, 5, 94.00),
       (39, 1, 61.00),
       (40, 1, 60.00),
       (40, 2, 67.00),
       (40, 3, 74.00),
       (41, 3, 73.00),
       (41, 4, 80.00),
       (41, 5, 87.00),
       (42, 5, 86.00),
       (42, 1, 93.00),
       (42, 2, 60.00),
       (43, 2, 99.00),
       (43, 3, 66.00),
       (43, 4, 73.00),
       (44, 4, 72.00),
       (44, 5, 79.00),
       (44, 1, 86.00),
       (45, 1, 85.00),
       (45, 2, 92.00),
       (45, 3, 99.00),
       (46, 3, 98.00),
       (46, 4, 65.00),
       (46, 5, 72.00),
       (47, 5, 71.00),
       (47, 1, 78.00),
       (47, 2, 85.00),
       (48, 2, 84.00),
       (48, 3, 91.00),
       (48, 4, 98.00),
       (49, 4, 97.00),
       (49, 5, 64.00),
       (49, 1, 71.00),
       (50, 1, 70.00),
       (50, 2, 77.00),
       (50, 3, 84.00),
       (51, 3, 83.00),
       (51, 4, 90.00),
       (51, 5, 97.00),
       (52, 5, 96.00),
       (52, 1, 63.00),
       (52, 2, 70.00),
       (53, 2, 69.00),
       (53, 3, 76.00),
       (53, 4, 83.00),
       (54, 4, 82.00),
       (54, 5, 89.00),
       (54, 1, 96.00),
       (55, 1, 95.00),
       (55, 2, 62.00),
       (55, 3, 69.00),
       (56, 3, 68.00),
       (56, 4, 75.00),
       (56, 5, 82.00),
       (57, 5, 81.00),
       (57, 1, 88.00),
       (57, 2, 95.00),
       (58, 2, 94.00),
       (58, 3, 61.00),
       (58, 4, 68.00),
       (59, 4, 67.00),
       (59, 5, 74.00),
       (59, 1, 81.00),
       (60, 1, 80.00),
       (60, 2, 87.00),
       (60, 3, 94.00),
       (61, 3, 93.00),
       (61, 4, 60.00),
       (61, 5, 67.00),
       (62, 5, 66.00),
       (62, 1, 73.00),
       (62, 2, 80.00),
       (63, 2, 79.00),
       (63, 3, 86.00),
       (63, 4, 93.00),
       (64, 4, 92.00),
       (64, 5, 99.00),
       (64, 1, 66.00),
       (65, 1, 65.00),
       (65, 2, 72.00),
       (65, 3, 79.00),
       (66, 3, 78.00),
       (66, 4, 85.00),
       (66, 5, 92.00),
       (67, 5, 91.00),
       (67, 1, 98.00),
       (67, 2, 65.00),
       (68, 2, 64.00),
       (68, 3, 71.00),
       (68, 4, 78.00),
       (69, 4, 77.00),
       (69, 5, 84.00),
       (69, 1, 91.00),
       (70, 1, 90.00),
       (70, 2, 97.00),
       (70, 3, 64.00),
       (71, 3, 63.00),
       (71, 4, 70.00),
       (71, 5, 77.00),
       (72, 5, 76.00),
       (72, 1, 83.00),
       (72, 2, 90.00),
       (73, 2, 89.00),
       (73, 3, 96.00),
       (73, 4, 63.00),
       (74, 4, 62.00),
       (74, 5, 69.00),
       (74, 1, 76.00),
       (75, 1, 75.00),
       (75, 2, 82.00),
       (75, 3, 89.00),
       (76, 3, 88.00),
       (76, 4, 95.00),
       (76, 5, 62.00),
       (77, 5, 61.00),
       (77, 1, 68.00),
       (77, 2, 75.00),
       (78, 2, 74.00),
       (78, 3, 81.00),
       (78, 4, 88.00),
       (79, 4, 87.00),
       (79, 5, 94.00),
       (79, 1, 61.00),
       (80, 1, 60.00),
       (80, 2, 67.00),
       (80, 3, 74.00),
       (81, 3, 73.00),
       (81, 4, 80.00),
       (81, 5, 87.00),
       (82, 5, 86.00),
       (82, 1, 93.00),
       (82, 2, 60.00),
       (83, 2, 99.00),
       (83, 3, 66.00),
       (83, 4, 73.00),
       (84, 4, 72.00),
       (84, 5, 79.00),
       (84, 1, 86.00),
       (85, 1, 85.00),
       (85, 2, 92.00),
       (85, 3, 99.00),
       (86, 3, 98.00),
       (86, 4, 65.00),
       (86, 5, 72.00),
       (87, 5, 71.00),
       (87, 1, 78.00),
       (87, 2, 85.00),
       (88, 2, 84.00),
       (88, 3, 91.00),
       (88, 4, 98.00),
       (89, 4, 97.00),
       (89, 5, 64.00),
       (89, 1, 71.00),
       (90, 1, 70.00),
       (90, 2, 77.00),
       (90, 3, 84.00),
       (91, 3, 83.00),
       (91, 4, 90.00),
       (91, 5, 97.00),
       (92, 5, 96.00),
       (92, 1, 63.00),
       (92, 2, 70.00),
       (93, 2, 69.00),
       (93, 3, 76.00),
       (93, 4, 83.00),
       (94, 4, 82.00),
       (94, 5, 89.00),
       (94, 1, 96.00),
       (95, 1, 95.00),
       (95, 2, 62.00),
       (95, 3, 69.00),
       (96, 3, 68.00),
       (96, 4, 75.00),
       (96, 5, 82.00),
       (97, 5, 81.00),
       (97, 1, 88.00),
       (97, 2, 95.00);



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

