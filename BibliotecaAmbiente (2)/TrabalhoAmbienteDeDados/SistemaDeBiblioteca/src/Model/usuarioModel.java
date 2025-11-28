package Model;

public class usuarioModel {
    private String matricula;
    private String nome;
    private String cpf;
    private String endereco;
    private String email;
    private String senha;
    private String telefone;
    private String dataCadastro;
    private String statusAcademico;
    private String tipo;


    public usuarioModel() {}


    public usuarioModel(int id, String nome, String cpf, String email, String telefone,
                        String endereco, String matricula, String statusAcademico) {
        this.matricula = matricula;
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.telefone = telefone;
        this.endereco = endereco;
        this.statusAcademico = statusAcademico;
        this.senha = "123456";
        this.tipo = "USUARIO";

        System.out.println("DEBUG: Usuario criado (construtor simplificado) - " + nome);
    }

    // Construtor completo para recuperação do banco
    public usuarioModel(String matricula, String nome, String cpf, String endereco, String email,
                        String senha, String telefone, String statusAcademico, String tipo) {
        this.matricula = matricula;
        this.nome = nome;
        this.cpf = cpf;
        this.endereco = endereco;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.statusAcademico = statusAcademico;
        this.tipo = tipo;

        System.out.println("DEBUG: Usuario criado (construtor completo) - " + nome + " | Tipo: " + tipo);
    }

    // Getters e Setters
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(String dataCadastro) { this.dataCadastro = dataCadastro; }

    public String getStatusAcademico() { return statusAcademico; }
    public void setStatusAcademico(String statusAcademico) { this.statusAcademico = statusAcademico; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    // Método para compatibilidade com código antigo que usa int como ID
    public int getIdUsuario() {
        try {
            return Integer.parseInt(matricula);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void setIdUsuario(int id) {
        this.matricula = String.valueOf(id);
    }
    // Simula cadastro de usuário
    public boolean cadastrarUsuario(usuarioModel usuario) {
        System.out.println("Usuário cadastrado: " + usuario.getNome());
        return true;
    }

    // Simula autenticação
    public boolean autenticar(String matricula, String senha) {
        return this.matricula.equals(matricula) && this.senha.equals(senha);
    }

    // Simula listagem de todos os usuários
    public java.util.List<usuarioModel> listarTodos() {
        java.util.List<usuarioModel> lista = new java.util.ArrayList<>();
        lista.add(this);
        return lista;
    }

}