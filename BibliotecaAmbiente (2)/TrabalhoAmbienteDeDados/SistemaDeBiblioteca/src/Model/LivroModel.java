package Model;

public class LivroModel {
    private String codigoLivro;
    private String titulo;
    private String autor;
    private int anoPublicacao;
    private String categoria;
    private String isbn;
    private String statusLivro;

    public LivroModel() {}

    public LivroModel(String codigoLivro, String titulo, String autor, int anoPublicacao,
                      String categoria, String isbn, String statusLivro) {
        this.codigoLivro = codigoLivro;
        this.titulo = titulo;
        this.autor = autor;
        this.anoPublicacao = anoPublicacao;
        this.categoria = categoria;
        this.isbn = isbn;
        this.statusLivro = statusLivro;
    }

    public String getCodigoLivro() { return codigoLivro; }
    public void setCodigoLivro(String codigoLivro) { this.codigoLivro = codigoLivro; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public int getAnoPublicacao() { return anoPublicacao; }
    public void setAnoPublicacao(int anoPublicacao) { this.anoPublicacao = anoPublicacao; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getStatusLivro() { return statusLivro; }
    public void setStatusLivro(String statusLivro) { this.statusLivro = statusLivro; }
    // Simula cadastro de livro
    public boolean cadastrarLivro(LivroModel livro) {
        System.out.println("Livro cadastrado: " + livro.getTitulo());
        return true;
    }

    // Simula listagem de livros
    public java.util.List<LivroModel> listarTodos() {
        java.util.List<LivroModel> lista = new java.util.ArrayList<>();
        lista.add(this);
        return lista;
    }

    // Atualiza status do livro (disponível, emprestado, consulta)
    public void atualizarStatus(String novoStatus) {
        this.statusLivro = novoStatus;
    }

}