package Service;

import Dao.ConexaoMYSQL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivroService {

    public LivroService() {

    }

    public void adicionar(Model.LivroModel livroModel) {
        String sql = "INSERT INTO Livro (codigo_livro, titulo, autor, ano_publicacao, categoria, isbn, status_livro) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livroModel.getCodigoLivro());
            stmt.setString(2, livroModel.getTitulo());
            stmt.setString(3, livroModel.getAutor());
            stmt.setInt(4, livroModel.getAnoPublicacao());
            stmt.setString(5, livroModel.getCategoria());
            stmt.setString(6, livroModel.getIsbn());
            stmt.setString(7, livroModel.getStatusLivro());

            stmt.executeUpdate();
            System.out.println("✓ Livro cadastrado no banco!");

        } catch (SQLException e) {
            System.err.println("✗ Erro ao cadastrar livro: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void remover(String codigoLivro) {
        String sql = "DELETE FROM Livro WHERE codigo_livro = ?";

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoLivro);
            stmt.executeUpdate();
            System.out.println("✓ Livro removido!");

        } catch (SQLException e) {
            System.err.println("✗ Erro ao remover livro: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Model.LivroModel> listarTodos() {
        List<Model.LivroModel> livroModels = new ArrayList<>();
        String sql = "SELECT * FROM Livro ORDER BY codigo_livro";

        try (Connection conn = ConexaoMYSQL.getConexao();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Model.LivroModel l = new Model.LivroModel(
                        rs.getString("codigo_livro"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getInt("ano_publicacao"),
                        rs.getString("categoria"),
                        rs.getString("isbn"),
                        rs.getString("status_livro")
                );
                livroModels.add(l);
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao listar livros: " + e.getMessage());
            e.printStackTrace();
        }

        return livroModels;
    }

    public Model.LivroModel buscarPorCodigo(String codigoLivro) {
        String sql = "SELECT * FROM Livro WHERE codigo_livro = ?";

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoLivro);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Model.LivroModel(
                        rs.getString("codigo_livro"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getInt("ano_publicacao"),
                        rs.getString("categoria"),
                        rs.getString("isbn"),
                        rs.getString("status_livro")
                );
            }

        } catch (SQLException e) {
            System.err.println("✗ Erro ao buscar livro: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public void atualizarStatus(String codigoLivro, String novoStatus) {
        String sql = "UPDATE Livro SET status_livro = ? WHERE codigo_livro = ?";

        try (Connection conn = ConexaoMYSQL.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, novoStatus);
            stmt.setString(2, codigoLivro);
            stmt.executeUpdate();

            System.out.println("✓ Status do livro atualizado!");

        } catch (SQLException e) {
            System.err.println("✗ Erro ao atualizar status: " + e.getMessage());
            e.printStackTrace();
 }
}
}