package Dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoMYSQL {

    private static final String URL = "jdbc:mysql://localhost:3306/Biblioteca";
    private static final String USUARIO = "root";
    private static final String SENHA = "12345678";

    private static Connection conexao = null;

    public static Connection getConexao() {
        try {
            if (conexao == null || conexao.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
                System.out.println("✓ Conexao com banco estabelecida!");
            }
            return conexao;
        } catch (ClassNotFoundException e) {
            System.err.println("✗ Driver JDBC nao encontrado!");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("✗ Erro ao conectar ao banco de dados!");
            e.printStackTrace();
            return null;
        }
    }

    public static void fecharConexao() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
                System.out.println("✓ Conexao fechada!");
            }
        } catch (SQLException e) {
            System.err.println("✗ Erro ao fechar conexao!");
            e.printStackTrace();
        }
    }

    public static boolean testarConexao() {
        try {
            Connection conn = getConexao();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}