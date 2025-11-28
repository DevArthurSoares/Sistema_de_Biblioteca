package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import Model.LivroModel;
import Service.LivroService;

public class PainelLivrosView extends JPanel {
    private LivroService livroService;
    private JTable tabelaLivros;
    private DefaultTableModel modeloTabela;
    private JTextField txtCodigo, txtTitulo, txtAutor, txtAno, txtCategoria, txtIsbn;
    private JComboBox<String> comboStatus;
    private boolean isAdmin; // NOVO: controla acesso
    private JPanel painelFormulario; // NOVO: para mostrar/ocultar

    // Construtor ANTIGO (para compatibilidade)
    public PainelLivrosView(LivroService livroService) {
        this(livroService, true); // Por padrão, assume admin
    }

    // Construtor NOVO (com controle de acesso)
    public PainelLivrosView(LivroService livroService, boolean isAdmin) {
        this.livroService = livroService;
        this.isAdmin = isAdmin;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inicializarComponentes();
        atualizarTabela();
    }

    private void inicializarComponentes() {
        // Formulário só aparece para admin
        if (isAdmin) {
            painelFormulario = criarFormulario();
            add(painelFormulario, BorderLayout.NORTH);
        } else {
            // Usuário comum vê apenas um aviso
            JPanel painelInfo = new JPanel(new FlowLayout(FlowLayout.LEFT));
            painelInfo.setBorder(BorderFactory.createTitledBorder("📚 Catálogo de Livros"));
            JLabel lblInfo = new JLabel("💡 Você pode consultar os livros disponíveis abaixo. Apenas administradores podem cadastrar livros.");
            lblInfo.setFont(new Font("Arial", Font.ITALIC, 12));
            lblInfo.setForeground(new Color(108, 117, 125));
            painelInfo.add(lblInfo);
            add(painelInfo, BorderLayout.NORTH);
        }

        criarTabela();
        JScrollPane scrollPane = new JScrollPane(tabelaLivros);
        add(scrollPane, BorderLayout.CENTER);

        // Painel de busca (disponível para todos)
        add(criarPainelBusca(), BorderLayout.SOUTH);
    }

    private JPanel criarFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("✏️ Cadastrar Livro (Administrador)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Código do Livro
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Código:"), gbc);
        gbc.gridx = 1;
        txtCodigo = new JTextField(15);
        panel.add(txtCodigo, gbc);

        // Título
        gbc.gridx = 2;
        panel.add(new JLabel("Título:"), gbc);
        gbc.gridx = 3;
        txtTitulo = new JTextField(25);
        panel.add(txtTitulo, gbc);

        // Autor
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Autor:"), gbc);
        gbc.gridx = 1;
        txtAutor = new JTextField(20);
        panel.add(txtAutor, gbc);

        // Ano
        gbc.gridx = 2;
        panel.add(new JLabel("Ano:"), gbc);
        gbc.gridx = 3;
        txtAno = new JTextField(10);
        panel.add(txtAno, gbc);

        // Categoria
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Categoria:"), gbc);
        gbc.gridx = 1;
        txtCategoria = new JTextField(15);
        panel.add(txtCategoria, gbc);

        // ISBN
        gbc.gridx = 2;
        panel.add(new JLabel("ISBN:"), gbc);
        gbc.gridx = 3;
        txtIsbn = new JTextField(20);
        panel.add(txtIsbn, gbc);

        // Status
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        comboStatus = new JComboBox<>(new String[]{"DISPONIVEL", "EMPRESTADO", "CONSULTA_LOCAL"});
        panel.add(comboStatus, gbc);

        // Botões
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JButton btnCadastrar = new JButton("✓ Cadastrar Livro");
        btnCadastrar.setBackground(new Color(40, 167, 69));
        btnCadastrar.setForeground(Color.WHITE);
        btnCadastrar.setFocusPainted(false);
        btnCadastrar.addActionListener(e -> cadastrarLivro());
        panel.add(btnCadastrar, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        JButton btnRemover = new JButton("✗ Remover Selecionado");
        btnRemover.setBackground(new Color(220, 53, 69));
        btnRemover.setForeground(Color.WHITE);
        btnRemover.setFocusPainted(false);
        btnRemover.addActionListener(e -> removerLivro());
        panel.add(btnRemover, gbc);

        return panel;
    }

    private JPanel criarPainelBusca() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("🔍 Buscar Livros"));

        JLabel lblBusca = new JLabel("Filtrar:");
        JTextField txtBusca = new JTextField(20);
        JComboBox<String> comboFiltro = new JComboBox<>(new String[]{"Todos", "Disponível", "Emprestado"});

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(new Color(0, 123, 255));
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setFocusPainted(false);

        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.setFocusPainted(false);
        btnLimpar.addActionListener(e -> {
            txtBusca.setText("");
            comboFiltro.setSelectedIndex(0);
            atualizarTabela();
        });

        btnBuscar.addActionListener(e -> {
            String termo = txtBusca.getText().toLowerCase();
            String filtro = (String) comboFiltro.getSelectedItem();
            filtrarTabela(termo, filtro);
        });

        panel.add(lblBusca);
        panel.add(txtBusca);
        panel.add(new JLabel("Status:"));
        panel.add(comboFiltro);
        panel.add(btnBuscar);
        panel.add(btnLimpar);

        return panel;
    }

    private void criarTabela() {
        String[] colunas = {"Código", "Título", "Autor", "Ano", "Categoria", "ISBN", "Status"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaLivros = new JTable(modeloTabela);
        tabelaLivros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaLivros.getTableHeader().setReorderingAllowed(false);
    }

    private void cadastrarLivro() {
        if (!isAdmin) {
            JOptionPane.showMessageDialog(this,
                    "❌ Apenas administradores podem cadastrar livros!",
                    "Acesso Negado",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String codigo = txtCodigo.getText().trim();
        String titulo = txtTitulo.getText().trim();
        String autor = txtAutor.getText().trim();
        String anoStr = txtAno.getText().trim();
        String categoria = txtCategoria.getText().trim();
        String isbn = txtIsbn.getText().trim();
        String status = (String) comboStatus.getSelectedItem();

        if (codigo.isEmpty() || titulo.isEmpty() || autor.isEmpty() || anoStr.isEmpty() || categoria.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha todos os campos obrigatórios:\n• Código\n• Título\n• Autor\n• Ano\n• Categoria",
                    "⚠ Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int ano = Integer.parseInt(anoStr);

            if (ano < 1000 || ano > 2100) {
                JOptionPane.showMessageDialog(this,
                        "Ano deve estar entre 1000 e 2100!",
                        "⚠ Erro",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            LivroModel livroModel = new LivroModel(codigo, titulo, autor, ano, categoria, isbn, status);
            this.livroService.adicionar(livroModel);

            atualizarTabela();
            limparCampos();
            JOptionPane.showMessageDialog(this,
                    "✓ Livro cadastrado com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ano inválido! Digite apenas números.",
                    "⚠ Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerLivro() {
        if (!isAdmin) {
            JOptionPane.showMessageDialog(this,
                    "❌ Apenas administradores podem remover livros!",
                    "Acesso Negado",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int linha = tabelaLivros.getSelectedRow();
        if (linha != -1) {
            String codigo = (String) modeloTabela.getValueAt(linha, 0);
            String titulo = (String) modeloTabela.getValueAt(linha, 1);

            int resp = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente remover o livro:\n" + titulo + " (" + codigo + ")?",
                    "⚠ Confirmar Remoção",
                    JOptionPane.YES_NO_OPTION);

            if (resp == JOptionPane.YES_OPTION) {
                livroService.remover(codigo);
                atualizarTabela();
                JOptionPane.showMessageDialog(this, "✓ Livro removido!");
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Selecione um livro na tabela!",
                    "⚠ Aviso",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public void atualizarTabela() {
        modeloTabela.setRowCount(0);
        for (LivroModel l : livroService.listarTodos()) {
            modeloTabela.addRow(new Object[]{
                    l.getCodigoLivro(),
                    l.getTitulo(),
                    l.getAutor(),
                    l.getAnoPublicacao(),
                    l.getCategoria(),
                    l.getIsbn(),
                    l.getStatusLivro()
            });
        }
    }

    private void filtrarTabela(String termo, String filtroStatus) {
        modeloTabela.setRowCount(0);
        for (LivroModel l : livroService.listarTodos()) {
            boolean matchTermo = termo.isEmpty() ||
                    l.getTitulo().toLowerCase().contains(termo) ||
                    l.getAutor().toLowerCase().contains(termo) ||
                    l.getCategoria().toLowerCase().contains(termo);

            boolean matchStatus = filtroStatus.equals("Todos") ||
                    (filtroStatus.equals("Disponível") && "DISPONIVEL".equals(l.getStatusLivro())) ||
                    (filtroStatus.equals("Emprestado") && "EMPRESTADO".equals(l.getStatusLivro()));

            if (matchTermo && matchStatus) {
                modeloTabela.addRow(new Object[]{
                        l.getCodigoLivro(),
                        l.getTitulo(),
                        l.getAutor(),
                        l.getAnoPublicacao(),
                        l.getCategoria(),
                        l.getIsbn(),
                        l.getStatusLivro()
                });
            }
        }
    }

    private void limparCampos() {
        if (isAdmin) {
            txtCodigo.setText("");
            txtTitulo.setText("");
            txtAutor.setText("");
            txtAno.setText("");
            txtCategoria.setText("");
            txtIsbn.setText("");
            comboStatus.setSelectedIndex(0);
        }
    }
}