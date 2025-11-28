package Service;

import Dao.ConexaoMYSQL;
import Model.usuarioModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioService {

    public void adicionar(usuarioModel usuarioModel) {
        String sql = "INSERT INTO Usuario (matricula, nome, cpf, endereco, email, senha, telefone, status_academico, tipo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuarioModel.getMatricula());
            stmt.setString(2, usuarioModel.getNome());

            // ====== TRATAMENTO DE CPF ======
            String cpf = usuarioModel.getCpf();
            if (cpf == null || cpf.isEmpty()) {
                cpf = "00000000000";
            } else {
                cpf = cpf.replaceAll("[^0-9]", "");
            }
            stmt.setString(3, cpf);

            stmt.setString(4, usuarioModel.getEndereco());
            stmt.setString(5, usuarioModel.getEmail());
            stmt.setString(6, usuarioModel.getSenha());
            stmt.setString(7, usuarioModel.getTelefone());

            // ====== TRATAMENTO DE STATUS ACADÊMICO ======
            String status = usuarioModel.getStatusAcademico();

            if (status == null || status.isEmpty()) {
                status = "GRADUANDO"; // valor padrão
            } else {
                status = status.trim().toUpperCase();

                switch (status) {
                    case "GRADUANDO":
                    case "GRADUADO":
                    case "POS-GRADUADO":
                        break;
                    default:
                        System.err.println("⚠ Status acadêmico inválido: " + status + " — usando 'GRADUANDO' como padrão.");
                        status = "GRADUANDO";
                }
            }
            stmt.setString(8, status);

            // ====== TIPO DE USUÁRIO ======
            stmt.setString(9, usuarioModel.getTipo() != null ? usuarioModel.getTipo() : "USUARIO");

            stmt.executeUpdate();

            System.out.println("✓ Usuario cadastrado no banco!");

        } catch (SQLException e) {
            System.err.println("✗ Erro ao cadastrar usuario: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void remover(String matricula) {
        String sql = "DELETE FROM Usuario WHERE matricula = ?";

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);
            stmt.executeUpdate();

            System.out.println("✓ Usuario removido!");

        } catch (SQLException e) {
            System.err.println("✗ Erro ao remover usuario: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void remover(int id) {
        remover(String.valueOf(id));
    }

    public List<usuarioModel> listarTodos() {
        List<usuarioModel> usuarioModels = new ArrayList<>();
        String sql = "SELECT * FROM Usuario ORDER BY matricula";

        try (Connection conn = ConexaoMYSQL.getConexao();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                usuarioModel u = new usuarioModel(
                        rs.getString("matricula"),
                        rs.getString("nome"),
                        rs.getString("cpf"),
                        rs.getString("endereco"),
                        rs.getString("email"),
                        rs.getString("senha"),
                        rs.getString("telefone"),
                        rs.getString("status_academico"),
                        rs.getString("tipo")
                );
                u.setDataCadastro(rs.getString("data_cadastro"));
                usuarioModels.add(u);
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao listar usuarios: " + e.getMessage());
            e.printStackTrace();
        }

        return usuarioModels;
    }

    public usuarioModel buscarPorId(int id) {
        return buscarPorMatricula(String.valueOf(id));
    }

    public usuarioModel buscarPorMatricula(String matricula) {
        String sql = "SELECT * FROM Usuario WHERE matricula = ?";

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                usuarioModel u = new usuarioModel(
                        rs.getString("matricula"),
                        rs.getString("nome"),
                        rs.getString("cpf"),
                        rs.getString("endereco"),
                        rs.getString("email"),
                        rs.getString("senha"),
                        rs.getString("telefone"),
                        rs.getString("status_academico"),
                        rs.getString("tipo")
                );
                u.setDataCadastro(rs.getString("data_cadastro"));
                return u;
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao buscar usuario: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public usuarioModel autenticarUsuario(String matricula, String senha) {
        String sql = "SELECT * FROM Usuario WHERE matricula = ? AND senha = ? AND tipo = 'USUARIO'";

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);
            stmt.setString(2, senha);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                usuarioModel u = new usuarioModel(
                        rs.getString("matricula"),
                        rs.getString("nome"),
                        rs.getString("cpf"),
                        rs.getString("endereco"),
                        rs.getString("email"),
                        rs.getString("senha"),
                        rs.getString("telefone"),
                        rs.getString("status_academico"),
                        rs.getString("tipo")
                );
                System.out.println("✓ Usuario autenticado: " + u.getNome());
                return u;
            } else {
                System.out.println("✗ Usuario nao encontrado ou senha incorreta");
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao autenticar usuario: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }
}
