package org.example.controlador;

import org.example.modelo.Usuario;
import org.example.modelo.dao.UsuarioDAO;
import org.example.vista.App;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.*;
import javax.swing.border.LineBorder;
import javax.swing.BorderFactory;
import java.awt.GridLayout;


public class ControladorLogin implements ActionListener {

    private final App vistaPrincipal;
    private final UsuarioDAO usuarioDAO;

    public ControladorLogin(App vistaPrincipal) {
        this.vistaPrincipal = vistaPrincipal;
        this.usuarioDAO = new UsuarioDAO();

        // **Añadidos ambos listeners a 'this' (el controlador)**
        this.vistaPrincipal.btnLogin.addActionListener(this);
        this.vistaPrincipal.btnRegistrar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vistaPrincipal.btnLogin) {
            iniciarSesion();
        } else if (e.getSource() == vistaPrincipal.btnRegistrar) { // **Lógica añadida aquí**
            registrarNuevoUsuario();
        }
    }

    private void iniciarSesion() {
        String usuarioNombre = vistaPrincipal.txtUsuario.getText();
        String contrasena = new String(vistaPrincipal.txtPassword.getPassword());

        if (usuarioNombre.isEmpty() || contrasena.isEmpty()) {
            mostrarMensaje("Advertencia", "Por favor, ingrese su usuario y contraseña.", false);
            return;
        }

        Usuario usuarioValidado = usuarioDAO.validarUsuario(usuarioNombre, contrasena);

        if (usuarioValidado != null) {
            mostrarMensaje(
                    "Inicio Exitoso",
                    "Bienvenido a tu Agenda Personal !",
                    true
            );

            // Transición a la vista de la Agenda
            vistaPrincipal.mostrarAgenda();

            // Crea e inicializa el controlador de la Agenda con el usuario
            new ControladorAgenda(vistaPrincipal, usuarioValidado);

        } else {
            mostrarMensaje(
                    "Error",
                    "Usuario o Contraseña incorrectos.",
                    false
            );
            vistaPrincipal.txtPassword.setText("");
        }
    }

    private void registrarNuevoUsuario() {
        // Usa diálogo personalizado para pedir el nombre de usuario
        String nombre = mostrarInput("Registro de Nuevo Usuario", "Ingrese el nombre del usuario nuevo:");

        if (nombre == null || nombre.isEmpty()) {
            if (nombre != null) {
                mostrarMensaje("Error", "El campo nombre de usuario no puede estar vacío.", false);
            }
            return;
        }

        // Usa diálogo personalizado (con colores) para la contraseña
        String contrasena = mostrarInputPassword("Contraseña", "Ingrese la contraseña para " + nombre + ":");

        if (contrasena == null || contrasena.isEmpty()) {
            if (contrasena != null) {
                mostrarMensaje("Error", "El campo contraseña no puede estar vacía.", false);
            }
            return;
        }

        Usuario nuevoUsuario = new Usuario(nombre, contrasena);

        if (usuarioDAO.insertarUsuario(nuevoUsuario)) {
            mostrarMensaje(
                    "Éxito",
                    "Usuario'" + nombre + "' creado con éxito.",
                    true
            );
        } else {
            mostrarMensaje(
                    "Error de Registro",
                    "ERROR El nombre de usuario ya esta en uso.",
                    false
            );
        }
    }


    private void mostrarMensaje(String titulo, String mensaje, boolean exito) {
        Color primaryBackground = vistaPrincipal.getPrimaryBackground();
        Color accentColor = vistaPrincipal.getAccentColor();
        Color detailColor = vistaPrincipal.getDetailColor();
        Color dangerColor = vistaPrincipal.getDangerColor();

        Color colorBorde = exito ? detailColor : dangerColor;

        JDialog dialog = new JDialog(vistaPrincipal, titulo, true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(primaryBackground);
        // El color del borde sigue indicando si es un éxito o un error
        dialog.getRootPane().setBorder(new LineBorder(colorBorde, 3));

        // 1. Panel de Contenido (Alineación central, sin ícono)
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(primaryBackground);
        // Borde ajustado para centrar el mensaje
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        // CORRECCIÓN: Usamos JTextArea para asegurar que el texto envuelva (wrap)
        JTextArea messageArea = new JTextArea(mensaje);
        messageArea.setWrapStyleWord(true); // Evita cortar palabras
        messageArea.setLineWrap(true);      // Permite salto de línea automático
        messageArea.setEditable(false);
        messageArea.setBackground(primaryBackground);
        messageArea.setForeground(detailColor);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 14));

        // Aseguramos un tamaño preferido mínimo para evitar el corte inicial
        messageArea.setPreferredSize(new Dimension(300, messageArea.getPreferredSize().height));

        contentPanel.add(messageArea, BorderLayout.CENTER);

        dialog.add(contentPanel, BorderLayout.CENTER);

        // 2. Panel de Botones (OK)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(primaryBackground);
        JButton okButton = new JButton("OK");
        // Estilos del botón
        okButton.setBackground(accentColor);
        okButton.setForeground(primaryBackground); // Texto claro sobre fondo oscuro
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Configuración final
        dialog.pack(); // Esto ajusta el diálogo al contenido del JTextArea
        dialog.setLocationRelativeTo(vistaPrincipal);
        dialog.setVisible(true);
    }

    /**
     * Muestra un diálogo de confirmación con botones Sí/No.
     */
    private boolean mostrarConfirmacion(String titulo, String mensaje) {
        Color primaryBackground = vistaPrincipal.getPrimaryBackground();
        Color accentColor = vistaPrincipal.getAccentColor();
        Color detailColor = vistaPrincipal.getDetailColor();
        Color colorBorde = detailColor;

        JDialog dialog = new JDialog(vistaPrincipal, titulo, true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(primaryBackground);
        dialog.getRootPane().setBorder(new LineBorder(colorBorde, 3));

        final boolean[] respuesta = {false};

        // 1. Panel de Contenido (Alineación central, sin ícono)
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(primaryBackground);
        // Borde ajustado para centrar el mensaje
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        // CORRECCIÓN: Usamos JTextArea para asegurar que el texto envuelva (wrap)
        JTextArea messageArea = new JTextArea(mensaje);
        messageArea.setWrapStyleWord(true);
        messageArea.setLineWrap(true);
        messageArea.setEditable(false);
        messageArea.setBackground(primaryBackground);
        messageArea.setForeground(detailColor);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 14));

        // Aseguramos un tamaño preferido mínimo
        messageArea.setPreferredSize(new Dimension(300, messageArea.getPreferredSize().height));

        contentPanel.add(messageArea, BorderLayout.CENTER);

        dialog.add(contentPanel, BorderLayout.CENTER);

        // 2. Panel de Botones (Sí/No)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(primaryBackground);

        JButton btnSi = new JButton("Sí");
        btnSi.setBackground(accentColor);
        btnSi.setForeground(primaryBackground); // Texto claro sobre fondo oscuro
        btnSi.addActionListener(e -> {
            respuesta[0] = true;
            dialog.dispose();
        });

        JButton btnNo = new JButton("No");
        btnNo.setBackground(detailColor.darker());
        btnNo.setForeground(primaryBackground); // Texto claro sobre fondo oscuro
        btnNo.addActionListener(e -> {
            respuesta[0] = false;
            dialog.dispose();
        });

        buttonPanel.add(btnSi);
        buttonPanel.add(btnNo);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(vistaPrincipal);
        dialog.setVisible(true);

        return respuesta[0];
    }

    /**
     * Muestra un diálogo de entrada de texto (input).
     */
    private String mostrarInput(String titulo, String mensaje) {
        Color primaryBackground = vistaPrincipal.getPrimaryBackground();
        Color accentColor = vistaPrincipal.getAccentColor();
        Color detailColor = vistaPrincipal.getDetailColor();
        Color colorBorde = detailColor;

        JDialog dialog = new JDialog(vistaPrincipal, titulo, true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(primaryBackground);
        dialog.getRootPane().setBorder(new LineBorder(colorBorde, 3));

        final String[] textoIngresado = {null};

        // 1. Panel de Contenido
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        contentPanel.setBackground(primaryBackground);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        // Mensaje/Etiqueta
        JLabel messageLabel = new JLabel(mensaje);
        messageLabel.setForeground(detailColor);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        contentPanel.add(messageLabel);

        // Campo de Texto
        JTextField inputField = new JTextField(20);
        // Personaliza el campo de texto
        inputField.setBackground(primaryBackground.brighter());
        inputField.setForeground(detailColor);
        inputField.setBorder(new LineBorder(accentColor, 1));

        contentPanel.add(inputField);

        dialog.add(contentPanel, BorderLayout.CENTER);

        // 2. Panel de Botones (OK/Cancelar)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(primaryBackground);

        JButton btnOk = new JButton("OK");
        btnOk.setBackground(accentColor);
        btnOk.setForeground(primaryBackground);
        btnOk.addActionListener(e -> {
            textoIngresado[0] = inputField.getText().trim();
            dialog.dispose();
        });

        JButton btnCancel = new JButton("Cancelar");
        btnCancel.setBackground(detailColor.darker());
        btnCancel.setForeground(primaryBackground);
        btnCancel.addActionListener(e -> {
            textoIngresado[0] = null;
            dialog.dispose();
        });

        buttonPanel.add(btnOk);
        buttonPanel.add(btnCancel);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(vistaPrincipal);
        dialog.setVisible(true);

        return textoIngresado[0];
    }

    /**
     * Muestra un diálogo de entrada de contraseña (JPasswordField) con estilos personalizados.
     */
    private String mostrarInputPassword(String titulo, String mensaje) {
        Color primaryBackground = vistaPrincipal.getPrimaryBackground();
        Color accentColor = vistaPrincipal.getAccentColor();
        Color detailColor = vistaPrincipal.getDetailColor();
        Color colorBorde = detailColor;

        JDialog dialog = new JDialog(vistaPrincipal, titulo, true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(primaryBackground);
        dialog.getRootPane().setBorder(new LineBorder(colorBorde, 3));

        final String[] textoIngresado = {null};

        // 1. Panel de Contenido
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        contentPanel.setBackground(primaryBackground);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        // Mensaje/Etiqueta
        JLabel messageLabel = new JLabel(mensaje);
        messageLabel.setForeground(detailColor);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        contentPanel.add(messageLabel);

        // Campo de Contraseña (JPasswordField)
        JPasswordField passwordField = new JPasswordField(20);
        // Personaliza el campo de texto
        passwordField.setBackground(primaryBackground.brighter());
        passwordField.setForeground(detailColor);
        passwordField.setBorder(new LineBorder(accentColor, 1));

        contentPanel.add(passwordField);

        dialog.add(contentPanel, BorderLayout.CENTER);

        // 2. Panel de Botones (OK/Cancelar)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(primaryBackground);

        JButton btnOk = new JButton("OK");
        btnOk.setBackground(accentColor);
        btnOk.setForeground(primaryBackground);
        btnOk.addActionListener(e -> {
            textoIngresado[0] = new String(passwordField.getPassword()).trim();
            dialog.dispose();
        });

        JButton btnCancel = new JButton("Cancelar");
        btnCancel.setBackground(detailColor.darker());
        btnCancel.setForeground(primaryBackground);
        btnCancel.addActionListener(e -> {
            textoIngresado[0] = null;
            dialog.dispose();
        });

        buttonPanel.add(btnOk);
        buttonPanel.add(btnCancel);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(vistaPrincipal);
        dialog.setVisible(true);

        return textoIngresado[0];
    }
}