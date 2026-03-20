CREATE TABLE voto (
    id BIGSERIAL PRIMARY KEY,
    pauta_id BIGINT NOT NULL,
    sessao_id BIGINT NOT NULL,
    associado_id VARCHAR(120) NOT NULL,
    cpf VARCHAR(11) NOT NULL,
    opcao VARCHAR(10) NOT NULL,
    votado_em TIMESTAMP NOT NULL,
    CONSTRAINT fk_voto_pauta FOREIGN KEY (pauta_id) REFERENCES pauta(id),
    CONSTRAINT fk_voto_sessao FOREIGN KEY (sessao_id) REFERENCES sessao_votacao(id),
    CONSTRAINT uk_voto_pauta_associado UNIQUE (pauta_id, associado_id)
);
