package View;

import javax.swing.*;
import Service.EmprestimoService;
import Service.LivroService;
import Service.UsuarioService;
import java.awt.*;

public class TelaPrincipalView extends JFrame {
    private UsuarioService usuarioService;
    private LivroService livroService;
    private EmprestimoService emprestimoService;

    private PainelUsuarioView painelUsuariosView;
    private PainelLivrosView painelLivrosView;
    private PainelEmprestimosView painelEmprestimosView;

    private boolean isAdmin;
    private String nomeUsuario;
    private String matriculaUsuario; // NOVO: para filtrar dados do usuário

    public TelaPrincipalView(boolean isAdmin, String nomeUsuario) {
        this(isAdmin, nomeUsuario, null);
    }

    // NOVO: Construtor que recebe a matrícula do usuário logado
    public TelaPrincipalView(boolean isAdmin, String nomeUsuario, String matriculaUsuario) {
        this.isAdmin = isAdmin;
        this.nomeUsuario = nomeUsuario;
        this.matriculaUsuario = matriculaUsuario;

        usuarioService = new UsuarioService();
        livroService = new LivroService();
        emprestimoService = new EmprestimoService();

        configurarJanela();
        criarComponentes();
    }

    private void configurarJanela() {
        String titulo = isAdmin ? "Sistema de Biblioteca - Administrador: " + nomeUsuario
                : "Sistema de Biblioteca - Usuario: " + nomeUsuario;
        setTitle(titulo);
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void criarComponentes() {
        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        painelSuperior.setBackground(new Color(52, 58, 64));

        JLabel lblUsuario = new JLabel("Logado como: " + nomeUsuario + " (" + (isAdmin ? "Administrador" : "Usuario") + ")");
        lblUsuario.setFont(new Font("Arial", Font.BOLD, 13));
        lblUsuario.setForeground(Color.WHITE);

        JButton btnSair = new JButton("Sair");
        btnSair.setBackground(new Color(220, 53, 69));
        btnSair.setForeground(Color.WHITE);
        btnSair.setFocusPainted(false);
        btnSair.addActionListener(e -> {
            int resp = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente sair do sistema?",
                    "Confirmar Saida",
                    JOptionPane.YES_NO_OPTION);
            if (resp == JOptionPane.YES_OPTION) {
                this.dispose();
                SwingUtilities.invokeLater(() -> {
                    TelaLoginView login = new TelaLoginView();
                    login.setVisible(true);
                });
            }
        });

        painelSuperior.add(lblUsuario, BorderLayout.WEST);
        painelSuperior.add(btnSair, BorderLayout.EAST);
        add(painelSuperior, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));

        if (isAdmin) {
            // ADMINISTRADOR: Acesso completo
            painelUsuariosView = new PainelUsuarioView(usuarioService);
            painelLivrosView = new PainelLivrosView(livroService, true); // true = admin
            painelEmprestimosView = new PainelEmprestimosView(emprestimoService, usuarioService, livroService, true, null);
            PainelMultasView painelMultasView = new PainelMultasView(emprestimoService, usuarioService, livroService, true, null);

            tabbedPane.addTab("👥 Usuarios", painelUsuariosView);
            tabbedPane.addTab("📚 Livros", painelLivrosView);
            tabbedPane.addTab("📖 Emprestimos", painelEmprestimosView);
            tabbedPane.addTab("💰 Multas", painelMultasView);
        } else {
            // USUÁRIO COMUM: Acesso restrito
            painelLivrosView = new PainelLivrosView(livroService, false); // false = usuário
            painelEmprestimosView = new PainelEmprestimosView(emprestimoService, usuarioService, livroService, false, matriculaUsuario);
            PainelMultasView painelMultasView = new PainelMultasView(emprestimoService, usuarioService, livroService, false, matriculaUsuario);

            tabbedPane.addTab("📚 Catálogo de Livros", painelLivrosView);
            tabbedPane.addTab("📖 Meus Empréstimos", painelEmprestimosView);
            tabbedPane.addTab("💰 Minhas Multas", painelMultasView);
        }

        add(tabbedPane, BorderLayout.CENTER);
    }
}