-- Criação das tabelas
CREATE TABLE IF NOT EXISTS clientes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    telefone VARCHAR(15),
    email VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS produtos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    descricao TEXT,
    estoque INT
);

CREATE TABLE IF NOT EXISTS comandas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cliente_id BIGINT NOT NULL,
    data_abertura TIMESTAMP NOT NULL,
    data_fechamento TIMESTAMP,
    valor_total DECIMAL(10,2) NOT NULL DEFAULT 0,
    pago BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (cliente_id) REFERENCES clientes(id)
);

CREATE TABLE IF NOT EXISTS itens_comanda (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    comanda_id BIGINT NOT NULL,
    produto_id BIGINT NOT NULL,
    quantidade INT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (comanda_id) REFERENCES comandas(id),
    FOREIGN KEY (produto_id) REFERENCES produtos(id)
);

-- Inserir alguns dados de exemplo
INSERT INTO clientes (nome, cpf, telefone, email) VALUES
('João Silva', '123.456.789-00', '(11) 99999-9999', 'joao@email.com'),
('Maria Santos', '987.654.321-00', '(11) 88888-8888', 'maria@email.com');

INSERT INTO produtos (nome, preco, descricao, estoque) VALUES
('Cerveja', 8.50, 'Cerveja 600ml', 100),
('Porção de Batatas', 25.00, 'Porção grande de batatas fritas', 50),
('Refrigerante', 6.00, 'Lata 350ml', 200),
('Porção de Calabresa', 30.00, 'Porção média de calabresa acebolada', 40);

-- Índices para melhor performance
CREATE INDEX idx_cliente_cpf ON clientes(cpf);
CREATE INDEX idx_produto_nome ON produtos(nome);
CREATE INDEX idx_comanda_cliente ON comandas(cliente_id);
CREATE INDEX idx_comanda_data ON comandas(data_abertura);
CREATE INDEX idx_item_comanda ON itens_comanda(comanda_id);
CREATE INDEX idx_item_produto ON itens_comanda(produto_id);
