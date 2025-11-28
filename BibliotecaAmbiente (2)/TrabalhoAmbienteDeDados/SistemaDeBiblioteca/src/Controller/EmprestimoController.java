package Controller;

import Model.EmprestimoModel;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoController {

    private List<EmprestimoModel> emprestimos = new ArrayList<>();

    public boolean registrarEmprestimo(EmprestimoModel emprestimo) {
        emprestimos.add(emprestimo);
        System.out.println("DEBUG: Empréstimo registrado -> " + emprestimo.getCodigoEmprestimo());
        return true;
    }

    public boolean removerEmprestimo(String codigoEmprestimo) {
        return emprestimos.removeIf(e -> e.getCodigoEmprestimo().equals(codigoEmprestimo));
    }

    public List<EmprestimoModel> listarEmprestimos() {
        return emprestimos;
    }

    public EmprestimoModel buscarPorCodigo(String codigoEmprestimo) {
        for (EmprestimoModel e : emprestimos) {
            if (e.getCodigoEmprestimo().equals(codigoEmprestimo)) {
                return e;
            }
        }
        return null;
    }
}
