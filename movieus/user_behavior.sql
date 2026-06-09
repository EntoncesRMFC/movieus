create table user_behavior
(
    id          bigint auto_increment
        primary key,
    user_id     bigint                             null,
    movie_id    bigint                             not null,
    behavior    varchar(20)                        not null comment 'view/click/search/play_complete',
    duration    int      default 0                 null comment '观看时长(秒)',
    create_time datetime default CURRENT_TIMESTAMP null
)
    charset = utf8mb4;

