package Controller;

import Model.AdministradorModel;
import Service.AdministratorService;
import Service.UsuarioService;

/**
 * Controlador responsável pela autenticação de usuários e administradores.
 * Atua como intermediário entre a TelaLoginView e as classes de serviço.
 */
public class LoginController {
    private AdministratorService administradorModel;
    private UsuarioService usuarioService;

    public LoginController() {
        administradorModel = new AdministratorService();
        usuarioService = new UsuarioService();
    }

    /**
     * Autentica o usuário com base no tipo selecionado (Administrador ou Usuário comum).
     * @return o objeto autenticado (AdministradorService ou usuarioService), ou null se falhar.
     */
    public Object autenticar(String matricula, String senha, String tipo) {
        if (tipo.equalsIgnoreCase("Administrador")) {
            AdministradorModel admin = administradorModel.autenticar(matricula, senha);
            return admin;
        } else {
            return usuarioService.autenticarUsuario(matricula, senha);
        }
    }
}
