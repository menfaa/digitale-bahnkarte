create table karte (
    kartennummer         varchar(19)              primary key,
    kunde_id             varchar(100)             not null,
    inhaber              varchar(100)             not null,
    email                varchar(200)             not null,
    typ                  varchar(20)              not null,
    gueltig_ab           date                     not null,
    gueltig_bis          date                     not null,
    status               varchar(20)              not null,
    gesperrt_am          timestamp with time zone,
    idempotenzschluessel varchar(36)              not null,
    version              bigint                   not null,
    constraint uq_karte_idempotenz unique (kunde_id, idempotenzschluessel)
);

create index ix_karte_gesperrt on karte (status, gesperrt_am);
