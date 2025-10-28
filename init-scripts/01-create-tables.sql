-- Criação das tabelas para análise de skins

-- Tabela de análises de skins
CREATE TABLE IF NOT EXISTS skin_analysis (
    id BIGSERIAL PRIMARY KEY,
    fonte VARCHAR(64) NOT NULL,
    skin_name_en VARCHAR(255) NOT NULL,
    preco_atual NUMERIC(12,2) NOT NULL,
    preco_anunciar NUMERIC(12,2) NOT NULL,
    valor_liquido NUMERIC(12,2) NOT NULL,
    margem NUMERIC(12,2) NOT NULL,
    margem_pct NUMERIC(7,3) NOT NULL,
    mediana_conc NUMERIC(12,2),
    media_conc NUMERIC(12,2),
    min_conc NUMERIC(12,2),
    max_conc NUMERIC(12,2),
    std_hist NUMERIC(12,4),
    vol_hist NUMERIC(12,4),
    vendas_24h INTEGER,
    vendas_7d INTEGER,
    tempo_ultima_venda_sec INTEGER,
    liquidez_norm NUMERIC(7,4),
    volatilidade_norm NUMERIC(7,4),
    score INTEGER NOT NULL,
    features_json JSONB NOT NULL,
    analisado_em TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Tabela de modelos de ML
CREATE TABLE IF NOT EXISTS ml_model (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    version INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    model_blob BYTEA NOT NULL
);

-- Índices para performance
CREATE INDEX IF NOT EXISTS idx_skin_name_en ON skin_analysis(skin_name_en);
CREATE INDEX IF NOT EXISTS idx_score_desc ON skin_analysis(score DESC);
CREATE INDEX IF NOT EXISTS idx_analisado_em ON skin_analysis(analisado_em);
CREATE INDEX IF NOT EXISTS idx_ml_model_name ON ml_model(name);
CREATE INDEX IF NOT EXISTS idx_ml_model_version ON ml_model(name, version DESC);

-- Comentários das tabelas
COMMENT ON TABLE skin_analysis IS 'Análises de skins com features e scores de ML';
COMMENT ON TABLE ml_model IS 'Modelos de machine learning serializados';
COMMENT ON COLUMN skin_analysis.features_json IS 'Features extraídas em formato JSON para ML';
COMMENT ON COLUMN skin_analysis.score IS 'Score de 0-100 calculado por ML ou fallback';
COMMENT ON COLUMN ml_model.model_blob IS 'Modelo Tribuo serializado como bytea';


