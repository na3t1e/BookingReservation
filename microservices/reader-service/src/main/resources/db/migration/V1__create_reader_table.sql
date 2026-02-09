create table if not exists reader (
    id bigserial primary key,
    username varchar(100) not null unique,
    password varchar(200) not null,
    role varchar(50) not null,
    full_name varchar(200) not null,
    version bigint not null default 0
);

insert into reader (username, password, role, full_name)
values ('admin', 'admin12345', 'ADMIN', 'System Admin')
on conflict (username) do nothing;

