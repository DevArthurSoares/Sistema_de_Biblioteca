package Controller;

import Model.usuarioModel;
import java.util.ArrayList;
import java.util.List;

public class UsuarioController {

    private List<usuarioModel> usuarios = new ArrayList<>();

    // Cadastra novo usuário
    public boolean adicionarUsuario(usuarioModel usuario) {
        usuarios.add(usuario);
        System.out.println("DEBUG: Usuário adicionado -> " + usuario.getNome());
        return true;
    }

    // Remove usuário pela matrícula
    public boolean removerUsuario(String matricula) {
        return usuarios.removeIf(u -> u.getMatricula().equals(matricula));
    }

    // Lista todos os usuários
    public List<usuarioModel> listarUsuarios() {
        return usuarios;
    }

    // Autentica login
    public usuarioModel autenticarUsuario(String matricula, String senha) {
        for (usuarioModel u : usuarios) {
            if (u.getMatricula().equals(matricula) && u.getSenha().equals(senha)) {
                System.out.println("DEBUG: Usuário autenticado -> " + u.getNome());
                return u;
            }
        }
        System.out.println("DEBUG: Falha na autenticação");
        return null;
    }
}
