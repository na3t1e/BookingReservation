create table reader_favorite_book (
    reader_id bigint not null,
    book_id bigint not null,
    primary key (reader_id, book_id)
);

alter table reader_favorite_book
    add constraint fk_reader_favorite_book_reader
    foreign key (reader_id) references reader(id);

alter table reader_favorite_book
    add constraint fk_reader_favorite_book_book
    foreign key (book_id) references book(id);

create index idx_reader_favorite_book_reader on reader_favorite_book(reader_id);
create index idx_reader_favorite_book_book on reader_favorite_book(book_id);
