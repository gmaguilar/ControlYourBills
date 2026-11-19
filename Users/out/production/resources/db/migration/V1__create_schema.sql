CREATE TABLE users (
       id            UUID          NOT NULL,
       name          VARCHAR(100)  NOT NULL,
       surname       VARCHAR(100)  NOT NULL,
       email         VARCHAR(254)  NOT NULL,
       password_hash VARCHAR(100)  NOT NULL,
       user_group    VARCHAR(10)   NOT NULL,
       creation_date TIMESTAMPTZ   NOT NULL,
       budget        NUMERIC(12,2) NOT NULL DEFAULT 0,
       qty_wasted    NUMERIC(12,2) NOT NULL DEFAULT 0,
       version       BIGINT        NOT NULL DEFAULT 0,
       CONSTRAINT pk_users PRIMARY KEY (id),
       CONSTRAINT uq_users_email UNIQUE (email),
       CONSTRAINT ck_users_group CHECK (user_group IN ('USER', 'ADMIN')),
       CONSTRAINT ck_users_budget CHECK (budget >= 0),
       CONSTRAINT ck_users_qty_wasted CHECK (qty_wasted >= 0)
);