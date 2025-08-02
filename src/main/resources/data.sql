
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE itens_pedido;
TRUNCATE TABLE pedidos;
TRUNCATE TABLE usuarios;
TRUNCATE TABLE produtos;
TRUNCATE TABLE restaurantes;
TRUNCATE TABLE clientes;


SET FOREIGN_KEY_CHECKS = 1;


-- Inserir Usuários de Teste (senha para todos é '123456')
INSERT INTO usuarios (nome, email, senha, papel, ativo, restaurante_id) VALUES
('Usuario Cliente', 'cliente@teste.com', '$2a$10$5OUj2RQ2YV0nUg1uY4AZROX6T./qq.vDLjO/bmTpwCvRLQ4eZK77q', 'CLIENTE', true, null),
('Usuario Restaurante', 'restaurante@teste.com', '$2a$10$5OUj2RQ2YV0nUg1uY4AZROX6T./qq.vDLjO/bmTpwCvRLQ4eZK77q', 'RESTAURANTE', true, 1);


-- Inserir restaurantes
INSERT INTO restaurantes (nome, categoria, endereco, telefone, taxa_entrega, avaliacao, ativo) VALUES
('Pizzaria Bella', 'Italiana', 'Av. Paulista, 1000', '1133331111', 5.00, 4.5, true),
('Burger House', 'Hamburgueria', 'Rua Augusta, 500', '1133332222', 3.50, 4.2, true),
('Sushi Master', 'Japonesa', 'Rua Liberdade, 200', '1133333333', 8.00, 4.8, false);


-- Inserir clientes
INSERT INTO clientes (nome, email, telefone, endereco, ativo) VALUES
('João Silva', 'joao@email.com', '11999991111', 'Rua A, 123', true),
('Maria Santos', 'maria@email.com', '11999992222', 'Rua B, 456', true),
('Pedro Oliveira', 'pedro@email.com', '11999993333', 'Rua C, 789', false);



-- Inserir produtos
INSERT INTO produtos (nome, descricao, preco, categoria, disponivel, restaurante_id) VALUES
('Pizza Margherita', 'Molho, mussarela e manjericão', 35.90, 'Pizza', true, 1),
('Pizza Calabresa', 'Molho, mussarela e calabresa', 38.90, 'Pizza', false, 1),
('Lasanha Bolonhesa', 'Massa com molho bolonhesa', 28.90, 'Massa', true, 1),
('X-Bacon', 'Pão, burger, queijo e bacon', 22.90, 'Hambúrguer', true, 2),
('Batata Frita G', 'Porção de batata frita', 12.90, 'Acompanhamento', true, 2),
('Combo Sashimi', '15 peças de sashimi', 45.90, 'Sashimi', true, 3);

-- Inserir pedidos
INSERT INTO pedidos (numero_pedido, status, subtotal, taxa_entrega, valor_total, cliente_id, restaurante_id, endereco_entrega, observacoes) VALUES
('PED001', 'ENTREGUE', 64.80, 5.00, 69.80, 1, 1, 'Rua A, 123', 'Sem cebola'),
('PED002', 'CONFIRMADO', 35.80, 3.50, 39.30, 2, 2, 'Rua B, 456', 'Caprichar no bacon');

-- Inserir itens dos pedidos
INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, preco_unitario, subtotal) VALUES
(1, 1, 1, 35.90, 35.90), -- Pedido 1, Pizza Margherita
(1, 3, 1, 28.90, 28.90), -- Pedido 1, Lasanha
(2, 4, 1, 22.90, 22.90), -- Pedido 2, X-Bacon
(2, 5, 1, 12.90, 12.90); -- Pedido 2, Batata Frita

