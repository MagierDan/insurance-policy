--liquibase formatted sql
--changeset insurance-policy:004-drop-unused-table

DROP TABLE IF EXISTS insurance_policy;
