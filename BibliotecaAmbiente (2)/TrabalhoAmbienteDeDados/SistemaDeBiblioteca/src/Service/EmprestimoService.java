package Service;

import Dao.ConexaoMYSQL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoService {
    private LivroService livroService;
    private int proximoNumero = 1;

    public EmprestimoService() {
        carregarProximoNumero();
    }

    public void setLivroObj(LivroService livroService) {
        this.livroService = livroService;
    }

    private void carregarProximoNumero() {
        String sql = "SELECT MAX(CAST(SUBSTRING(codigo_emprestimo, 2) AS UNSIGNED)) as max_num FROM Emprestimo";

        try (Connection conn = ConexaoMYSQL.getConexao();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                proximoNumero = rs.getInt("max_num") + 1;
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao carregar proximo numero: " + e.getMessage());
        }
    }

    public void adicionar(Model.EmprestimoModel emprestimoModel) {
        String codigo = "E" + String.format("%03d", proximoNumero++);
        emprestimoModel.setCodigoEmprestimo(codigo);

        String sql = "INSERT INTO Emprestimo (codigo_emprestimo, matricula_usuario, codigo_livro, data_retirada, data_prevista_devolucao, multa) VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConexaoMYSQL.getConexao();
            stmt = conn.prepareStatement(sql);

            stmt.setString(1, emprestimoModel.getCodigoEmprestimo());
            stmt.setString(2, emprestimoModel.getMatriculaUsuario());
            stmt.setString(3, emprestimoModel.getCodigoLivro());
            stmt.setDate(4, new java.sql.Date(emprestimoModel.getDataRetirada().getTime()));
            stmt.setDate(5, new java.sql.Date(emprestimoModel.getDataPrevistaDevolucao().getTime()));
            stmt.setDouble(6, emprestimoModel.getMulta());

            stmt.executeUpdate();

            System.out.println("✓ Emprestimo registrado no banco!");


            if (livroService != null) {
                livroService.atualizarStatus(emprestimoModel.getCodigoLivro(), "EMPRESTADO");
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao registrar emprestimo: " + e.getMessage());

            if (e.getMessage().contains("foreign key constraint")) {
                System.err.println("   → O livro com código '" + emprestimoModel.getCodigoLivro() + "' não existe no banco!");
                System.err.println("   → Cadastre o livro primeiro ou verifique o código.");
            }

            e.printStackTrace();
        } finally {


            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void atualizar(Model.EmprestimoModel emprestimoModel) {
        String sql = "UPDATE Emprestimo SET data_devolucao = ?, multa = ? WHERE codigo_emprestimo = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConexaoMYSQL.getConexao();
            stmt = conn.prepareStatement(sql);


            if (emprestimoModel.getDataDevolucao() != null) {
                stmt.setDate(1, new java.sql.Date(emprestimoModel.getDataDevolucao().getTime()));
            } else {
                stmt.setNull(1, Types.DATE);
            }

            stmt.setDouble(2, emprestimoModel.getMulta());
            stmt.setString(3, emprestimoModel.getCodigoEmprestimo());


            stmt.executeUpdate();

            System.out.println("✓ Emprestimo atualizado no banco!");


            if (emprestimoModel.getDataDevolucao() != null && livroService != null) {
                livroService.atualizarStatus(emprestimoModel.getCodigoLivro(), "DISPONIVEL");
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao atualizar emprestimo: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }

        }
    }

    public List<Model.EmprestimoModel> listarTodos() {
        List<Model.EmprestimoModel> emprestimoModels = new ArrayList<>();
        String sql = "SELECT * FROM Emprestimo ORDER BY codigo_emprestimo";

        try (Connection conn = ConexaoMYSQL.getConexao();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Model.EmprestimoModel e = new Model.EmprestimoModel(
                        rs.getString("codigo_emprestimo"),
                        rs.getString("matricula_usuario"),
                        rs.getString("codigo_livro"),
                        rs.getDate("data_retirada")
                );

                e.setDataPrevistaDevolucao(rs.getDate("data_prevista_devolucao"));
                e.setDataDevolucao(rs.getDate("data_devolucao"));
                e.setMulta(rs.getDouble("multa"));

                emprestimoModels.add(e);
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao listar emprestimos: " + e.getMessage());
            e.printStackTrace();
        }

        return emprestimoModels;
    }

    public Model.EmprestimoModel buscarPorId(int id) {
        String codigo = "E" + String.format("%03d", id);
        return buscarPorCodigo(codigo);
    }

    public Model.EmprestimoModel buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM Emprestimo WHERE codigo_emprestimo = ?";

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Model.EmprestimoModel e = new Model.EmprestimoModel(
                        rs.getString("codigo_emprestimo"),
                        rs.getString("matricula_usuario"),
                        rs.getString("codigo_livro"),
                        rs.getDate("data_retirada")
                );

                e.setDataPrevistaDevolucao(rs.getDate("data_prevista_devolucao"));
                e.setDataDevolucao(rs.getDate("data_devolucao"));
                e.setMulta(rs.getDouble("multa"));

                return e;
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao buscar emprestimo: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }
}