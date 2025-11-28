-- =======================================
-- RECRIAÇÃO DO BANCO
-- =======================================
DROP DATABASE IF EXISTS Biblioteca;
CREATE DATABASE Biblioteca;
USE Biblioteca;

-- =======================================
-- TABELA: USUÁRIO
-- =======================================
CREATE TABLE Usuario (
    matricula VARCHAR(20) PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf CHAR(11) NOT NULL UNIQUE,
    endereco VARCHAR(150),
    email VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    telefone VARCHAR(15),
    data_cadastro DATE DEFAULT (CURDATE()),
    status_academico ENUM('GRADUANDO', 'GRADUADO', 'POS-GRADUADO') NOT NULL,
    tipo ENUM('ADMIN', 'USUARIO') DEFAULT 'USUARIO'
);

-- =======================================
-- TABELA: LIVRO
-- =======================================
CREATE TABLE Livro (
    codigo_livro VARCHAR(30) PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    ano_publicacao INT NOT NULL CHECK (ano_publicacao BETWEEN 1000 AND 2100),
    categoria VARCHAR(50) NOT NULL,
    isbn VARCHAR(20) UNIQUE,
    status_livro ENUM('DISPONIVEL', 'EMPRESTADO', 'CONSULTA_LOCAL') DEFAULT 'DISPONIVEL'
);


-- =======================================
-- TABELA: EMPRÉSTIMO
-- =======================================
CREATE TABLE Emprestimo (
    codigo_emprestimo VARCHAR(30) PRIMARY KEY,
    matricula_usuario VARCHAR(20) NOT NULL,
    codigo_livro VARCHAR(30) NOT NULL,
    data_retirada DATE NOT NULL,
    data_prevista_devolucao DATE NOT NULL,
    data_devolucao DATE,
    multa DECIMAL(8,2) DEFAULT 0.00,
    FOREIGN KEY (matricula_usuario) REFERENCES Usuario(matricula)
        ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (codigo_livro) REFERENCES Livro(codigo_livro)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- =======================================
-- INSERÇÕES: USUÁRIOS
-- =======================================
INSERT INTO Usuario (matricula, nome, cpf, endereco, email, senha, telefone, status_academico, tipo) VALUES
('2023001', 'Arthur Soares', '12345678901', 'Rua das Flores, 123', 'arthur@edu.unifor', '1234', '85988887777', 'GRADUANDO', 'USUARIO'),
('2023002', 'Allan Justo', '98765432100', 'Av. Central, 456', 'allan@edu.unifor', '1234', '85999998888', 'POS-GRADUADO', 'ADMIN'),
('2023003', 'Smizinho', '32165498700', 'Rua dos Ipês, 99', 'smizinho@edu.unifor', '1234', '85977776666', 'GRADUADO', 'USUARIO'),
('2023004', 'Carlos Pereira', '85214796300', 'Rua Lago Azul, 55', 'carlos@edu.unifor', '1234', '85988889999', 'GRADUANDO', 'USUARIO'),
('2023005', 'Fernanda Lima', '75395145600', 'Av. Beira Mar, 789', 'fernanda@edu.unifor', '1234', '85981113333', 'POS-GRADUADO', 'USUARIO'),
('2023006', 'Ana Drummond', '45678912300', 'Rua das Palmeiras, 321', 'ana@edu.unifor', '1234', '85982224444', 'GRADUANDO', 'USUARIO');

-- =======================================
-- INSERÇÕES: LIVROS
-- =======================================
INSERT INTO Livro (codigo_livro, titulo, autor, ano_publicacao, categoria, isbn, status_livro) VALUES
('L001', 'Dom Casmurro', 'Machado de Assis', 1899, 'Romance', '978-85-1234-001-1', 'DISPONIVEL'),
('L002', 'O Cortiço', 'Aluísio Azevedo', 1890, 'Realismo', '978-85-1234-002-8', 'EMPRESTADO'),
('L003', 'Iracema', 'José de Alencar', 1865, 'Literatura Brasileira', '978-85-1234-003-5', 'CONSULTA_LOCAL'),
('L004', 'O Alienista', 'Machado de Assis', 1882, 'Conto', '978-85-1234-004-2', 'DISPONIVEL'),
('L005', 'Memórias Póstumas de Brás Cubas', 'Machado de Assis', 1881, 'Romance', '978-85-1234-005-9', 'DISPONIVEL'),
('L006', 'Grande Sertão: Veredas', 'Guimarães Rosa', 1956, 'Romance', '978-85-1234-006-6', 'DISPONIVEL');

-- =======================================
-- INSERÇÕES: EMPRÉSTIMOS
-- =======================================
INSERT INTO Emprestimo (codigo_emprestimo, matricula_usuario, codigo_livro, data_retirada, data_prevista_devolucao, data_devolucao, multa) VALUES
('E001', '2023001', 'L002', '2025-10-01', '2025-10-08', '2025-10-10', 4.00),
('E002', '2023003', 'L005', '2025-10-02', '2025-10-09', NULL, 0.00),
('E003', '2023004', 'L006', '2025-09-25', '2025-10-02', '2025-10-05', 6.00);

-- =======================================
-- VIEW: MULTAS E STATUS
-- =======================================
CREATE OR REPLACE VIEW ViewMultas AS
SELECT 
    e.codigo_emprestimo,
    u.nome AS usuario,
    u.status_academico,
    l.titulo AS livro,
    l.status_livro,
    e.data_retirada,
    e.data_prevista_devolucao,
    e.data_devolucao,
    CASE 
        WHEN e.data_devolucao IS NULL AND CURDATE() > e.data_prevista_devolucao
            THEN DATEDIFF(CURDATE(), e.data_prevista_devolucao) * 2
        WHEN e.data_devolucao IS NOT NULL AND e.data_devolucao > e.data_prevista_devolucao
            THEN DATEDIFF(e.data_devolucao, e.data_prevista_devolucao) * 2
        ELSE 0
    END AS multa_calculada,
    CASE 
        WHEN e.data_devolucao IS NULL THEN 'EM ANDAMENTO'
        WHEN e.data_devolucao > e.data_prevista_devolucao THEN 'ATRASADO'
        ELSE 'DEVOLVIDO'
    END AS status_emprestimo
FROM Emprestimo e
JOIN Usuario u ON e.matricula_usuario = u.matricula
JOIN Livro l ON e.codigo_livro = l.codigo_livro;

-- =======================================
-- CONSULTAS DE TESTE
-- =======================================
SELECT * FROM Usuario;
SELECT * FROM Livro;
SELECT * FROM Emprestimo;
SELECT * FROM ViewMultas;
