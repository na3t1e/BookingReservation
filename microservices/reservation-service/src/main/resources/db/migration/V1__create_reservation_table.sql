create table if not exists reservation (
    id bigserial primary key,
    reader_id bigint not null,
    book_id bigint not null,
    reserved_from timestamptz not null,
    reserved_to timestamptz not null,
    status varchar(50) not null,
    version bigint not null default 0
);

create index if not exists idx_reservation_reader_id on reservation(reader_id);
create index if not exists idx_reservation_book_id on reservation(book_id);
create index if not exists idx_reservation_status on reservation(status);

