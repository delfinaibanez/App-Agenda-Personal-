package org.example.controlador;

import org.example.modelo.dao.ContactoDAO;
import org.example.modelo.dao.GrupoDAO;
import org.example.modelo.Grupo;
import org.example.modelo.Contacto;
import org.example.modelo.Usuario;
import org.example.vista.App;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.awt.*;
import javax.swing.border.LineBorder;
import javax.swing.BorderFactory;

public class ControladorAgenda implements ActionListener {

    private final App vista;
    private final ContactoDAO contactoDAO;
    private final GrupoDAO grupoDAO;
    private final Usuario usuarioActual;
    private DefaultTableModel modeloTabla;

    // Modelo de tabla para la ventana de Gestión de Grupos
    private DefaultTableModel modeloTablaGrupos;

    public ControladorAgenda(App vista, Usuario usuarioActual) {
        this.vista = vista;
        this.contactoDAO = new ContactoDAO();
        this.grupoDAO = new GrupoDAO();
        this.usuarioActual = usuarioActual;

        // ==========================================================
        // CORRECCIÓN CRÍTICA: INYECCIÓN DE DEPENDENCIA
        // ==========================================================
        this.contactoDAO.setGrupoDAO(this.grupoDAO);
        this.grupoDAO.setContactoDAO(this.contactoDAO);

        configurarModeloTabla();

        // Listeners para botones de Contactos
        this.vista.btnAgregar.addActionListener(this);
        this.vista.btnModificar.addActionListener(this);
        this.vista.btnEliminar.addActionListener(this);
        this.vista.btnLimpiar.addActionListener(this);

        // Conectamos el botón 'Ver Grupos'
        this.vista.btnVerGrupos.addActionListener(e -> gestionarGrupos());

        this.vista.btnSalir.addActionListener(this);

        this.vista.tablaContactos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarDatosFormularioDesdeTabla();
            }
        });

        // Listener para el botón Crear Grupo (se usa en el diálogo de gestión)
        this.vista.btnCrearGrupo.addActionListener(e -> crearGrupo());

        // LISTENERS DE GRUPOS
        this.vista.btnEditarGrupo.addActionListener(e -> modificarGrupo());
        this.vista.btnEliminarGrupo.addActionListener(e -> eliminarGrupo());

        // LISTENER DE SELECCIÓN DE FILA DE GRUPOS
        this.vista.tablaGrupos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = vista.tablaGrupos.getSelectedRow();
                if (fila >= 0) {
                    vista.lblIdGrupo.setText(modeloTablaGrupos.getValueAt(fila, 0).toString());
                    vista.txtNombreGrupo.setText((String) modeloTablaGrupos.getValueAt(fila, 1));
                }
            }
        });


        inicializarVista();
    }

    private void configurarModeloTabla() {
        modeloTabla = new DefaultTableModel(
                new Object[]{"ID", "Nombre", "Teléfono", "Email", "Grupo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vista.tablaContactos.setModel(modeloTabla);
        // Ocultar la columna ID
        vista.tablaContactos.getColumnModel().getColumn(0).setMaxWidth(0);
        vista.tablaContactos.getColumnModel().getColumn(0).setMinWidth(0);
        vista.tablaContactos.getColumnModel().getColumn(0).setPreferredWidth(0);
    }

    private void inicializarVista() {
        cargarGruposEnComboBox();

        if (usuarioActual != null) {
            cargarContactosEnTabla(usuarioActual.getIdUsuario());
        }
    }


    private void cargarGruposEnComboBox() {
        vista.comboGrupo.removeAllItems();

        if (usuarioActual == null) {
            // Si el usuario no está autenticado, no cargamos nada
            return;
        }

        int idDelUsuario = usuarioActual.getIdUsuario();
        List<Grupo> listaGrupos = grupoDAO.obtenerTodos(idDelUsuario);

        // Añadir placeholder como objeto Grupo con ID 0
        vista.comboGrupo.addItem(new Grupo(0, "Sin Grupo", idDelUsuario));

        for (Grupo grupo : listaGrupos) {
            vista.comboGrupo.addItem(grupo);
        }

        if (vista.comboGrupo.getItemCount() > 0) {
            vista.comboGrupo.setSelectedIndex(0);
        }
    }

    // ==========================================================
    // LÓGICA DE GESTIÓN DE GRUPOS EN DIÁLOGO
    // ==========================================================

    private void configurarModeloTablaGrupos(JTable tabla) {
        modeloTablaGrupos = new DefaultTableModel(
                new Object[]{"ID", "Nombre del Grupo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla.setModel(modeloTablaGrupos);
        // Ocultar la columna ID
        tabla.getColumnModel().getColumn(0).setMaxWidth(0);
        tabla.getColumnModel().getColumn(0).setMinWidth(0);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(0);
    }

    private void cargarGruposEnTabla(int idUsuario, DefaultTableModel modeloTablaGrupos) {
        modeloTablaGrupos.setRowCount(0);
        List<Grupo> listaGrupos = grupoDAO.obtenerTodos(idUsuario);

        for (Grupo grupo : listaGrupos) {
            modeloTablaGrupos.addRow(new Object[]{
                    grupo.getIdGrupo(),
                    grupo.getNombre()
            });
        }
    }

    public void gestionarGrupos() {
        if (usuarioActual == null) return;

        // 1. Configurar la tabla del diálogo de App.java
        // CORRECCIÓN: Si modeloTablaGrupos es null, lo inicializamos.
        if (modeloTablaGrupos == null) {
            configurarModeloTablaGrupos(vista.tablaGrupos);
        }
        cargarGruposEnTabla(usuarioActual.getIdUsuario(), modeloTablaGrupos);

        // 2. Limpiar campos de edición al abrir
        vista.txtNombreGrupo.setText("");
        vista.lblIdGrupo.setText("0");

        // 3. Mostrar el diálogo
        vista.dialogoGrupos.setVisible(true);
    }

    /**
     * Usa el campo txtNombreGrupo del diálogo en lugar de mostrar un JOptionPane.
     */
    private void crearGrupo() {
        String nombreGrupo = vista.txtNombreGrupo.getText().trim();

        if (nombreGrupo.isEmpty()) {
            mostrarMensaje("Advertencia", "Ingrese el nombre del nuevo grupo.", false);
            return;
        }

        Grupo nuevoGrupo = new Grupo(nombreGrupo, usuarioActual.getIdUsuario());
        if (grupoDAO.guardar(nuevoGrupo)) {
            mostrarMensaje("Éxito", "Grupo '" + nombreGrupo + "' creado.", true);

            // Limpiar campo
            vista.txtNombreGrupo.setText("");

            // Si el diálogo de gestión está abierto, actualizamos su tabla
            if (vista.dialogoGrupos.isVisible()) {
                cargarGruposEnTabla(usuarioActual.getIdUsuario(), modeloTablaGrupos);
            }
            cargarGruposEnComboBox();
        } else {
            mostrarMensaje("Error", "Error al crear el grupo. ¿Nombre ya existe o hay un error de conexión?", false);
        }
    }


    private void modificarGrupo() {
        int idGrupo;
        try {
            idGrupo = Integer.parseInt(vista.lblIdGrupo.getText());
        } catch (NumberFormatException ex) {
            idGrupo = 0;
        }

        String nuevoNombre = vista.txtNombreGrupo.getText().trim();

        if (idGrupo == 0 || nuevoNombre.isEmpty()) {
            mostrarMensaje("Advertencia", "Debe seleccionar un grupo y escribir un nombre.", false);
            return;
        }

        Grupo grupoEditado = new Grupo(idGrupo, nuevoNombre, usuarioActual.getIdUsuario());
        if (grupoDAO.actualizar(grupoEditado)) {
            mostrarMensaje("Éxito", "Grupo modificado con éxito.", true);

            // Refrescar la tabla del diálogo y el ComboBox principal
            cargarGruposEnTabla(usuarioActual.getIdUsuario(), modeloTablaGrupos);
            cargarGruposEnComboBox();

            vista.txtNombreGrupo.setText("");
            vista.lblIdGrupo.setText("0");
            cargarContactosEnTabla(usuarioActual.getIdUsuario()); // Refrescar contactos por si había un cambio de nombre de grupo
        } else {
            mostrarMensaje("Error", "Error al modificar el grupo.", false);
        }
    }

    private void eliminarGrupo() {
        int idGrupo;
        try {
            idGrupo = Integer.parseInt(vista.lblIdGrupo.getText());
        } catch (NumberFormatException ex) {
            idGrupo = 0;
        }

        String nombreGrupo = vista.txtNombreGrupo.getText();

        if (idGrupo == 0) {
            mostrarMensaje("Advertencia", "Debe seleccionar un grupo para eliminar.", false);
            return;
        }

        // ==========================================================
        // ADVERTENCIA DE ELIMINACIÓN EN CASCADA
        // ==========================================================
        boolean confirm = mostrarConfirmacion("Confirmar Eliminación",
                "¡ATENCIÓN! ¿Está seguro de eliminar el grupo '" + nombreGrupo + "'? Todos los contactos asociados a este grupo SERÁN ELIMINADOS PERMANENTEMENTE.");

        if (confirm) {
            // La función eliminar de GrupoDAO debe encargarse primero de eliminar todos
            // los contactos asociados a este grupo, y luego eliminar el grupo.
            if (grupoDAO.eliminar(idGrupo, usuarioActual.getIdUsuario())) {
                mostrarMensaje("Éxito", "Grupo '" + nombreGrupo + "' y sus contactos asociados eliminados con éxito.", true);

                // Refrescar todo (incluida la tabla de grupos abierta)
                cargarGruposEnTabla(usuarioActual.getIdUsuario(), modeloTablaGrupos);
                cargarGruposEnComboBox();
                cargarContactosEnTabla(usuarioActual.getIdUsuario());

                vista.txtNombreGrupo.setText("");
                vista.lblIdGrupo.setText("0");
            } else {
                mostrarMensaje("Error", "Error al eliminar el grupo. Verifique la base de datos.", false);
            }
        }
    }

    private void cargarContactosEnTabla(int idUsuario) {
        modeloTabla.setRowCount(0);
        List<Contacto> listaContactos = contactoDAO.obtenerTodos(idUsuario);

        for (Contacto contacto : listaContactos) {
            modeloTabla.addRow(new Object[]{
                    contacto.getIdContacto(),
                    contacto.getNombre(),
                    contacto.getTelefono(),
                    contacto.getEmail(),
                    contacto.getGrupo() // Esto asume que getGrupo() devuelve un objeto Grupo (o null)
            });
        }
    }

    private Grupo validarFormulario() {
        String nombre = vista.txtNombre.getText().trim();
        String email = vista.txtEmail.getText().trim();
        String telefono = vista.txtTelefono.getText().trim();
        Object selectedItem = vista.comboGrupo.getSelectedItem();

        if (nombre.isEmpty() || telefono.isEmpty()) {
            mostrarMensaje("Error de Validación",
                    "El Nombre y Teléfono son obligatorios.",
                    false);
            return null;
        }

        if (email.isEmpty() || !email.contains("@")) {
            mostrarMensaje("Error de Validación",
                    "El correo electrónico no es válido.",
                    false);
            return null;
        }

        // CORRECCIÓN DE CÓDIGO LIMPIO: Si es null, !(selectedItem instanceof Grupo) es true.
        if (!(selectedItem instanceof Grupo)) {
            mostrarMensaje("Error Interno", "Debe seleccionar un Grupo válido.", false);
            return null;
        }

        Grupo grupoSeleccionado = (Grupo) selectedItem;

        // Validar que no sea el placeholder "Sin Grupo" (ID 0)
        if (grupoSeleccionado.getIdGrupo() == 0) {
            // Si se selecciona "Sin Grupo" (ID 0), devolvemos el objeto Grupo placeholder,
            // que el DAO interpretará como la necesidad de asignar NULL.
            return grupoSeleccionado;
        }

        if (grupoSeleccionado.getIdUsuario() != usuarioActual.getIdUsuario()) {
            mostrarMensaje("Error de Seguridad", "Grupo no válido para esta sesión.", false);
            return null;
        }

        return grupoSeleccionado;
    }

    private void guardarContacto() {
        Grupo grupoSeleccionado = validarFormulario();
        if (grupoSeleccionado == null) return;

        int idContacto;
        try {
            idContacto = Integer.parseInt(vista.lblIdContacto.getText());
        } catch (NumberFormatException e) {
            idContacto = 0;
        }

        if (idContacto == 0) {
            crearNuevoContacto(grupoSeleccionado);
        } else {
            actualizarContacto(idContacto, grupoSeleccionado);
        }
    }

    private void crearNuevoContacto(Grupo grupoSeleccionado) {
        String nombre = vista.txtNombre.getText();
        String telefono = vista.txtTelefono.getText();
        String email = vista.txtEmail.getText();

        // Determina el objeto Grupo real (NULL si es el placeholder con ID 0)
        Grupo grupoParaGuardar = grupoSeleccionado.getIdGrupo() != 0 ? grupoSeleccionado : null;

        Contacto nuevoContacto = new Contacto(
                nombre,
                telefono,
                email,
                grupoParaGuardar, // Pasa el objeto Grupo o NULL
                usuarioActual.getIdUsuario()
        );

        try {
            if (contactoDAO.guardar(nuevoContacto)) {
                mostrarMensaje("Éxito", "Contacto '" + nombre + "' agregado con éxito.", true);
                limpiarFormulario();
                cargarContactosEnTabla(usuarioActual.getIdUsuario());
            } else {
                mostrarMensaje("Error de Base de Datos",
                        "Error al guardar contacto: Fila no insertada.",
                        false);
            }
        } catch (Exception e) {
            mostrarMensaje("Error de Base de Datos",
                    "Error al guardar contacto: " + e.getMessage(),
                    false);
            System.err.println("ERROR al crear nuevo contacto: " + e.getMessage());
        }
    }

    private void actualizarContacto(int idContacto, Grupo grupoSeleccionado) {
        String nombre = vista.txtNombre.getText();
        String telefono = vista.txtTelefono.getText();
        String email = vista.txtEmail.getText();

        // Determina el objeto Grupo real (NULL si es el placeholder con ID 0)
        Grupo grupoParaActualizar = grupoSeleccionado.getIdGrupo() != 0 ? grupoSeleccionado : null;

        Contacto contactoModificado = new Contacto(
                idContacto,
                nombre,
                telefono,
                email,
                grupoParaActualizar, // Pasa el objeto Grupo o NULL
                usuarioActual.getIdUsuario()
        );

        if (contactoDAO.actualizar(contactoModificado)) {
            mostrarMensaje("Éxito", "Contacto '" +nombre+ "' modificado con éxito.", true);
            limpiarFormulario();
            cargarContactosEnTabla(usuarioActual.getIdUsuario());
        } else {
            mostrarMensaje("Error", "Error al modificar el contacto", false);
        }
    }

    private void eliminarContacto() {
        int idContacto;
        try {
            idContacto = Integer.parseInt(vista.lblIdContacto.getText());
        } catch (NumberFormatException e) {
            idContacto = 0;
        }

        if (idContacto == 0) {
            mostrarMensaje("Advertencia", "Seleccione un contacto de la tabla para eliminar.", false);
            return;
        }

        String nombre = vista.txtNombre.getText();

        boolean confirmacion = mostrarConfirmacion(
                "Confirmar Eliminación",
                "¿Está seguro de que desea eliminar el contacto '" + nombre + "'?");

        if (confirmacion) {
            if (contactoDAO.eliminar(idContacto, usuarioActual.getIdUsuario())) {
                mostrarMensaje("Éxito", "Contacto eliminado con éxito.", true);
                limpiarFormulario();
                cargarContactosEnTabla(usuarioActual.getIdUsuario());
            } else {
                mostrarMensaje("Error", "Error al eliminar el contacto. Verifique la base de datos.", false);
            }
        }
    }

    private void cargarDatosFormularioDesdeTabla() {
        int fila = vista.tablaContactos.getSelectedRow();
        if (fila >= 0) {
            Object grupoObjeto = modeloTabla.getValueAt(fila, 4);

            // ==========================================================
            // CORRECCIÓN CLAVE: Obtener el ID de forma robusta
            // ==========================================================
            try {
                // Convertimos el objeto de la tabla a String y luego a Integer
                int idContacto = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
                vista.lblIdContacto.setText(String.valueOf(idContacto));
            } catch (NumberFormatException e) {
                // Si falla la conversión (por ejemplo, si el valor no es un número),
                // establecemos el ID a 0 para forzar el modo de creación si se intenta guardar.
                System.err.println("Error al leer ID de la tabla. Forzando ID=0: " + e.getMessage());
                vista.lblIdContacto.setText("0");
                return;
            }

            // Rellenar otros campos (si el ID se cargó correctamente, esto sigue)
            vista.txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
            vista.txtTelefono.setText((String) modeloTabla.getValueAt(fila, 2));
            vista.txtEmail.setText((String) modeloTabla.getValueAt(fila, 3));

            // Lógica de selección del grupo
            if (grupoObjeto instanceof Grupo) {
                // El grupo es un objeto válido, lo seleccionamos directamente
                Grupo grupoTabla = (Grupo) grupoObjeto;
                vista.comboGrupo.setSelectedItem(grupoTabla);
            } else if (grupoObjeto == null) {
                // El grupo es NULL (no tiene grupo asignado), seleccionamos el placeholder (ID 0)
                vista.comboGrupo.setSelectedIndex(0);
            } else {
                // Si por alguna razón el objeto no es ni Grupo ni NULL, forzamos el placeholder.
                System.err.println("DEBUG: El objeto de grupo en la tabla no es del tipo esperado. Objeto: " + grupoObjeto);
                vista.comboGrupo.setSelectedIndex(0);
            }
        }
    }

    private void limpiarFormulario() {
        vista.txtNombre.setText("");
        vista.txtTelefono.setText("");
        vista.txtEmail.setText("");

        vista.lblIdContacto.setText("0");

        if (vista.comboGrupo.getItemCount() > 0) {
            vista.comboGrupo.setSelectedIndex(0);
        }
        vista.tablaContactos.clearSelection();
    }

    /**
     * CORRECCIÓN DE BUCLE: Cambia el orden de las llamadas para asegurar que
     * la vista de la Agenda se cierre antes de mostrar el mensaje de éxito.
     */
    private void cerrarSesion() {
        boolean confirm = mostrarConfirmacion(
                "Confirmar Cierre",
                "¿Estás seguro de que deseas cerrar la sesión?");

        if (confirm) {
            // 1. Limpieza y preparación (antes de cambiar de vista)
            limpiarFormulario();
            modeloTabla.setRowCount(0);
            vista.comboGrupo.removeAllItems();

            // 2. Transición de Vista CLAVE: OCULTAR AGENDA / MOSTRAR LOGIN
            vista.mostrarLogin();

            // 3. Mostrar mensaje de éxito (esto ahora ocurre DESPUÉS del cambio de vista,
            // lo que evita que el diálogo de éxito "dispare" la confirmación nuevamente).
            mostrarMensaje("Cierre de Sesión", "Sesión cerrada con éxito.", true);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnAgregar || e.getSource() == vista.btnModificar) {
            guardarContacto();
        } else if (e.getSource() == vista.btnEliminar) {
            eliminarContacto();
        } else if (e.getSource() == vista.btnLimpiar) {
            limpiarFormulario();
        } else if (e.getSource() == vista.btnSalir) {
            cerrarSesion();
        }
    }

    // ==========================================================
    // LÓGICA DE DIÁLOGOS PERSONALIZADOS (Solución al texto cortado con JTextArea)
    // ==========================================================

    private void mostrarMensaje(String titulo, String mensaje, boolean exito) {
        Color primaryBackground = vista.getPrimaryBackground();
        Color accentColor = vista.getAccentColor();
        Color detailColor = vista.getDetailColor();
        Color dangerColor = vista.getDangerColor();

        Color colorBorde = exito ? detailColor : dangerColor;

        JDialog dialog = new JDialog(vista, titulo, true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(primaryBackground);
        dialog.getRootPane().setBorder(new LineBorder(colorBorde, 3));

        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(primaryBackground);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        // CORRECCIÓN: Usamos JTextArea para asegurar que el texto envuelva (wrap)
        JTextArea messageArea = new JTextArea(mensaje);
        messageArea.setEditable(false);
        messageArea.setWrapStyleWord(true); // Evita cortar palabras
        messageArea.setLineWrap(true);      // Permite salto de línea automático
        messageArea.setBackground(primaryBackground);
        messageArea.setForeground(detailColor);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 14));

        // Aseguramos un tamaño preferido mínimo para evitar el corte inicial
        messageArea.setPreferredSize(new Dimension(300, messageArea.getPreferredSize().height));

        contentPanel.add(messageArea, BorderLayout.CENTER);


        dialog.add(contentPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(primaryBackground);
        JButton okButton = new JButton("OK");
        okButton.setBackground(accentColor);
        // Ajuste de color de texto del botón (se asume PrimaryBackground es claro y DetailColor es oscuro)
        okButton.setForeground(primaryBackground);
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack(); // Esto ajusta el diálogo al contenido del JTextArea
        dialog.setLocationRelativeTo(vista);
        dialog.setVisible(true);
    }

    /**
     * MÉTODO CORREGIDO: Confirmación con JTextArea (para evitar cortes de texto).
     */
    private boolean mostrarConfirmacion(String titulo, String mensaje) {
        Color primaryBackground = vista.getPrimaryBackground();
        Color accentColor = vista.getAccentColor();
        Color detailColor = vista.getDetailColor();

        JDialog dialog = new JDialog(vista, titulo, true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(primaryBackground);
        dialog.getRootPane().setBorder(new LineBorder(detailColor, 3));

        final boolean[] respuesta = {false};

        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(primaryBackground);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        // CORRECCIÓN: Usamos JTextArea para asegurar que el texto envuelva (wrap)
        JTextArea messageArea = new JTextArea(mensaje);
        messageArea.setEditable(false);
        messageArea.setWrapStyleWord(true);
        messageArea.setLineWrap(true);
        messageArea.setBackground(primaryBackground);
        messageArea.setForeground(detailColor);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 14));
        // Aseguramos un tamaño preferido mínimo
        messageArea.setPreferredSize(new Dimension(300, messageArea.getPreferredSize().height));

        contentPanel.add(messageArea, BorderLayout.CENTER);

        dialog.add(contentPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(primaryBackground);

        JButton btnSi = new JButton("Sí");
        btnSi.setBackground(accentColor);
        // Ajuste de color de texto del botón
        btnSi.setForeground(primaryBackground);
        btnSi.addActionListener(e -> {
            respuesta[0] = true;
            dialog.dispose();
        });

        JButton btnNo = new JButton("No");
        btnNo.setBackground(detailColor); // Usamos DETAIL_COLOR (Gris Carbón) para el botón secundario
        // Ajuste de color de texto del botón
        btnNo.setForeground(primaryBackground);
        btnNo.addActionListener(e -> {
            respuesta[0] = false;
            dialog.dispose();
        });

        buttonPanel.add(btnSi);
        buttonPanel.add(btnNo);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(vista);
        dialog.setVisible(true);

        return respuesta[0];
    }
}