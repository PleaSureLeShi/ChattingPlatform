--用户表
create table chat_platform.users
(
    id              bigint auto_increment
        primary key,
    username        varchar(50)                          not null,
    nickname        varchar(50)                          not null,
    password        varchar(255)                         not null,
    phone           varchar(20)                          null,
    email           varchar(100)                         null,
    avatar          longblob                             null,
    gender          enum ('M', 'F', 'O')                 null,
    bio             text                                 null,
    tags            text                                 null,
    role_id         int                                  null,
    status          int                                  not null,
    created_at      datetime   default CURRENT_TIMESTAMP null,
    updated_at      datetime   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    is_online       tinyint(1) default 0                 null,
    failed_attempts int                                  not null,
    last_login_at   datetime                             null,
    constraint email
        unique (email),
    constraint phone
        unique (phone),
    constraint username
        unique (username)
);

--房间表
create table chat_platform.rooms
(
    id          bigint auto_increment
        primary key,
    room_name   varchar(100)                       not null,
    room_passwd varchar(255)                       null,
    room_desc   text                               null,
    room_type   varchar(255)                       not null,
    room_status varchar(255)                       not null,
    max_members int                                not null,
    owner_id    bigint                             null,
    created_at  datetime default CURRENT_TIMESTAMP null,
    constraint room_name
        unique (room_name),
    constraint rooms_ibfk_1
        foreign key (owner_id) references chat_platform.users (id)
            on delete set null
);

--房间/用户关系表
create table if not exists chat_platform.room_users
(
    id         bigint auto_increment
    primary key,
    room_id    bigint                               not null,
    user_id    bigint                               not null,
    is_owner   tinyint(1) default 0                 null,
    is_muted   tinyint(1) default 0                 null,
    mute_until datetime                             null,
    status     varchar(255)                         null,
    joined_at  datetime   default CURRENT_TIMESTAMP null,
    constraint room_id
    unique (room_id, is_owner),
    constraint fk_room
    foreign key (room_id) references chat_platform.rooms (id)
    on delete cascade,
    constraint fk_ruser
    foreign key (user_id) references chat_platform.users (id)
    on delete cascade
    );

--消息表
create table chat_platform.messages
(
    id           bigint auto_increment
        primary key,
    content      text         not null,
    room_id      bigint       not null,
    sent_time    datetime(6)  not null,
    file_size    bigint       null,
    status       varchar(255) not null,
    message_type varchar(255) not null,
    user_id      bigint       not null
);

--好友关系表
create table chat_platform.friendships
(
    id           bigint auto_increment
        primary key,
    user_id      bigint                               not null,
    friend_id    bigint                               not null,
    status       varchar(255)                         not null,
    created_at   datetime   default CURRENT_TIMESTAMP null,
    updated_at   datetime   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    cooldown_end datetime                             null,
    is_deleted   tinyint(1) default 0                 null,
    remark       varchar(255)                         null,
    constraint user_id
        unique (user_id, friend_id),
    constraint fk_friendships_friend
        foreign key (friend_id) references chat_platform.users (id)
            on delete cascade,
    constraint fk_friendships_user
        foreign key (user_id) references chat_platform.users (id)
            on delete cascade
);

--好友消息表
create table chat_platform.friendmessage
(
    id        bigint auto_increment
        primary key,
    content   text        not null,
    sender    bigint      not null,
    is_read   bit         not null,
    timestamp datetime(6) not null,
    receiver  bigint      not null
);