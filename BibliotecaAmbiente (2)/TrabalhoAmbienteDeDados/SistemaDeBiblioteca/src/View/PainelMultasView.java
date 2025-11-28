package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import Model.*;
import Service.*;

public class PainelMultasView extends JPanel {
    private EmprestimoService emprestimoService;
    private UsuarioService usuarioService;
    private LivroService livroService;
    private JTable tabelaMultas;
    private DefaultTableModel modeloTabela;
    private JLabel lblTotalMultas;
    private JLabel lblMultasPendentes;

    private boolean isAdmin;
    private String matriculaUsuarioLogado;

    public PainelMultasView(EmprestimoService emprestimoService, UsuarioService usuarioService,
                            LivroService livroService, boolean isAdmin, String matriculaUsuarioLogado) {
        this.emprestimoService = emprestimoService;
        this.usuarioService = usuarioService;
        this.livroService = livroService;
        this.isAdmin = isAdmin;
        this.matriculaUsuarioLogado = matriculaUsuarioLogado;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel painelEstatisticas = criarPainelEstatisticas();
        add(painelEstatisticas, BorderLayout.NORTH);

        criarTabela();
        JScrollPane scrollPane = new JScrollPane(tabelaMultas);
        add(scrollPane, BorderLayout.CENTER);

        JPanel painelBotoes = criarPainelBotoes();
        add(painelBotoes, BorderLayout.SOUTH);

        atualizarTabela();
    }

    private JPanel criarPainelEstatisticas() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));
        String titulo = isAdmin ? "💰 Estatísticas de Multas - Geral" : "💰 Minhas Multas";
        panel.setBorder(BorderFactory.createTitledBorder(titulo));

        lblTotalMultas = new JLabel("Total em Multas: R$ 0,00", SwingConstants.CENTER);
        lblTotalMultas.setFont(new Font("Arial", Font.BOLD, 14));
        lblTotalMultas.setForeground(new Color(220, 53, 69));

        lblMultasPendentes = new JLabel("Multas Pendentes: 0", SwingConstants.CENTER);
        lblMultasPendentes.setFont(new Font("Arial", Font.BOLD, 14));
        lblMultasPendentes.setForeground(new Color(255, 193, 7));

        JLabel lblInfo = new JLabel("💵 Valor: R$ 2,00/dia", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 12));

        panel.add(lblTotalMultas);
        panel.add(lblMultasPendentes);
        panel.add(lblInfo);

        return panel;
    }

    private void criarTabela() {
        String[] colunas = {
                "ID Emp.", "Matrícula", "Nome Usuário", "Código Livro", "Título Livro",
                "Data Prevista", "Data Devolução", "Dias Atraso", "Multa (R$)", "Status"
        };

        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaMultas = new JTable(modeloTabela);
        tabelaMultas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaMultas.getTableHeader().setReorderingAllowed(false);
    }

    private JPanel criarPainelBotoes() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnAtualizar = new JButton("🔄 Atualizar");
        btnAtualizar.setBackground(new Color(23, 162, 184));
        btnAtualizar.setForeground(Color.WHITE);
        btnAtualizar.setFocusPainted(false);
        btnAtualizar.addActionListener(e -> atualizarTabela());
        panel.add(btnAtualizar);

        // Botões exclusivos do admin
        if (isAdmin) {
            JButton btnMarcarPaga = new JButton("✓ Marcar como Paga");
            btnMarcarPaga.setBackground(new Color(40, 167, 69));
            btnMarcarPaga.setForeground(Color.WHITE);
            btnMarcarPaga.setFocusPainted(false);
            btnMarcarPaga.addActionListener(e -> marcarMultaPaga());
            panel.add(btnMarcarPaga);

            JButton btnMultasPorUsuario = new JButton("👥 Multas por Usuário");
            btnMultasPorUsuario.setBackground(new Color(255, 193, 7));
            btnMultasPorUsuario.setForeground(Color.BLACK);
            btnMultasPorUsuario.setFocusPainted(false);
            btnMultasPorUsuario.addActionListener(e -> exibirMultasPorUsuario());
            panel.add(btnMultasPorUsuario);
        }

        JButton btnRelatorio = new JButton("📄 Gerar Relatório");
        btnRelatorio.setBackground(new Color(108, 117, 125));
        btnRelatorio.setForeground(Color.WHITE);
        btnRelatorio.setFocusPainted(false);
        btnRelatorio.addActionListener(e -> gerarRelatorio());
        panel.add(btnRelatorio);

        return panel;
    }

    public void atualizarTabela() {
        modeloTabela.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        double totalMultas = 0.0;
        int multasPendentes = 0;

        for (EmprestimoModel emp : emprestimoService.listarTodos()) {
            // FILTRO: Se não é admin, mostra apenas suas multas
            if (!isAdmin && !emp.getMatriculaUsuario().equals(matriculaUsuarioLogado)) {
                continue;
            }

            if (emp.getMulta() > 0 || emp.estaEmAtraso()) {
                usuarioModel user = usuarioService.buscarPorMatricula(emp.getMatriculaUsuario());
                LivroModel livroModel = this.livroService.buscarPorCodigo(emp.getCodigoLivro());

                String nomeUsuario = user != null ? user.getNome() : "Desconhecido";
                String tituloLivro = livroModel != null ? livroModel.getTitulo() : "Desconhecido";

                String dataPrevista = emp.getDataPrevistaDevolucao() != null ?
                        sdf.format(emp.getDataPrevistaDevolucao()) : "";

                String dataDevolucao = emp.getDataDevolucao() != null ?
                        sdf.format(emp.getDataDevolucao()) : "NÃO DEVOLVIDO";

                long diasAtraso = emp.diasEmAtraso();
                if (emp.getDataDevolucao() != null && emp.getMulta() > 0) {
                    long diff = emp.getDataDevolucao().getTime() -
                            emp.getDataPrevistaDevolucao().getTime();
                    diasAtraso = diff > 0 ? diff / (1000 * 60 * 60 * 24) : 0;
                }

                String status = emp.isMultaPaga() ? "✓ PAGA" : "✗ PENDENTE";

                modeloTabela.addRow(new Object[]{
                        emp.getCodigoEmprestimo(),
                        emp.getMatriculaUsuario(),
                        nomeUsuario,
                        emp.getCodigoLivro(),
                        tituloLivro,
                        dataPrevista,
                        dataDevolucao,
                        diasAtraso,
                        String.format("%.2f", emp.getMulta()),
                        status
                });

                totalMultas += emp.getMulta();
                if (!emp.isMultaPaga()) {
                    multasPendentes++;
                }
            }
        }

        lblTotalMultas.setText(String.format("Total em Multas: R$ %.2f", totalMultas));
        lblMultasPendentes.setText("Multas Pendentes: " + multasPendentes);
    }

    private void marcarMultaPaga() {
        if (!isAdmin) {
            JOptionPane.showMessageDialog(this,
                    "❌ Apenas administradores podem marcar multas como pagas!",
                    "Acesso Negado",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int linha = tabelaMultas.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma multa na tabela!",
                    "⚠ Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String codigoEmprestimo = (String) modeloTabela.getValueAt(linha, 0);
        EmprestimoModel emprestimoModel = this.emprestimoService.buscarPorCodigo(codigoEmprestimo);

        if (emprestimoModel == null) {
            JOptionPane.showMessageDialog(this,
                    "Empréstimo não encontrado!",
                    "⚠ Erro",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (emprestimoModel.isMultaPaga()) {
            JOptionPane.showMessageDialog(this,
                    "Esta multa já foi paga!",
                    "ℹ Aviso",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int resp = JOptionPane.showConfirmDialog(
                this,
                String.format("Confirmar pagamento de R$ %.2f?", emprestimoModel.getMulta()),
                "💰 Confirmar Pagamento",
                JOptionPane.YES_NO_OPTION
        );

        if (resp == JOptionPane.YES_OPTION) {
            emprestimoModel.setMultaPaga(true);
            this.emprestimoService.atualizar(emprestimoModel);
            atualizarTabela();
            JOptionPane.showMessageDialog(this,
                    "✓ Multa marcada como paga com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void gerarRelatorio() {
        StringBuilder relatorio = new StringBuilder();
        relatorio.append("╔═══════════════════════════════════════╗\n");

        if (isAdmin) {
            relatorio.append("║   RELATÓRIO DE MULTAS - BIBLIOTECA     ║\n");
        } else {
            relatorio.append("║      MEU RELATÓRIO DE MULTAS           ║\n");
        }

        relatorio.append("╚═══════════════════════════════════════╝\n\n");

        double totalGeral = 0.0;
        int totalPendentes = 0;
        int totalPagas = 0;

        for (EmprestimoModel emp : emprestimoService.listarTodos()) {
            // FILTRO: Se não é admin, mostra apenas suas multas
            if (!isAdmin && !emp.getMatriculaUsuario().equals(matriculaUsuarioLogado)) {
                continue;
            }

            if (emp.getMulta() > 0) {
                usuarioModel user = usuarioService.buscarPorMatricula(emp.getMatriculaUsuario());
                String nomeUsuario = user != null ? user.getNome() : "Desconhecido";

                relatorio.append(String.format("Usuário: %s (Matrícula: %s)\n",
                        nomeUsuario, emp.getMatriculaUsuario()));
                relatorio.append(String.format("Empréstimo: %s\n", emp.getCodigoEmprestimo()));
                relatorio.append(String.format("Código Livro: %s\n", emp.getCodigoLivro()));
                relatorio.append(String.format("Multa: R$ %.2f\n", emp.getMulta()));
                relatorio.append(String.format("Status: %s\n", emp.isMultaPaga() ? "✓ PAGA" : "✗ PENDENTE"));
                relatorio.append("───────────────────────────────────────\n");

                totalGeral += emp.getMulta();
                if (emp.isMultaPaga()) {
                    totalPagas++;
                } else {
                    totalPendentes++;
                }
            }
        }

        relatorio.append("\n╔═══════════════════════════════════════╗\n");
        relatorio.append(String.format("║ TOTAL EM MULTAS: R$ %-18.2f║\n", totalGeral));
        relatorio.append(String.format("║ Multas Pagas: %-24d║\n", totalPagas));
        relatorio.append(String.format("║ Multas Pendentes: %-20d║\n", totalPendentes));
        relatorio.append("╚═══════════════════════════════════════╝\n");

        JTextArea textArea = new JTextArea(relatorio.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "📄 Relatório de Multas",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void exibirMultasPorUsuario() {
        if (!isAdmin) {
            JOptionPane.showMessageDialog(this,
                    "❌ Apenas administradores podem ver este relatório!",
                    "Acesso Negado",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFrame frame = new JFrame("👥 Multas por Usuário");
        frame.setSize(700, 400);
        frame.setLocationRelativeTo(this);

        String[] colunas = {
                "Matrícula", "Nome", "Total Multas (R$)", "Pendentes", "Pagas"
        };
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0);
        JTable tabela = new JTable(modelo);

        for (usuarioModel user : usuarioService.listarTodos()) {
            double totalMultas = 0.0;
            int pendentes = 0;
            int pagas = 0;

            for (EmprestimoModel emp : emprestimoService.listarTodos()) {
                if (emp.getMatriculaUsuario().equals(user.getMatricula()) && emp.getMulta() > 0) {
                    totalMultas += emp.getMulta();
                    if (emp.isMultaPaga()) {
                        pagas++;
                    } else {
                        pendentes++;
                    }
                }
            }

            if (totalMultas > 0) {
                modelo.addRow(new Object[]{
                        user.getMatricula(),
                        user.getNome(),
                        String.format("%.2f", totalMultas),
                        pendentes,
                        pagas
                });
            }
        }

        frame.add(new JScrollPane(tabela));
        frame.setVisible(true);
    }
}