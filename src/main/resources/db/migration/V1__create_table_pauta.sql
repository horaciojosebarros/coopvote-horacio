CREATE TABLE pauta (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(180) NOT NULL,
    descricao VARCHAR(1000),
    created_at TIMESTAMP NOT NULL
);
