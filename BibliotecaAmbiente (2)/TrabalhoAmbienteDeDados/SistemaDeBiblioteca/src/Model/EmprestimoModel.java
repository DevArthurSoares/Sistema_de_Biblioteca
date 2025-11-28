package Model;

import java.util.Date;
import java.util.concurrent.TimeUnit;

public class EmprestimoModel {
    private String codigoEmprestimo;
    private String matriculaUsuario;
    private String codigoLivro;
    private Date dataRetirada;
    private Date dataDevolucao;
    private Date dataPrevistaDevolucao;
    private double multa;
    private boolean multaPaga;

    public EmprestimoModel() {}

    public EmprestimoModel(String codigoEmprestimo, String matriculaUsuario, String codigoLivro, Date dataRetirada) {
        this.codigoEmprestimo = codigoEmprestimo;
        this.matriculaUsuario = matriculaUsuario;
        this.codigoLivro = codigoLivro;
        this.dataRetirada = dataRetirada;
        this.multa = 0.0;
        this.multaPaga = false;
        this.dataPrevistaDevolucao = new Date(dataRetirada.getTime() + TimeUnit.DAYS.toMillis(7));
    }

    // Getters e Setters
    public String getCodigoEmprestimo() { return codigoEmprestimo; }
    public void setCodigoEmprestimo(String codigoEmprestimo) { this.codigoEmprestimo = codigoEmprestimo; }

    public String getMatriculaUsuario() { return matriculaUsuario; }
    public void setMatriculaUsuario(String matriculaUsuario) { this.matriculaUsuario = matriculaUsuario; }

    public String getCodigoLivro() { return codigoLivro; }
    public void setCodigoLivro(String codigoLivro) { this.codigoLivro = codigoLivro; }

    public Date getDataRetirada() { return dataRetirada; }
    public void setDataRetirada(Date dataRetirada) { this.dataRetirada = dataRetirada; }

    public Date getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(Date dataDevolucao) { this.dataDevolucao = dataDevolucao; }

    public Date getDataPrevistaDevolucao() { return dataPrevistaDevolucao; }
    public void setDataPrevistaDevolucao(Date dataPrevistaDevolucao) {
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
    }

    public double getMulta() { return multa; }
    public void setMulta(double multa) { this.multa = multa; }

    public boolean isMultaPaga() { return multaPaga; }
    public void setMultaPaga(boolean multaPaga) { this.multaPaga = multaPaga; }

    // Métodos de compatibilidade
    public int getIdEmprestimo() {
        try {
            return Integer.parseInt(codigoEmprestimo.replace("E", ""));
        } catch (Exception e) {
            return 0;
        }
    }
    public void setIdEmprestimo(int id) {
        this.codigoEmprestimo = "E" + String.format("%03d", id);
    }

    public int getIdUsuario() {
        try {
            return Integer.parseInt(matriculaUsuario);
        } catch (Exception e) {
            return 0;
        }
    }
    public void setIdUsuario(int id) {
        this.matriculaUsuario = String.valueOf(id);
    }

    public double calcularMulta() {
        if (dataDevolucao == null || dataPrevistaDevolucao == null) {
            return 0.0;
        }
        long diferencaMs = dataDevolucao.getTime() - dataPrevistaDevolucao.getTime();
        long diasAtraso = TimeUnit.MILLISECONDS.toDays(diferencaMs);
        if (diasAtraso > 0) {
            return diasAtraso * 2.00;
        }
        return 0.0;
    }

    public boolean estaEmAtraso() {
        if (dataDevolucao != null) {
            return false;
        }
        Date hoje = new Date();
        return hoje.after(dataPrevistaDevolucao);
    }

    public long diasEmAtraso() {
        if (!estaEmAtraso()) {
            return 0;
        }
        Date hoje = new Date();
        long diferencaMs = hoje.getTime() - dataPrevistaDevolucao.getTime();
        return TimeUnit.MILLISECONDS.toDays(diferencaMs);
    }

    public boolean registrarEmprestimo(EmprestimoModel emprestimo) {
        System.out.println("Empréstimo registrado: " + emprestimo.getCodigoEmprestimo());
        return true;
    }


    public java.util.List<EmprestimoModel> listarTodos() {
        java.util.List<EmprestimoModel> lista = new java.util.ArrayList<>();
        lista.add(this);
        return lista;
    }


    public void registrarDevolucao() {
        this.dataDevolucao = new java.util.Date();
        this.multa = calcularMulta();
        System.out.println("Devolução registrada. Multa: " + multa);
    }

}