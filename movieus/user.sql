create table user
(
    id          bigint auto_increment
        primary key,
    username    varchar(50)                        not null,
    password    varchar(255)                       not null,
    nickname    varchar(50)                        null,
    email       varchar(100)                       null,
    avatar      varchar(255)                       null comment '头像URL',
    gender      tinyint  default 0                 null comment '0未知 1男 2女',
    create_time datetime default CURRENT_TIMESTAMP null,
    update_time datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    constraint username
        unique (username)
)
    charset = utf8mb4;

