CREATE INDEX idx_sessao_votacao_pauta ON sessao_votacao (pauta_id);
CREATE INDEX idx_sessao_votacao_fecha_em ON sessao_votacao (fecha_em);
CREATE INDEX idx_voto_pauta ON voto (pauta_id);
CREATE INDEX idx_voto_sessao ON voto (sessao_id);
