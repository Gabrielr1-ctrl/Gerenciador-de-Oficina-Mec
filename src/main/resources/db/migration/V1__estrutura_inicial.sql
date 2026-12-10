CREATE TABLE clientes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  versao BIGINT NOT NULL DEFAULT 0,
  nome VARCHAR(150) NOT NULL,
  telefone VARCHAR(25) NOT NULL
);

CREATE TABLE usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  versao BIGINT NOT NULL DEFAULT 0,
  nome VARCHAR(150) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  senha VARCHAR(100) NOT NULL,
  perfil VARCHAR(20) NOT NULL,
  cliente_id BIGINT,
  FOREIGN KEY (cliente_id) REFERENCES clientes(id)
);

CREATE TABLE veiculos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  versao BIGINT NOT NULL DEFAULT 0,
  cliente_id BIGINT NOT NULL,
  marca VARCHAR(60) NOT NULL,
  modelo VARCHAR(100) NOT NULL,
  placa VARCHAR(7) NOT NULL UNIQUE,
  ano INT NOT NULL,
  obs VARCHAR(1000),
  FOREIGN KEY (cliente_id) REFERENCES clientes(id)
);

CREATE TABLE agendamentos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  versao BIGINT NOT NULL DEFAULT 0,
  veiculo_id BIGINT NOT NULL,
  data_hora TIMESTAMP(6) NOT NULL,
  descricao VARCHAR(2000) NOT NULL,
  status VARCHAR(20) NOT NULL,
  FOREIGN KEY (veiculo_id) REFERENCES veiculos(id)
);

CREATE TABLE servicos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  versao BIGINT NOT NULL DEFAULT 0,
  veiculo_id BIGINT NOT NULL,
  mecanico_id BIGINT,
  agendamento_id BIGINT UNIQUE,
  descricao VARCHAR(2000) NOT NULL,
  data_hora TIMESTAMP(6) NOT NULL,
  status VARCHAR(20) NOT NULL,
  valor_mao_obra DECIMAL(12,2) NOT NULL,
  concluido_em TIMESTAMP(6),
  FOREIGN KEY (veiculo_id) REFERENCES veiculos(id),
  FOREIGN KEY (mecanico_id) REFERENCES usuarios(id),
  FOREIGN KEY (agendamento_id) REFERENCES agendamentos(id)
);

CREATE TABLE pecas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  versao BIGINT NOT NULL DEFAULT 0,
  codigo VARCHAR(50) NOT NULL UNIQUE,
  descricao VARCHAR(150) NOT NULL,
  categoria VARCHAR(60) NOT NULL,
  quantidade INT NOT NULL,
  estoque_minimo INT NOT NULL,
  preco_unitario DECIMAL(12,2) NOT NULL
);

CREATE TABLE itens_servico (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  versao BIGINT NOT NULL DEFAULT 0,
  servico_id BIGINT NOT NULL,
  peca_id BIGINT NOT NULL,
  quantidade INT NOT NULL,
  preco_unitario DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (servico_id) REFERENCES servicos(id),
  FOREIGN KEY (peca_id) REFERENCES pecas(id)
);

CREATE TABLE movimentacoes_estoque (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  versao BIGINT NOT NULL DEFAULT 0,
  peca_id BIGINT NOT NULL,
  servico_id BIGINT,
  usuario_id BIGINT NOT NULL,
  tipo VARCHAR(20) NOT NULL,
  quantidade INT NOT NULL,
  observacao VARCHAR(1000),
  data_hora TIMESTAMP(6) NOT NULL,
  FOREIGN KEY (peca_id) REFERENCES pecas(id),
  FOREIGN KEY (servico_id) REFERENCES servicos(id),
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);
