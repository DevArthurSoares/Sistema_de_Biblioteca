package Service;

import Dao.ConexaoMYSQL;
import Model.AdministradorModel;

import java.sql.*;

public class AdministratorService {

    public AdministradorModel autenticar(String matricula, String senha) {
        String sql = "SELECT * FROM Usuario WHERE matricula = ? AND senha = ? AND tipo = 'ADMIN'";

        System.out.println("DEBUG: Tentando autenticar admin...");
        System.out.println("DEBUG: Matricula digitada: '" + matricula + "'");
        System.out.println("DEBUG: Senha digitada: '" + senha + "'");

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);
            stmt.setString(2, senha);

            System.out.println("DEBUG: SQL executado: " + sql);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("✓ Administrador autenticado!");
                System.out.println("DEBUG: Nome: " + rs.getString("nome"));
                System.out.println("DEBUG: Email: " + rs.getString("email"));

                return new AdministradorModel(
                        0,
                        rs.getString("nome"),
                        rs.getString("matricula"),
                        rs.getString("senha"),
                        rs.getString("email")
                );
            } else {
                System.out.println("✗ Nenhum admin encontrado com essas credenciais!");

                // Verificar se admin existe
                String sqlCheck = "SELECT matricula, senha, tipo FROM Usuario WHERE tipo = 'ADMIN'";
                try (Statement checkStmt = conn.createStatement();
                     ResultSet checkRs = checkStmt.executeQuery(sqlCheck)) {

                    System.out.println("DEBUG: Admins cadastrados no banco:");
                    while (checkRs.next()) {
                        System.out.println("  - Matricula: '" + checkRs.getString("matricula") +
                                "' | Senha: '" + checkRs.getString("senha") +
                                "' | Tipo: '" + checkRs.getString("tipo") + "'");
                    }
                } catch (SQLException e2) {
                    e2.printStackTrace();
                }
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao autenticar: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }
}