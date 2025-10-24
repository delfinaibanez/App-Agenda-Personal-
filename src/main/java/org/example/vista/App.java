package org.example.vista;

import org.example.controlador.ControladorLogin;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.TitledBorder;

public class App extends JFrame {


    // Paleta de colores ===================================

    private final Color PRIMARY_BACKGROUND = new Color(0xFA, 0xFA, 0xFA); // Blanco roto, muy claro (Fondo de Contenido)
    private final Color ACCENT_COLOR = new Color(0x60, 0x7D, 0x8B);   // Gris Pizarra Azulado (Acento principal para botones/bordes)
    private final Color DANGER_COLOR = new Color(0x9A, 0x24, 0x20);   // Rojo Ladrillo/Burdeos Oscuro (Alertas y Eliminar)
    private final Color DETAIL_COLOR = new Color(41, 51, 60);   // Gris Carbón Oscuro (Títulos y Textos Secundarios)
    private final Color TEXT_COLOR = new Color(0x1F, 0x1F, 0x1F);     // Negro casi puro (Texto principal) // ==========================================================


    // DECLARACIÓN DE COMPONENTES PÚBLICOS

    // Componentes de la Tabla de Contactos
    public JTable tablaContactos;
    public JScrollPane scrollPane;

    // Componentes de los Botones de CRUD (Contactos)
    public JButton btnAgregar;
    public JButton btnModificar;
    public JButton btnEliminar;
    public JButton btnLimpiar;


    // btnCrearGrupo: CREAR un nuevo grupo
    public JButton btnCrearGrupo;
    public JButton btnVerGrupos;

    // Componentes de Navegación
    public JButton btnSalir;
    public JButton btnLogin;
    public JButton btnRegistrar;
    public JTextField txtUsuario;
    public JPasswordField txtPassword;

    // Componentes del Formulario (Agenda Panel)
    public JTextField txtNombre;
    public JTextField txtTelefono;
    public JTextField txtEmail;
    public JComboBox<Object> comboGrupo;
    public JLabel lblIdContacto;

    // Componentes del Diálogo de Gestión de Grupos
    public JDialog dialogoGrupos; // Ventana emergente de gestión
    public JTable tablaGrupos; // Tabla dentro del diálogo
    public JTextField txtNombreGrupo; // Campo de texto para editar/crear
    public JLabel lblIdGrupo; // ID del grupo seleccionado
    public JButton btnEditarGrupo; // Botón de edición en el diálogo
    public JButton btnEliminarGrupo; // Botón de eliminación en el diálogo

    // Paneles para gestionar vistas
    private final CardLayout cardLayout;
    private final JPanel mainPanel;


    //  CONSTRUCTOR Y CONFIGURACIÓN INICIAL


    public App() {
        super("Agenda Personal ");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(950, 650);
        this.setLayout(new BorderLayout());
        this.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        inicializarPanelLogin();
        inicializarPanelAgenda();
        inicializarDialogoGrupos();

        this.add(mainPanel, BorderLayout.CENTER);

        mostrarLogin();  // La aplicación  inicia mostrando la vista de Login

        this.setTitle("Agenda Personal - Inicio de Sesión");
        this.setVisible(true);
    }

    // ==========================================================
    // 3. PANELES Y ESTILOS
    // ==========================================================

    private void inicializarPanelLogin() {
        JPanel panelLogin = new JPanel(new GridBagLayout());
        panelLogin.setBackground(PRIMARY_BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        Font titleFont = new Font("Arial", Font.BOLD, 30);
        Font labelFont = new Font("Arial", Font.PLAIN, 16);


        // Título
        JLabel lblTitulo = new JLabel(" AGENDA PRO ", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        lblTitulo.setForeground(DETAIL_COLOR); // tu color definido

        //  Posición en el panel (GridBagConstraints)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 0, 10, 0); // opcional: agrega un poco de espacio
        panelLogin.add(lblTitulo, gbc);

        // Separador/Espacio
        gbc.gridy = 1;
        panelLogin.add(new JLabel(""), gbc);




        // Campo Usuario
        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setFont(labelFont);
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        panelLogin.add(lblUsuario, gbc);

        txtUsuario = new JTextField(15);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panelLogin.add(txtUsuario, gbc);

        // Campo Contraseña
        JLabel lblPassword = new JLabel("Contraseña:");
        lblPassword.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.3;
        panelLogin.add(lblPassword, gbc);

        txtPassword = new JPasswordField(15);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panelLogin.add(txtPassword, gbc);

        // Botones
        JPanel panelBotonesLogin = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        panelBotonesLogin.setBackground(PRIMARY_BACKGROUND);

        btnLogin = new JButton("Iniciar Sesión");
        btnRegistrar = new JButton("Registrar");


        btnLogin.setBackground(ACCENT_COLOR);
        btnLogin.setForeground(DETAIL_COLOR);
        btnRegistrar.setBackground(DETAIL_COLOR);
        btnRegistrar.setForeground(PRIMARY_BACKGROUND);

        panelBotonesLogin.add(btnLogin);
        panelBotonesLogin.add(btnRegistrar);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panelLogin.add(panelBotonesLogin, gbc);

        // Contenedor principal

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(PRIMARY_BACKGROUND);
        centerPanel.add(panelLogin);

        mainPanel.add(centerPanel, "Login");
    }

    private void inicializarPanelAgenda() {
        // --- Panel Superior (Tabla de Contactos) ---

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(Color.WHITE);

        tablaContactos = new JTable();

        // encabezado de la tabla
        tablaContactos.getTableHeader().setBackground(ACCENT_COLOR);
        tablaContactos.getTableHeader().setForeground(DETAIL_COLOR);
        tablaContactos.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        scrollPane = new JScrollPane(tablaContactos);
        panelTabla.add(scrollPane, BorderLayout.CENTER);

        // --- Panel Inferior (Formulario y Botones) ---
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(PRIMARY_BACKGROUND);

        // Panel de Formulario
        JPanel panelFormulario = new JPanel(new GridLayout(5, 2, 10, 10));
        panelFormulario.setBackground(PRIMARY_BACKGROUND);
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(DETAIL_COLOR), "Datos del Contacto", 0, 0, new Font("Arial", Font.BOLD, 14), DETAIL_COLOR));

        // Fila 1: Nombre
        panelFormulario.add(new JLabel("Nombre:"));
        txtNombre = new JTextField(25);
        panelFormulario.add(txtNombre);

        // Fila 2: Teléfono
        panelFormulario.add(new JLabel("Teléfono:"));
        txtTelefono = new JTextField(25);
        panelFormulario.add(txtTelefono);

        // Fila 3: Email
        panelFormulario.add(new JLabel("Email:"));
        txtEmail = new JTextField(25);
        panelFormulario.add(txtEmail);

        // Fila 4: Grupo
        panelFormulario.add(new JLabel("Grupo:"));
        comboGrupo = new JComboBox<>();
        comboGrupo.setBackground(Color.WHITE);
        panelFormulario.add(comboGrupo);

        // Relleno
        panelFormulario.add(new JLabel("")); // Relleno
        panelFormulario.add(new JLabel(""));


        // ID de Contacto (para el controlador)
        lblIdContacto = new JLabel("0");

        // B. Panel de Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        panelBotones.setBackground(PRIMARY_BACKGROUND);

        btnAgregar = new JButton("Guardar");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar Campos");
        btnCrearGrupo = new JButton("Crear Nuevo Grupo"); // Se mantiene aquí, pero la acción abre el diálogo
        btnVerGrupos = new JButton("Ver Grupos");
        btnSalir = new JButton("Cerrar Sesión");

        // Estilos para los botones de la agenda
        JButton[] crudButtons = {btnAgregar, btnModificar, btnEliminar, btnLimpiar, btnCrearGrupo, btnVerGrupos, btnSalir};
        for (JButton btn : crudButtons) {
            btn.setBackground(ACCENT_COLOR);
            btn.setForeground(DETAIL_COLOR);
            btn.setFocusPainted(false);
            btn.setFont(new Font("Arial", Font.BOLD, 12));
        }

        // Estilo para Eliminar
        btnEliminar.setBackground(DANGER_COLOR);
        btnEliminar.setForeground(DETAIL_COLOR);

        // Estilo para Salir
        btnSalir.setBackground(DETAIL_COLOR.darker());
        btnSalir.setForeground(PRIMARY_BACKGROUND);

        panelBotones.add(btnAgregar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);


        panelBotones.add(btnVerGrupos); // el diálogo completo de grupos
        panelBotones.add(btnSalir);

        // Ensamblar el panel inferior

        panelInferior.add(panelFormulario, BorderLayout.CENTER);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);

        // Ensamblar la Ventana Principal de la Agenda

        JPanel panelAgenda = new JPanel(new BorderLayout(10, 10));
        panelAgenda.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelAgenda.add(panelTabla, BorderLayout.CENTER);
        panelAgenda.add(panelInferior, BorderLayout.SOUTH);

        mainPanel.add(panelAgenda, "Agenda");
    }

    private void inicializarDialogoGrupos() {
        dialogoGrupos = new JDialog(this, "Gestión de Grupos", true);
        dialogoGrupos.setSize(450, 500); // Aumento de tamaño para mejor visualización
        dialogoGrupos.setLayout(new BorderLayout(10, 10));
        dialogoGrupos.getContentPane().setBackground(PRIMARY_BACKGROUND.brighter());
        dialogoGrupos.setLocationRelativeTo(this);

        // --- Panel Superior: Tabla de Grupos ---
        tablaGrupos = new JTable();
        tablaGrupos.getTableHeader().setBackground(DETAIL_COLOR);
        tablaGrupos.getTableHeader().setForeground(PRIMARY_BACKGROUND);
        JScrollPane scrollGrupos = new JScrollPane(tablaGrupos);

        JPanel panelTablaGrupos = new JPanel(new BorderLayout());
        panelTablaGrupos.setBackground(Color.WHITE);
        panelTablaGrupos.add(scrollGrupos, BorderLayout.CENTER);
        panelTablaGrupos.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        dialogoGrupos.add(panelTablaGrupos, BorderLayout.CENTER);

        // --- Panel Inferior: Creación y Edición ---
        JPanel panelInferiorDialogo = new JPanel();
        panelInferiorDialogo.setLayout(new BoxLayout(panelInferiorDialogo, BoxLayout.Y_AXIS));
        panelInferiorDialogo.setBackground(PRIMARY_BACKGROUND.brighter());
        panelInferiorDialogo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ------------------------------------------------------------------
        //  SECCIÓN DE CREACIÓN DE GRUPO
        // ------------------------------------------------------------------
        JPanel panelCreacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        panelCreacion.setBackground(PRIMARY_BACKGROUND.brighter());
        panelCreacion.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR), "Crear Nuevo Grupo", TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 12), ACCENT_COLOR));

        JLabel lblNombreNuevo = new JLabel("Nombre:");
        txtNombreGrupo = new JTextField(15); // Campo reutilizado para crear/modificar
        txtNombreGrupo.setFont(new Font("Arial", Font.PLAIN, 14));
        txtNombreGrupo.setPreferredSize(new Dimension(150, 30));

        btnCrearGrupo = new JButton("Crear"); // Botón para la acción de crear
        btnCrearGrupo.setBackground(ACCENT_COLOR);
        btnCrearGrupo.setForeground(DETAIL_COLOR);

        panelCreacion.add(lblNombreNuevo);
        panelCreacion.add(txtNombreGrupo);
        panelCreacion.add(btnCrearGrupo);

        panelInferiorDialogo.add(panelCreacion);

        panelInferiorDialogo.add(Box.createVerticalStrut(15)); // Separador

        // ------------------------------------------------------------------
        //  SECCIÓN DE EDICIÓN/ELIMINACIÓN
        // ------------------------------------------------------------------
        JPanel panelEdicion = new JPanel(new GridBagLayout());
        panelEdicion.setBackground(PRIMARY_BACKGROUND.brighter());
        panelEdicion.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(DETAIL_COLOR), "Modificar / Eliminar Grupo Seleccionado", TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 12), DETAIL_COLOR));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1: ID
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panelEdicion.add(new JLabel("ID (Seleccionado):"), gbc);
        lblIdGrupo = new JLabel("0"); // ID del grupo seleccionado
        lblIdGrupo.setForeground(DETAIL_COLOR);
        gbc.gridx = 1; gbc.gridy = 0;
        panelEdicion.add(lblIdGrupo, gbc);

        // Fila 2: Botones
        JPanel panelBotonesAccion = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        panelBotonesAccion.setBackground(PRIMARY_BACKGROUND.brighter());

        btnEditarGrupo = new JButton("Modificar");
        btnEliminarGrupo = new JButton("Eliminar");

        btnEditarGrupo.setBackground(ACCENT_COLOR);
        btnEditarGrupo.setForeground(DETAIL_COLOR);
        btnEliminarGrupo.setBackground(DANGER_COLOR);
        btnEliminarGrupo.setForeground(DETAIL_COLOR);

        panelBotonesAccion.add(btnEditarGrupo);
        panelBotonesAccion.add(btnEliminarGrupo);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panelEdicion.add(panelBotonesAccion, gbc);

        panelInferiorDialogo.add(panelEdicion);

        // Se añade el panel de Creación/Edición al diálogo
        dialogoGrupos.add(panelInferiorDialogo, BorderLayout.SOUTH);
    }



    //  MÉTODOS DE NAVEGACIÓN


    public void mostrarLogin() {
        cardLayout.show(mainPanel, "Login");
        this.setTitle("Agenda Personal - Inicio de Sesión");
        this.setSize(600, 450);
        this.setLocationRelativeTo(null);
    }

    public void mostrarAgenda() {
        cardLayout.show(mainPanel, "Agenda");
        this.setTitle("Agenda Personal - Gestión de Contactos");
        this.setSize(950, 650);
        this.setLocationRelativeTo(null);
    }


    // MÉTODOS GETTER PARA LOS COLORES (Para uso del Controlador)

    public Color getPrimaryBackground() {
        return PRIMARY_BACKGROUND;
    }

    public Color getAccentColor() {
        return ACCENT_COLOR;
    }

    public Color getDetailColor() {
        return DETAIL_COLOR;
    }

    public Color getDangerColor() {
        return DANGER_COLOR;
    }



    // ==========================================================
    // METODO  PARA INICIAR LA APLICACIÓN
    // ==========================================================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            App vistaPrincipal = new App();
            // El controlador de Login toma el control al inicio
            new ControladorLogin(vistaPrincipal);
        });
    }
}
