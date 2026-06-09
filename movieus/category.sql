create table category
(
    id         bigint auto_increment
        primary key,
    name       varchar(50)   not null,
    sort_order int default 0 null,
    constraint name
        unique (name)
)
    charset = utf8mb4;

