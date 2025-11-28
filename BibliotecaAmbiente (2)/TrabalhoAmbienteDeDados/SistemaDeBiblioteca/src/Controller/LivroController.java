package Controller;

import Model.LivroModel;
import java.util.ArrayList;
import java.util.List;

public class LivroController {

    private List<LivroModel> livros = new ArrayList<>();

    public boolean adicionarLivro(LivroModel livro) {
        livros.add(livro);
        System.out.println("DEBUG: Livro adicionado -> " + livro.getTitulo());
        return true;
    }

    public boolean removerLivro(String codigoLivro) {
        return livros.removeIf(l -> l.getCodigoLivro().equals(codigoLivro));
    }

    public List<LivroModel> listarLivros() {
        return livros;
    }

    public LivroModel buscarPorCodigo(String codigoLivro) {
        for (LivroModel l : livros) {
            if (l.getCodigoLivro().equals(codigoLivro)) {
                return l;
            }
        }
        return null;
    }
}
