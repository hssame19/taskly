alter table tb_tasks
    add column description varchar(255),
    add column due_date date,
    add column status varchar(50) not null default 'TODO';