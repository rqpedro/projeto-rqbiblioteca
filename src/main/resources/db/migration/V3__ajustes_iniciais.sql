
UPDATE tb_autor SET nome = 'Anônimo' WHERE nome = 'anônimo';

INSERT INTO tb_role (authority) VALUES ('ROLE_LIBRARIAN');

ALTER TABLE tb_avaliacao ADD CONSTRAINT ck_avaliacao_nota CHECK (nota BETWEEN 1 AND 5);

