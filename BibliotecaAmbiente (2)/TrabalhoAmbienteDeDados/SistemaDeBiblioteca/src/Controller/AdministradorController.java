package Controller;

import Model.AdministradorModel;
import java.util.List;

/**
 * Controlador responsável pelas operações relacionadas aos administradores.
 */
public class AdministradorController {
    private AdministradorModel administradorModel;

    public AdministradorController() {
        this.administradorModel = new AdministradorModel();
    }

    /**
     * Verifica se o administrador existe com as credenciais informadas.
     */
    public boolean autenticar(String matricula, String senha) {
        return administradorModel.autenticarAdministrador(matricula, senha);
    }

    /**
     * Retorna a lista de todos os administradores cadastrados.
     */
    public List<AdministradorModel> listarTodos() {
        return administradorModel.listarTodos();
    }
}
