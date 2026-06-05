--liquibase formatted sql
--changeset insurance-policy:003-create-axon-tables

CREATE TABLE IF NOT EXISTS DomainEventEntry (
    globalIndex          BIGINT AUTO_INCREMENT NOT NULL,
    aggregateIdentifier  VARCHAR(255) NOT NULL,
    sequenceNumber       BIGINT       NOT NULL,
    type                 VARCHAR(255),
    eventIdentifier      VARCHAR(255) NOT NULL,
    metaData             BLOB,
    payload              BLOB         NOT NULL,
    payloadRevision      VARCHAR(255),
    payloadType          VARCHAR(255) NOT NULL,
    timeStamp            VARCHAR(255) NOT NULL,
    PRIMARY KEY (globalIndex),
    UNIQUE (aggregateIdentifier, sequenceNumber),
    UNIQUE (eventIdentifier)
);

CREATE TABLE IF NOT EXISTS SnapshotEventEntry (
    aggregateIdentifier  VARCHAR(255) NOT NULL,
    sequenceNumber       BIGINT       NOT NULL,
    type                 VARCHAR(255) NOT NULL,
    eventIdentifier      VARCHAR(255) NOT NULL,
    metaData             BLOB,
    payload              BLOB         NOT NULL,
    payloadRevision      VARCHAR(255),
    payloadType          VARCHAR(255) NOT NULL,
    timeStamp            VARCHAR(255) NOT NULL,
    PRIMARY KEY (aggregateIdentifier, sequenceNumber),
    UNIQUE (eventIdentifier)
);

CREATE TABLE IF NOT EXISTS TokenEntry (
    processorName VARCHAR(255) NOT NULL,
    segment       INTEGER      NOT NULL,
    token         BLOB         NULL,
    tokenType     VARCHAR(255) NULL,
    timestamp     VARCHAR(255) NULL,
    owner         VARCHAR(255) NULL,
    PRIMARY KEY (processorName, segment)
);
