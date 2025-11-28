package Dao;

public class Teste {
    public static void main(String[] args) {
         final String URL = "jdbc:mysql://localhost:3306/Biblioteca";
         final String USUARIO = "root";
         final String SENHA = "12345678";
        System.out.println("=== TESTE 1: Driver JDBC ===");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✓ Driver MySQL encontrado!\n");
        } catch (ClassNotFoundException e) {
            System.out.println("✗ Driver MySQL NAO encontrado!");
            System.out.println("Erro: " + e.getMessage() + "\n");
            return;
        }

        System.out.println("=== TESTE 2: Conexao com Banco ===");
        try {
            java.sql.Connection conn = java.sql.DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/Biblioteca",
                    "root",
                    "12345678"
            );
            System.out.println("✓ Conexao estabelecida com sucesso!");

            // Testar se tabela existe
            java.sql.Statement stmt = conn.createStatement();
            java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Usuario");

            if (rs.next()) {
                System.out.println("✓ Tabela Usuario existe!");
                System.out.println("Total de usuarios: " + rs.getInt(1) + "\n");
            }

            // Verificar admin
            System.out.println("=== TESTE 3: Procurando Admin ===");
            java.sql.PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT * FROM Usuario WHERE matricula = '2023002' AND tipo = 'ADMIN'"
            );
            java.sql.ResultSet rsAdmin = pstmt.executeQuery();

            if (rsAdmin.next()) {
                System.out.println("✓ Admin encontrado!");
                System.out.println("Nome: " + rsAdmin.getString("nome"));
                System.out.println("Matricula: " + rsAdmin.getString("matricula"));
                System.out.println("Senha: " + rsAdmin.getString("senha"));
            } else {
                System.out.println("✗ Admin NAO encontrado!");
                System.out.println("\nExecute este SQL no MySQL:");
                System.out.println("INSERT INTO Usuario (matricula, nome, cpf, endereco, email, senha, telefone, status_academico, tipo)");
                System.out.println("VALUES ('2023002', 'Administrador', '00000000000', '', 'admin@biblioteca.com', '1234', '', 'ATIVO', 'ADMIN');");
            }

            conn.close();

        } catch (java.sql.SQLException e) {
            System.out.println("✗ Erro ao conectar!");
            System.out.println("Mensagem: " + e.getMessage());
            System.out.println("\nVerifique:");
            System.out.println("1. MySQL esta rodando?");
            System.out.println("2. Banco 'Biblioteca' existe?");
            System.out.println("3. Usuario 'root' e senha '12345678' estao corretos?");
        }
    }
}