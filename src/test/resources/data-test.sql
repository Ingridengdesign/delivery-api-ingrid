-- --- SEÇÃO DE LIMPEZA (Compatível com H2) ---
-- Limpa as tabelas na ordem inversa de dependência para evitar erros de chave estrangeira.
DELETE FROM itens_pedido;
DELETE FROM pedidos;
DELETE FROM usuarios;
DELETE FROM produtos;
DELETE FROM restaurantes;
DELETE FROM clientes;

-- --- SEÇÃO DE INSERÇÃO DE DADOS ---

-- Inserir Clientes
INSERT INTO clientes (id, nome, email, telefone, endereco, ativo) VALUES
(1, 'Cliente Teste', 'cliente.teste@email.com', '11911111111', 'Rua de Teste, 1', true);

-- Inserir Restaurantes
INSERT INTO restaurantes (id, nome, categoria, ativo, taxa_entrega, avaliacao) VALUES
(1, 'Restaurante A de Teste', 'Italiana', true, 5.00, 4.5),
(2, 'Restaurante B de Teste', 'Hamburgueria', true, 3.50, 4.2);

-- Inserir Produtos
INSERT INTO produtos (id, nome, descricao, preco, categoria, disponivel, restaurante_id) VALUES
(1, 'Pizza Teste', 'Produto do Restaurante A', 35.90, 'Pizza', true, 1),
(2, 'Hamburguer Teste', 'Produto do Restaurante B', 22.90, 'Hambúrguer', true, 2),
(3, 'Lasanha Teste', 'Outro produto do Restaurante A', 28.90, 'Massa', true, 1);

-- Inserir Usuários (senha para todos é "123456")
INSERT INTO usuarios (id, nome, email, senha, papel, ativo, restaurante_id) VALUES
(1, 'Usuario Cliente', 'cliente@teste.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXulpZR8J4OY6Nd4EMCFyZw4ufC', 'CLIENTE', true, null),
(2, 'Dono Restaurante A', 'restauranteA@teste.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXulpZR8J4OY6Nd4EMCFyZw4ufC', 'RESTAURANTE', true, 1),
(3, 'Dono Restaurante B', 'restauranteB@teste.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXulpZR8J4OY6Nd4EMCFyZw4ufC', 'RESTAURANTE', true, 2);