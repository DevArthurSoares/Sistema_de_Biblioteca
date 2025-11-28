package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import Service.UsuarioService;
import Model.usuarioModel;

public class PainelUsuarioView extends JPanel {
    private UsuarioService usuarioService;
    private JTable tabelaUsuarios;
    private DefaultTableModel modeloTabela;
    private JTextField txtNome, txtCpf, txtEmail, txtTelefone, txtEndereco, txtMatricula, txtSenha;
    private JComboBox<String> comboStatus;

    public PainelUsuarioView(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inicializarComponentes();
        atualizarTabela();
    }

    private void inicializarComponentes() {
        JPanel formPanel = criarFormulario();
        add(formPanel, BorderLayout.NORTH);

        criarTabela();
        JScrollPane scrollPane = new JScrollPane(tabelaUsuarios);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel criarFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Cadastrar Usuário"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Matrícula
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Matrícula:"), gbc);
        gbc.gridx = 1;
        txtMatricula = new JTextField(15);
        panel.add(txtMatricula, gbc);

        // Nome
        gbc.gridx = 2;
        panel.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 3;
        txtNome = new JTextField(20);
        panel.add(txtNome, gbc);

        // CPF
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("CPF:"), gbc);
        gbc.gridx = 1;
        txtCpf = new JTextField(15);
        panel.add(txtCpf, gbc);

        // Email
        gbc.gridx = 2;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3;
        txtEmail = new JTextField(20);
        panel.add(txtEmail, gbc);

        // Telefone
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Telefone:"), gbc);
        gbc.gridx = 1;
        txtTelefone = new JTextField(15);
        panel.add(txtTelefone, gbc);

        // Senha
        gbc.gridx = 2;
        panel.add(new JLabel("Senha:"), gbc);
        gbc.gridx = 3;
        txtSenha = new JTextField(15);
        panel.add(txtSenha, gbc);

        // Endereço
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Endereço:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        txtEndereco = new JTextField(40);
        panel.add(txtEndereco, gbc);

        // Status Acadêmico
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Status Acadêmico:"), gbc);
        gbc.gridx = 1;
        comboStatus = new JComboBox<>(new String[]{"ATIVO", "INATIVO", "FORMADO", "TRANCADO"});
        panel.add(comboStatus, gbc);

        // Botões
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        JButton btnCadastrar = new JButton("✓ Cadastrar Usuário");
        btnCadastrar.setBackground(new Color(40, 167, 69));
        btnCadastrar.setForeground(Color.WHITE);
        btnCadastrar.setFocusPainted(false);
        btnCadastrar.addActionListener(e -> cadastrarUsuario());
        panel.add(btnCadastrar, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        JButton btnRemover = new JButton("✗ Remover Selecionado");
        btnRemover.setBackground(new Color(220, 53, 69));
        btnRemover.setForeground(Color.WHITE);
        btnRemover.setFocusPainted(false);
        btnRemover.addActionListener(e -> removerUsuario());
        panel.add(btnRemover, gbc);

        return panel;
    }

    private void criarTabela() {
        String[] colunas = {"Matrícula", "Nome", "CPF", "Email", "Telefone", "Endereço", "Status"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaUsuarios = new JTable(modeloTabela);
        tabelaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaUsuarios.getTableHeader().setReorderingAllowed(false);
    }

    private void cadastrarUsuario() {
        String matricula = txtMatricula.getText().trim();
        String nome = txtNome.getText().trim();
        String cpf = txtCpf.getText().trim();
        String email = txtEmail.getText().trim();
        String telefone = txtTelefone.getText().trim();
        String endereco = txtEndereco.getText().trim();
        String senha = txtSenha.getText().trim();
        String status = (String) comboStatus.getSelectedItem();

        if (matricula.isEmpty() || nome.isEmpty() || cpf.isEmpty() || email.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha os campos obrigatórios:\n• Matrícula\n• Nome\n• CPF\n• Email\n• Senha",
                    "⚠ Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // CORRIGIDO: criar usuário com construtor completo
        usuarioModel user = new usuarioModel(matricula, nome, cpf, endereco, email, senha, telefone, status, "USUARIO");
        usuarioService.adicionar(user);

        atualizarTabela();
        limparCampos();
        JOptionPane.showMessageDialog(this,
                "✓ Usuário cadastrado com sucesso!",
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void removerUsuario() {
        int linha = tabelaUsuarios.getSelectedRow();
        if (linha != -1) {
            String matricula = (String) modeloTabela.getValueAt(linha, 0);
            String nome = (String) modeloTabela.getValueAt(linha, 1);

            int resp = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente remover o usuário:\n" + nome + " (Matrícula: " + matricula + ")?",
                    "⚠ Confirmar Remoção",
                    JOptionPane.YES_NO_OPTION);

            if (resp == JOptionPane.YES_OPTION) {
                // CORRIGIDO: remover por matrícula (String)
                usuarioService.remover(matricula);
                atualizarTabela();
                JOptionPane.showMessageDialog(this, "✓ Usuário removido!");
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Selecione um usuário na tabela!",
                    "⚠ Aviso",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public void atualizarTabela() {
        modeloTabela.setRowCount(0);
        for (usuarioModel u : usuarioService.listarTodos()) {
            modeloTabela.addRow(new Object[]{
                    u.getMatricula(),
                    u.getNome(),
                    u.getCpf(),
                    u.getEmail(),
                    u.getTelefone(),
                    u.getEndereco(),
                    u.getStatusAcademico()
            });
        }
    }

    private void limparCampos() {
        txtMatricula.setText("");
        txtNome.setText("");
        txtCpf.setText("");
        txtEmail.setText("");
        txtTelefone.setText("");
        txtEndereco.setText("");
        txtSenha.setText("");
        comboStatus.setSelectedIndex(0);
    }
}