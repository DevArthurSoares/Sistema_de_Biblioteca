package View;

import javax.swing.*;
import java.awt.*;

import Model.AdministradorModel;
import Service.AdministratorService;
import Service.UsuarioService;
import Model.usuarioModel;

public class TelaLoginView extends JFrame {
    private AdministratorService administradorService;
    private UsuarioService usuarioService;
    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JComboBox<String> comboTipo;

    public TelaLoginView() {
        administradorService = new AdministratorService();
        usuarioService = new UsuarioService();

        setTitle("Login - Sistema de Biblioteca");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        criarComponentes();
    }

    private void criarComponentes() {
        JPanel painelCentral = new JPanel(new GridBagLayout());
        painelCentral.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        painelCentral.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitulo = new JLabel("Sistema de Biblioteca", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(52, 58, 64));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        painelCentral.add(lblTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel lblTipo = new JLabel("Tipo:");
        lblTipo.setFont(new Font("Arial", Font.PLAIN, 13));
        painelCentral.add(lblTipo, gbc);

        gbc.gridx = 1;
        comboTipo = new JComboBox<>(new String[]{"Administrador", "Usuario"});
        comboTipo.setFont(new Font("Arial", Font.PLAIN, 13));
        painelCentral.add(comboTipo, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setFont(new Font("Arial", Font.PLAIN, 13));
        painelCentral.add(lblUsuario, gbc);

        gbc.gridx = 1;
        txtUsuario = new JTextField(15);
        txtUsuario.setFont(new Font("Arial", Font.PLAIN, 13));
        painelCentral.add(txtUsuario, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setFont(new Font("Arial", Font.PLAIN, 13));
        painelCentral.add(lblSenha, gbc);

        gbc.gridx = 1;
        txtSenha = new JPasswordField(15);
        txtSenha.setFont(new Font("Arial", Font.PLAIN, 13));
        painelCentral.add(txtSenha, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.setFont(new Font("Arial", Font.BOLD, 14));
        btnEntrar.setBackground(new Color(0, 123, 255));
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setFocusPainted(false);
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEntrar.addActionListener(e -> realizarLogin());
        painelCentral.add(btnEntrar, gbc);

        gbc.gridy = 5;
        JButton btnCadastrarUsuario = new JButton("Cadastrar Novo Usuario");
        btnCadastrarUsuario.setFont(new Font("Arial", Font.PLAIN, 12));
        btnCadastrarUsuario.setBackground(new Color(40, 167, 69));
        btnCadastrarUsuario.setForeground(Color.WHITE);
        btnCadastrarUsuario.setFocusPainted(false);
        btnCadastrarUsuario.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCadastrarUsuario.addActionListener(e -> abrirCadastroUsuario());
        painelCentral.add(btnCadastrarUsuario, gbc);

        JLabel lblInfo = new JLabel("<html><center><b>Login Admin:</b><br>Usuario: 2023002 | Senha: 1234</center></html>");
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 11));
        lblInfo.setHorizontalAlignment(SwingConstants.CENTER);
        lblInfo.setForeground(new Color(108, 117, 125));
        gbc.gridy = 6;
        painelCentral.add(lblInfo, gbc);

        add(painelCentral, BorderLayout.CENTER);

        txtSenha.addActionListener(e -> realizarLogin());
    }

    private void abrirCadastroUsuario() {
        JDialog dialogCadastro = new JDialog(this, "Cadastrar Usuario", true);
        dialogCadastro.setSize(500, 500);
        dialogCadastro.setLocationRelativeTo(this);
        dialogCadastro.setLayout(new BorderLayout(10, 10));

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtMatricula = new JTextField(20);
        JTextField txtNome = new JTextField(20);
        JTextField txtCpf = new JTextField(20);
        JTextField txtEmail = new JTextField(20);
        JTextField txtTelefone = new JTextField(20);
        JTextField txtEndereco = new JTextField(20);
        JTextField txtSenhaUsuario = new JTextField(20);
        JComboBox<String> comboStatus = new JComboBox<>(new String[]{"ATIVO", "INATIVO", "FORMADO", "TRANCADO"});

        gbc.gridx = 0;
        gbc.gridy = 0;
        painelForm.add(new JLabel("Matricula:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtMatricula, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        painelForm.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtNome, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        painelForm.add(new JLabel("CPF:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtCpf, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        painelForm.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtEmail, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        painelForm.add(new JLabel("Telefone:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtTelefone, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        painelForm.add(new JLabel("Endereco:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtEndereco, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        painelForm.add(new JLabel("Senha:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtSenhaUsuario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        painelForm.add(new JLabel("Status Academico:"), gbc);
        gbc.gridx = 1;
        painelForm.add(comboStatus, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.setBackground(new Color(40, 167, 69));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFocusPainted(false);
        btnSalvar.addActionListener(e -> {
            String matricula = txtMatricula.getText().trim();
            String nome = txtNome.getText().trim();
            String cpf = txtCpf.getText().trim();
            String email = txtEmail.getText().trim();
            String telefone = txtTelefone.getText().trim();
            String endereco = txtEndereco.getText().trim();
            String senhaUsuario = txtSenhaUsuario.getText().trim();
            String status = (String) comboStatus.getSelectedItem();

            if (matricula.isEmpty() || nome.isEmpty() || cpf.isEmpty() || email.isEmpty() || senhaUsuario.isEmpty()) {
                JOptionPane.showMessageDialog(dialogCadastro,
                        "Preencha os campos obrigatórios:\n• Matrícula\n• Nome\n• CPF\n• Email\n• Senha",
                        "Erro",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // CORRIGIDO: Criar usuarioModel e adicionar via service
            usuarioModel novoUsuario = new usuarioModel(matricula, nome, cpf, endereco, email, senhaUsuario, telefone, status, "USUARIO");
            usuarioService.adicionar(novoUsuario);

            JOptionPane.showMessageDialog(dialogCadastro,
                    "Usuario cadastrado com sucesso!\nMatricula: " + matricula + "\nSenha: " + senhaUsuario,
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
            dialogCadastro.dispose();
        });

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBackground(new Color(220, 53, 69));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(e -> dialogCadastro.dispose());

        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);

        dialogCadastro.add(painelForm, BorderLayout.CENTER);
        dialogCadastro.add(painelBotoes, BorderLayout.SOUTH);
        dialogCadastro.setVisible(true);
    }

    private void realizarLogin() {
        String usuario = txtUsuario.getText().trim();
        String senha = new String(txtSenha.getPassword());
        String tipo = (String) comboTipo.getSelectedItem();

        if (usuario.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha todos os campos!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (tipo.equals("Administrador")) {
            AdministradorModel admin = administradorService.autenticar(usuario, senha);
            if (admin != null) {
                String nomeAdmin = "Administrador";

                JOptionPane.showMessageDialog(this,
                        "Bem-vindo, " + nomeAdmin + "!",
                        "Login Bem-Sucedido",
                        JOptionPane.INFORMATION_MESSAGE);
                abrirSistema(true, nomeAdmin, usuario);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Usuario ou senha invalidos!",
                        "Erro de Autenticacao",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            usuarioModel userEncontrado = usuarioService.autenticarUsuario(usuario, senha);

            if (userEncontrado != null) {
                JOptionPane.showMessageDialog(this,
                        "Bem-vindo, " + userEncontrado.getNome() + "!",
                        "Login Bem-Sucedido",
                        JOptionPane.INFORMATION_MESSAGE);
                abrirSistema(false, userEncontrado.getNome(), usuario);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Usuario ou senha invalidos! Verifique suas credenciais.",
                        "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void abrirSistema(boolean isAdmin, String nomeUsuario, String matricula) {
        this.dispose();
        SwingUtilities.invokeLater(() -> {
            TelaPrincipalView tela = new TelaPrincipalView(isAdmin, nomeUsuario, matricula);
            tela.setVisible(true);
        });
    }
}