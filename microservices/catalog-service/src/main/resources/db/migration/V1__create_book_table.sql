create table if not exists book (
    id bigserial primary key,
    title varchar(255) not null,
    isbn varchar(13) not null,
    available_copies integer not null default 0,
    constraint chk_book_available_copies_non_negative check (available_copies >= 0)
);

create unique index if not exists uq_book_isbn on book(isbn);

insert into book (title, isbn, available_copies)
values
    ('Clean Code', '9780132350884', 5),
    ('Effective Java', '9780134685991', 3),
    ('Domain-Driven Design', '9780321125217', 2)
on conflict (isbn) do nothing;

