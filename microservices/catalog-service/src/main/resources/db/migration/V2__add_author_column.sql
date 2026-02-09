alter table book
    add column if not exists author varchar(255);

update book
set author = case
    when title = 'Clean Code' then 'Robert C. Martin'
    when title = 'Effective Java' then 'Joshua Bloch'
    when title = 'Domain-Driven Design' then 'Eric Evans'
    else coalesce(author, 'Unknown Author')
end
where author is null;

alter table book
    alter column author set not null;
