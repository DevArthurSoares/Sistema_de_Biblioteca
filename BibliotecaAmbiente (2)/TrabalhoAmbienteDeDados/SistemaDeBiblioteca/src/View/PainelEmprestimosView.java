package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;
import Model.EmprestimoModel;
import Service.EmprestimoService;
import Service.LivroService;
import Service.UsuarioService;

public class PainelEmprestimosView extends JPanel {
    private EmprestimoService emprestimoService;
    private UsuarioService usuarioService;
    private LivroService livroService;
    private JTable tabelaEmprestimos;
    private DefaultTableModel modeloTabela;
    private JTextField txtMatriculaUsuario, txtCodigoLivro;
    private JSpinner spinnerDataRetirada;
    private JSpinner spinnerDataDevolucao;
    private JLabel lblDataPrevista;
    private JLabel lblMultaCalculada;

    private boolean isAdmin;
    private String matriculaUsuarioLogado;

    // Construtor ANTIGO (para compatibilidade)
    public PainelEmprestimosView(EmprestimoService emprestimoService, UsuarioService usuarioService,
                                 LivroService livroService) {
        this(emprestimoService, usuarioService, livroService, true, null);
    }

    // Construtor NOVO (com controle de acesso)
    public PainelEmprestimosView(EmprestimoService emprestimoService, UsuarioService usuarioService,
                                 LivroService livroService, boolean isAdmin, String matriculaUsuarioLogado) {
        this.emprestimoService = emprestimoService;
        this.usuarioService = usuarioService;
        this.livroService = livroService;
        this.isAdmin = isAdmin;
        this.matriculaUsuarioLogado = matriculaUsuarioLogado;

        emprestimoService.setLivroObj(livroService);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inicializarComponentes();
        atualizarTabela();
    }

    private void inicializarComponentes() {
        if (isAdmin) {
            JPanel formPanel = criarFormulario();
            add(formPanel, BorderLayout.NORTH);
        } else {
            JPanel painelInfo = new JPanel(new BorderLayout());
            painelInfo.setBorder(BorderFactory.createTitledBorder("📖 Meus Empréstimos"));

            JLabel lblInfo = new JLabel("<html><center>" +
                    "💡 Aqui você pode ver seus empréstimos de livros.<br>" +
                    "Para emprestar um livro, procure um administrador na biblioteca." +
                    "</center></html>");
            lblInfo.setFont(new Font("Arial", Font.ITALIC, 12));
            lblInfo.setForeground(new Color(108, 117, 125));
            lblInfo.setHorizontalAlignment(SwingConstants.CENTER);
            painelInfo.add(lblInfo, BorderLayout.CENTER);

            add(painelInfo, BorderLayout.NORTH);
        }

        criarTabela();
        JScrollPane scrollPane = new JScrollPane(tabelaEmprestimos);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel criarFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Gerenciar Emprestimos (Administrador)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel lblTituloRegistro = new JLabel("REGISTRAR EMPRESTIMO");
        lblTituloRegistro.setFont(new Font("Arial", Font.BOLD, 14));
        lblTituloRegistro.setForeground(new Color(52, 58, 64));
        panel.add(lblTituloRegistro, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Matrícula Usuario:"), gbc);

        gbc.gridx = 1;
        txtMatriculaUsuario = new JTextField(15);
        panel.add(txtMatriculaUsuario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Codigo Livro:"), gbc);

        gbc.gridx = 1;
        txtCodigoLivro = new JTextField(15);
        panel.add(txtCodigoLivro, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Data Retirada:"), gbc);

        gbc.gridx = 1;
        SpinnerDateModel modelRetirada = new SpinnerDateModel();
        spinnerDataRetirada = new JSpinner(modelRetirada);
        JSpinner.DateEditor editorRetirada = new JSpinner.DateEditor(spinnerDataRetirada, "dd/MM/yyyy");
        spinnerDataRetirada.setEditor(editorRetirada);
        spinnerDataRetirada.addChangeListener(e -> calcularDataPrevista());
        panel.add(spinnerDataRetirada, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Data Prevista:"), gbc);

        gbc.gridx = 1;
        lblDataPrevista = new JLabel("---");
        lblDataPrevista.setFont(new Font("Arial", Font.BOLD, 12));
        lblDataPrevista.setForeground(new Color(0, 123, 255));
        panel.add(lblDataPrevista, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        JButton btnRegistrar = new JButton("Registrar Emprestimo");
        btnRegistrar.setBackground(new Color(40, 167, 69));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("Arial", Font.BOLD, 13));
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegistrar.addActionListener(e -> registrarEmprestimo());
        panel.add(btnRegistrar, gbc);

        gbc.gridy = 6;
        JSeparator sep = new JSeparator();
        panel.add(sep, gbc);

        gbc.gridy = 7;
        JLabel lblTituloDevolucao = new JLabel("REGISTRAR DEVOLUCAO");
        lblTituloDevolucao.setFont(new Font("Arial", Font.BOLD, 14));
        lblTituloDevolucao.setForeground(new Color(52, 58, 64));
        panel.add(lblTituloDevolucao, gbc);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Data Devolucao:"), gbc);

        gbc.gridx = 1;
        SpinnerDateModel modelDevolucao = new SpinnerDateModel();
        spinnerDataDevolucao = new JSpinner(modelDevolucao);
        JSpinner.DateEditor editorDevolucao = new JSpinner.DateEditor(spinnerDataDevolucao, "dd/MM/yyyy");
        spinnerDataDevolucao.setEditor(editorDevolucao);
        spinnerDataDevolucao.addChangeListener(e -> calcularMultaPrevia());
        panel.add(spinnerDataDevolucao, gbc);

        gbc.gridx = 0;
        gbc.gridy = 9;
        panel.add(new JLabel("Multa Calculada:"), gbc);

        gbc.gridx = 1;
        lblMultaCalculada = new JLabel("R$ 0,00");
        lblMultaCalculada.setFont(new Font("Arial", Font.BOLD, 12));
        lblMultaCalculada.setForeground(new Color(220, 53, 69));
        panel.add(lblMultaCalculada, gbc);

        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        JButton btnDevolver = new JButton("Registrar Devolucao");
        btnDevolver.setBackground(new Color(23, 162, 184));
        btnDevolver.setForeground(Color.WHITE);
        btnDevolver.setFont(new Font("Arial", Font.BOLD, 13));
        btnDevolver.setFocusPainted(false);
        btnDevolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDevolver.addActionListener(e -> registrarDevolucao());
        panel.add(btnDevolver, gbc);

        calcularDataPrevista();
        return panel;
    }

    private void calcularDataPrevista() {
        if (isAdmin && spinnerDataRetirada != null) {
            Date dataRetirada = (Date) spinnerDataRetirada.getValue();
            Calendar cal = Calendar.getInstance();
            cal.setTime(dataRetirada);
            cal.add(Calendar.DAY_OF_MONTH, 7);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            lblDataPrevista.setText(sdf.format(cal.getTime()));
        }
    }

    private void calcularMultaPrevia() {
        if (!isAdmin) return;

        int linha = tabelaEmprestimos.getSelectedRow();
        if (linha == -1) {
            lblMultaCalculada.setText("Selecione um emprestimo");
            lblMultaCalculada.setForeground(Color.GRAY);
            return;
        }

        String codigoEmprestimo = (String) modeloTabela.getValueAt(linha, 0);
        EmprestimoModel emp = emprestimoService.buscarPorCodigo(codigoEmprestimo);

        if (emp == null || emp.getDataDevolucao() != null) {
            lblMultaCalculada.setText("R$ 0,00");
            lblMultaCalculada.setForeground(Color.GRAY);
            return;
        }

        Date dataDevolucao = (Date) spinnerDataDevolucao.getValue();
        Date dataPrevista = emp.getDataPrevistaDevolucao();

        if (dataPrevista == null) {
            lblMultaCalculada.setText("R$ 0,00");
            return;
        }

        long diff = dataDevolucao.getTime() - dataPrevista.getTime();
        long diasAtraso = diff / (1000 * 60 * 60 * 24);

        if (diasAtraso > 0) {
            double multa = diasAtraso * 2.00;
            lblMultaCalculada.setText(String.format("R$ %.2f (%d dias)", multa, diasAtraso));
            lblMultaCalculada.setForeground(new Color(220, 53, 69));
        } else {
            lblMultaCalculada.setText("R$ 0,00 (Sem atraso)");
            lblMultaCalculada.setForeground(new Color(40, 167, 69));
        }
    }

    private void criarTabela() {
        String[] colunas = {
                "Código", "Matrícula", "Codigo Livro",
                "Data Retirada", "Data Prevista",
                "Data Devolucao", "Dias Atraso", "Multa (R$)", "Status"
        };
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaEmprestimos = new JTable(modeloTabela);
        tabelaEmprestimos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaEmprestimos.getTableHeader().setReorderingAllowed(false);

        tabelaEmprestimos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && isAdmin) {
                calcularMultaPrevia();
            }
        });
    }

    private void registrarEmprestimo() {
        if (!isAdmin) {
            JOptionPane.showMessageDialog(this,
                    "❌ Apenas administradores podem registrar empréstimos!",
                    "Acesso Negado",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String matriculaUsuario = txtMatriculaUsuario.getText().trim();
        String codigoLivro = txtCodigoLivro.getText().trim();

        if (matriculaUsuario.isEmpty() || codigoLivro.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha Matrícula do Usuario e Codigo do Livro!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Date dataRetirada = (Date) spinnerDataRetirada.getValue();

        EmprestimoModel emprestimoModel = new EmprestimoModel("", matriculaUsuario, codigoLivro, dataRetirada);
        this.emprestimoService.adicionar(emprestimoModel);

        atualizarTabela();
        limparCampos();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        JOptionPane.showMessageDialog(this,
                String.format(
                        "Emprestimo registrado com sucesso!\n\n" +
                                "Data de Retirada: %s\n" +
                                "Data Prevista de Devolucao: %s\n" +
                                "Prazo: 7 dias",
                        sdf.format(emprestimoModel.getDataRetirada()),
                        sdf.format(emprestimoModel.getDataPrevistaDevolucao())
                ),
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void registrarDevolucao() {
        if (!isAdmin) {
            JOptionPane.showMessageDialog(this,
                    "❌ Apenas administradores podem registrar devoluções!",
                    "Acesso Negado",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int linha = tabelaEmprestimos.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um emprestimo na tabela para registrar a devolucao!",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String codigoEmprestimo = (String) modeloTabela.getValueAt(linha, 0);
        EmprestimoModel emprestimoModel = this.emprestimoService.buscarPorCodigo(codigoEmprestimo);

        if (emprestimoModel == null) {
            JOptionPane.showMessageDialog(this,
                    "Emprestimo nao encontrado!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (emprestimoModel.getDataDevolucao() != null) {
            JOptionPane.showMessageDialog(this,
                    "Este livro ja foi devolvido!",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Date dataDevolucao = (Date) spinnerDataDevolucao.getValue();
        emprestimoModel.setDataDevolucao(dataDevolucao);

        double multaCalculada = emprestimoModel.calcularMulta();
        emprestimoModel.setMulta(multaCalculada);

        this.emprestimoService.atualizar(emprestimoModel);
        atualizarTabela();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        long diff = dataDevolucao.getTime() - emprestimoModel.getDataPrevistaDevolucao().getTime();
        long diasAtraso = diff / (1000 * 60 * 60 * 24);

        if (multaCalculada > 0) {
            JOptionPane.showMessageDialog(this,
                    String.format(
                            "Devolucao registrada!\n\n" +
                                    "Data Prevista: %s\n" +
                                    "Data Devolucao: %s\n" +
                                    "Dias de Atraso: %d\n" +
                                    "Multa: R$ %.2f\n\n" +
                                    "(R$ 2,00 por dia)",
                            sdf.format(emprestimoModel.getDataPrevistaDevolucao()),
                            sdf.format(dataDevolucao),
                            diasAtraso,
                            multaCalculada
                    ),
                    "Atencao - Multa Aplicada",
                    JOptionPane.WARNING_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(this,
                    String.format(
                            "Devolucao registrada com sucesso!\n\n" +
                                    "Data Prevista: %s\n" +
                                    "Data Devolucao: %s\n" +
                                    "Status: Dentro do prazo\n" +
                                    "Sem multas!",
                            sdf.format(emprestimoModel.getDataPrevistaDevolucao()),
                            sdf.format(dataDevolucao)
                    ),
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }

        if (lblMultaCalculada != null) {
            lblMultaCalculada.setText("R$ 0,00");
        }
    }

    public void atualizarTabela() {
        modeloTabela.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        Date hoje = new Date();

        for (EmprestimoModel e : emprestimoService.listarTodos()) {
            // FILTRO: Se não é admin, mostra apenas seus empréstimos
            if (!isAdmin && !e.getMatriculaUsuario().equals(matriculaUsuarioLogado)) {
                continue;
            }

            String dataRetirada = sdf.format(e.getDataRetirada());

            String dataPrevista = "";
            if (e.getDataPrevistaDevolucao() != null) {
                dataPrevista = sdf.format(e.getDataPrevistaDevolucao());
            }

            String dataDevolucao = e.getDataDevolucao() != null ?
                    sdf.format(e.getDataDevolucao()) : "PENDENTE";

            long diasAtraso = 0;
            if (e.getDataPrevistaDevolucao() != null) {
                if (e.getDataDevolucao() == null) {
                    long diff = hoje.getTime() - e.getDataPrevistaDevolucao().getTime();
                    diasAtraso = diff / (1000 * 60 * 60 * 24);
                    if (diasAtraso < 0) diasAtraso = 0;
                } else {
                    long diff = e.getDataDevolucao().getTime() - e.getDataPrevistaDevolucao().getTime();
                    diasAtraso = diff / (1000 * 60 * 60 * 24);
                    if (diasAtraso < 0) diasAtraso = 0;
                }
            }

            double multaAtual = e.getMulta();
            if (e.getDataDevolucao() == null && diasAtraso > 0) {
                multaAtual = diasAtraso * 2.00;
            }

            String multa = String.format("%.2f", multaAtual);
            String status = e.getDataDevolucao() != null ?
                    "DEVOLVIDO" :
                    (e.estaEmAtraso() ? "ATRASADO" : "EM DIA");

            modeloTabela.addRow(new Object[]{
                    e.getCodigoEmprestimo(),
                    e.getMatriculaUsuario(),
                    e.getCodigoLivro(),
                    dataRetirada,
                    dataPrevista,
                    dataDevolucao,
                    diasAtraso,
                    multa,
                    status
            });
        }
    }

    private void limparCampos() {
        if (isAdmin) {
            txtMatriculaUsuario.setText("");
            txtCodigoLivro.setText("");
            spinnerDataRetirada.setValue(new Date());
            spinnerDataDevolucao.setValue(new Date());
            lblDataPrevista.setText("---");
            lblMultaCalculada.setText("R$ 0,00");
            calcularDataPrevista();
        }
    }
}