CREATE TABLE itr_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    client_id BIGINT NOT NULL,
    financial_year VARCHAR(20) NOT NULL,
    assessment_year VARCHAR(20) NOT NULL,
    return_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    acknowledgement_reference VARCHAR(150),
    filed_at DATETIME(6),
    remarks TEXT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_itr_records_client FOREIGN KEY (client_id) REFERENCES clients (id),
    CONSTRAINT uk_itr_records_client_year_type UNIQUE (client_id, financial_year, return_type)
);

CREATE TABLE tds_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    client_id BIGINT NOT NULL,
    financial_year VARCHAR(20) NOT NULL,
    quarter VARCHAR(2) NOT NULL,
    form_type VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    acknowledgement_reference VARCHAR(150),
    filed_at DATETIME(6),
    remarks TEXT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_tds_records_client FOREIGN KEY (client_id) REFERENCES clients (id),
    CONSTRAINT uk_tds_records_client_period UNIQUE (client_id, financial_year, quarter, form_type)
);

CREATE TABLE accounting_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    client_id BIGINT NOT NULL,
    transaction_date DATE NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    description VARCHAR(500) NOT NULL,
    reference_number VARCHAR(150),
    debit DECIMAL(19,4) NOT NULL DEFAULT 0,
    credit DECIMAL(19,4) NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_accounting_entries_client FOREIGN KEY (client_id) REFERENCES clients (id)
);
