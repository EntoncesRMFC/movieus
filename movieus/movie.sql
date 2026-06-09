create table movie
(
    id           bigint auto_increment
        primary key,
    title        varchar(200)                            not null comment '标题',
    description  text                                    null comment '简介',
    cover_url    varchar(255)                            null comment '封面图URL',
    video_url    varchar(255)                            null comment '视频文件URL',
    director     varchar(100)                            null comment '导演',
    actors       varchar(500)                            null comment '主演，逗号分隔',
    release_year int                                     null comment '上映年份',
    region       varchar(50)                             null comment '地区',
    duration     int                                     null comment '时长(分钟)',
    view_count   bigint        default 0                 null comment '播放量',
    avg_rating   decimal(2, 1) default 0.0               null comment '平均评分',
    status       tinyint       default 1                 null comment '1上架 0下架',
    create_time  datetime      default CURRENT_TIMESTAMP null,
    update_time  datetime      default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP
)
    charset = utf8mb4;

