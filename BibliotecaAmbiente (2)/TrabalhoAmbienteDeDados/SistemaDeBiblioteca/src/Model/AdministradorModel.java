package Model;

public class AdministradorModel {
    private int idAdministrador;
    private String nome;
    private String usuario;
    private String senha;
    private String email;

    public AdministradorModel() {}

    public AdministradorModel(int idAdministrador, String nome, String usuario, String senha, String email) {
        this.idAdministrador = idAdministrador;
        this.nome = nome;
        this.usuario = usuario;
        this.senha = senha;
        this.email = email;
    }

    public int getIdAdministrador() { return idAdministrador; }
    public void setIdAdministrador(int idAdministrador) { this.idAdministrador = idAdministrador; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean validarSenha(String senha) {
        return this.senha.equals(senha);
    }
    public boolean autenticarAdministrador(String usuario, String senha) {
        return this.usuario.equals(usuario) && this.senha.equals(senha);
    }


    public java.util.List<AdministradorModel> listarTodos() {
        java.util.List<AdministradorModel> lista = new java.util.ArrayList<>();
        lista.add(this);
        return lista;
    }

}