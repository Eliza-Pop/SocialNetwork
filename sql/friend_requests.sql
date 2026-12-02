CREATE TABLE  friend_requests(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    from_id BIGINT not null references Users (id) ON DELETE CASCADE ,
    to_id BIGINT not null references Users (id) ON DELETE CASCADE ,
    date TIMESTAMP NOT NULL ,
    status varchar(10) not null default 'PENDING',
    check ( status in ('PENDING','APPROVED','REJECTED') ),
    check ( from_id <> to_id )
);

CREATE INDEX friend_requests_to_idx ON friend_requests(to_id);

CREATE UNIQUE INDEX friend_requests_one_pending_idx ON friend_requests(LEAST(from_id,to_id),GREATEST(from_id,to_id))
WHERE STATUS = 'PENDING';