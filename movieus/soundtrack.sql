create table soundtrack
(
    id        bigint auto_increment
        primary key,
    movie_id  bigint       not null,
    title     varchar(200) not null comment '歌曲名',
    artist    varchar(100) null comment '演唱者',
    audio_url varchar(255) not null comment '音频URL',
    cover_url varchar(255) null comment '封面URL'
)
    charset = utf8mb4;

