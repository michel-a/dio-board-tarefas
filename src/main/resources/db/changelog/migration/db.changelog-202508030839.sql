--liquibase formatted sql
--changeset malves:202508030839
--comment: boards table create

CREATE TABLE BOARD(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

--rollback DROP TABLE BOARDS