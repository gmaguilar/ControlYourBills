CREATE TABLE bill (
    id             VARCHAR2(36)  NOT NULL,
    user_id        VARCHAR2(36)  NOT NULL,
    partaker_id    VARCHAR2(36),
    category_id    VARCHAR2(36)  NOT NULL,
    quantity       NUMBER(12,2)  NOT NULL,
    description    VARCHAR2(255) NOT NULL,
    status         VARCHAR2(20)  NOT NULL,
    payment_method VARCHAR2(20)  NOT NULL,
    creation_date  TIMESTAMP     NOT NULL,
    update_date    TIMESTAMP     NOT NULL,
    delete_date    TIMESTAMP,
    is_active      NUMBER(1)     DEFAULT 1 NOT NULL,
    version        NUMBER(19)    DEFAULT 0 NOT NULL,
    CONSTRAINT pk_bill PRIMARY KEY (id),
    CONSTRAINT ck_bill_quantity CHECK (quantity > 0),
    CONSTRAINT ck_bill_status CHECK (status IN ('PENDIENTE', 'PAGADO', 'CANCELADO', 'RECLAMADO', 'DEVUELTO')),
    CONSTRAINT ck_bill_payment CHECK (payment_method IN ('EFECTIVO', 'TARJETA', 'BIZUM', 'TRANSFERENCIA', 'OTRO')),
    CONSTRAINT ck_bill_active CHECK (is_active IN (0, 1))
);

CREATE INDEX ix_bill_user_active_date ON bill (user_id, is_active, creation_date);
CREATE INDEX ix_bill_partaker ON bill (partaker_id);
CREATE INDEX ix_bill_user_category ON bill (user_id, category_id);
