package org.example.vista;

import javax.swing.*;
import java.awt.*;

// Ventana para crear nuevos usuarios

public class RegistroView extends JDialog {

    public JTextField txtNombreUsuario;
    public JPasswordField txtContrasena;
    public JButton btnRegistrar;


    public RegistroView(JFrame parent) {
        super(parent, "Crear Nuevo Usuario", true);
        setSize(350, 200);
        setLayout(new BorderLayout(15, 15));
        setLocationRelativeTo(parent);

        //  Panel Central (Formulario)
        JPanel panelForm = new JPanel(new GridLayout(2, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        panelForm.add(new JLabel("Nombre de Usuario:"));
        txtNombreUsuario = new JTextField();
        panelForm.add(txtNombreUsuario);

        panelForm.add(new JLabel("Contraseña:"));
        txtContrasena = new JPasswordField();
        panelForm.add(txtContrasena);

        // Boton
        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnRegistrar = new JButton("Registrar Cuenta");
        panelBoton.add(btnRegistrar);

        add(panelForm, BorderLayout.CENTER);
        add(panelBoton, BorderLayout.SOUTH);

        setResizable(false);
    }
}