create table admin
(
    id          bigint auto_increment
        primary key,
    username    varchar(50)                        not null,
    password    varchar(255)                       not null,
    role        tinyint  default 1                 null comment '1普通管理员 2超级管理员',
    create_time datetime default CURRENT_TIMESTAMP null,
    constraint username
        unique (username)
)
    charset = utf8mb4;

