CREATE TABLE category (
    id              CHAR(36)     NOT NULL,
    user_id         CHAR(36)     NOT NULL,
    name            VARCHAR(100) NOT NULL,
    name_normalized VARCHAR(100) NOT NULL,
    description     VARCHAR(255) NOT NULL,
    created_at      DATETIME(6)  NOT NULL,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    parent_id       CHAR(36)     NULL,
    version         BIGINT       NOT NULL DEFAULT 0,
    
    active_name     VARCHAR(100) GENERATED ALWAYS AS (IF(is_active, name_normalized, NULL)) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uq_category_user_active_name UNIQUE (user_id, active_name),
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES category (id),
    INDEX ix_category_user_active (user_id, is_active)
) ENGINE = InnoDB;
