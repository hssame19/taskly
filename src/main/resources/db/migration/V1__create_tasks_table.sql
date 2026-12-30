create table tb_tasks (
                         id varchar(255) primary key,
                         title varchar(255) not null,
                         created_at timestamp with time zone not null
);