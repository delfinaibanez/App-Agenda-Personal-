package org.example.vista;

import javax.swing.*;
import java.awt.*;

// Ventana principal de inicio de sesión

public class LoginApp extends JFrame {

    public JTextField txtUsuario;
    public JPasswordField txtContrasena;
    public JButton btnIngresar;
    public JButton btnRegistrar; // <-- 1. ¡AGREGADO!

    public LoginApp() {
        super("Inicio de Sesión - Agenda Personal");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(350, 200);
        this.setLayout(new GridBagLayout());

        // Configuración del Layout (GridBagConstraints)
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        //  Etiqueta y Campo Usuario
        gbc.gridx = 0; gbc.gridy = 0;
        this.add(new JLabel("Usuario:"), gbc);
        txtUsuario = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 0;
        this.add(txtUsuario, gbc);

        //  Etiqueta y Campo Contraseña
        gbc.gridx = 0; gbc.gridy = 1;
        this.add(new JLabel("Contraseña:"), gbc);
        txtContrasena = new JPasswordField(15);
        gbc.gridx = 1; gbc.gridy = 1;
        this.add(txtContrasena, gbc);

        // --- Panel para los Botones---
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0)); // FlowLayout

        // 3. Botón Ingresar
        btnIngresar = new JButton("Ingresar");
        pnlBotones.add(btnIngresar);

        // 4. Botón Registrar
        btnRegistrar = new JButton("Registrar Nuevo"); // <-- 2. ¡AGREGADO!
        pnlBotones.add(btnRegistrar);

        // 5. Agregar el Panel de Botones al Frame
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2; // Ocupa 2 columnas
        this.add(pnlBotones, gbc); // <-- 3. Se añade el panel

        this.setLocationRelativeTo(null);
    }
}