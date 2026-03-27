import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Proyecto: Modelo de Control y Monitoreo de Activos en Campo para la Prevención de Pérdidas Operativas
 *
 * Qué hace:
 * - Registrar herramientas/activos
 * - Mostrar inventario en tabla
 * - Buscar por código o nombre
 * - Cambiar estatus del activo
 * - Registrar responsable y ubicación
 *
 
 * Este prototipo trabaja en memoria para que corra rápido en NetBeans.
 * Después se puede conectar a MySQL.
 */
public class ControlActivosApp extends JFrame {

    private final List<Activo> inventario = new ArrayList<>();

    private JTextField txtCodigo;
    private JTextField txtNombre;
    private JTextField txtCategoria;
    private JTextField txtMarca;
    private JTextField txtSerie;
    private JTextField txtResponsable;
    private JTextField txtUbicacion;
    private JTextField txtFecha;
    private JComboBox<String> cbEstado;
    private JTextField txtBuscar;

    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public ControlActivosApp() {
        setTitle("Modelo de Control y Monitoreo de Activos en Campo");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("Control y Monitoreo de Activos en Campo", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(titulo, BorderLayout.NORTH);

        panelPrincipal.add(crearPanelFormulario(), BorderLayout.WEST);
        panelPrincipal.add(crearPanelTabla(), BorderLayout.CENTER);

        add(panelPrincipal, BorderLayout.CENTER);

        cargarDatosDemo();
        refrescarTabla(inventario);
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Registro de herramienta / activo"));
        panel.setPreferredSize(new Dimension(360, 600));

        txtCodigo = new JTextField();
        txtNombre = new JTextField();
        txtCategoria = new JTextField();
        txtMarca = new JTextField();
        txtSerie = new JTextField();
        txtResponsable = new JTextField();
        txtUbicacion = new JTextField();
        txtFecha = new JTextField(LocalDate.now().toString());
        cbEstado = new JComboBox<>(new String[]{"Disponible", "Asignado", "En mantenimiento", "Extraviado"});

        panel.add(crearCampo("Código del activo:", txtCodigo));
        panel.add(crearCampo("Nombre de herramienta:", txtNombre));
        panel.add(crearCampo("Categoría:", txtCategoria));
        panel.add(crearCampo("Marca:", txtMarca));
        panel.add(crearCampo("No. de serie:", txtSerie));
        panel.add(crearCampo("Responsable:", txtResponsable));
        panel.add(crearCampo("Ubicación actual:", txtUbicacion));
        panel.add(crearCampo("Fecha de registro (AAAA-MM-DD):", txtFecha));
        panel.add(crearCampo("Estado:", cbEstado));

        JButton btnRegistrar = new JButton("Registrar activo");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnActualizarEstado = new JButton("Actualizar estado seleccionado");
        JButton btnEliminar = new JButton("Eliminar seleccionado");

        btnRegistrar.addActionListener(this::registrarActivo);
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnActualizarEstado.addActionListener(e -> actualizarEstadoSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());

        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 8, 8));
        panelBotones.setBorder(new EmptyBorder(15, 0, 0, 0));
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnActualizarEstado);
        panelBotones.add(btnEliminar);

        panel.add(panelBotones);

        return panel;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Monitoreo de activos registrados"));

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        txtBuscar = new JTextField();
        JButton btnBuscar = new JButton("Buscar");
        JButton btnMostrarTodo = new JButton("Mostrar todo");

        btnBuscar.addActionListener(e -> buscarActivos());
        btnMostrarTodo.addActionListener(e -> refrescarTabla(inventario));

        panelSuperior.add(new JLabel("Buscar por código o nombre:"), BorderLayout.WEST);
        panelSuperior.add(txtBuscar, BorderLayout.CENTER);

        JPanel panelBuscarBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBuscarBtns.add(btnBuscar);
        panelBuscarBtns.add(btnMostrarTodo);
        panelSuperior.add(panelBuscarBtns, BorderLayout.EAST);

        String[] columnas = {
                "Código", "Nombre", "Categoría", "Marca", "Serie",
                "Responsable", "Ubicación", "Fecha", "Estado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(tabla);

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearCampo(String etiqueta, JComponent componente) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(5, 5, 5, 5));
        panel.add(new JLabel(etiqueta), BorderLayout.NORTH);
        panel.add(componente, BorderLayout.CENTER);
        return panel;
    }

    private void registrarActivo(ActionEvent e) {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String categoria = txtCategoria.getText().trim();
        String marca = txtMarca.getText().trim();
        String serie = txtSerie.getText().trim();
        String responsable = txtResponsable.getText().trim();
        String ubicacion = txtUbicacion.getText().trim();
        String fecha = txtFecha.getText().trim();
        String estado = cbEstado.getSelectedItem().toString();

        if (codigo.isEmpty() || nombre.isEmpty() || categoria.isEmpty() || responsable.isEmpty() || ubicacion.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Completa los campos obligatorios: código, nombre, categoría, responsable y ubicación.",
                    "Campos incompletos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (Activo a : inventario) {
            if (a.getCodigo().equalsIgnoreCase(codigo)) {
                JOptionPane.showMessageDialog(this,
                        "Ya existe un activo con ese código. Usa un código único.",
                        "Código duplicado",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        Activo activo = new Activo(codigo, nombre, categoria, marca, serie, responsable, ubicacion, fecha, estado);
        inventario.add(activo);
        refrescarTabla(inventario);
        limpiarFormulario();

        JOptionPane.showMessageDialog(this,
                "Activo registrado correctamente.",
                "Éxito",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtCategoria.setText("");
        txtMarca.setText("");
        txtSerie.setText("");
        txtResponsable.setText("");
        txtUbicacion.setText("");
        txtFecha.setText(LocalDate.now().toString());
        cbEstado.setSelectedIndex(0);
        txtCodigo.requestFocus();
    }

    private void buscarActivos() {
        String criterio = txtBuscar.getText().trim().toLowerCase();

        if (criterio.isEmpty()) {
            refrescarTabla(inventario);
            return;
        }

        List<Activo> resultados = new ArrayList<>();
        for (Activo a : inventario) {
            if (a.getCodigo().toLowerCase().contains(criterio) || a.getNombre().toLowerCase().contains(criterio)) {
                resultados.add(a);
            }
        }

        refrescarTabla(resultados);
    }

    private void actualizarEstadoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un activo de la tabla para actualizar su estado.",
                    "Sin selección",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigo = modeloTabla.getValueAt(fila, 0).toString();
        String nuevoEstado = JOptionPane.showInputDialog(this,
                "Escribe el nuevo estado:\nDisponible / Asignado / En mantenimiento / Extraviado",
                "Actualizar estado",
                JOptionPane.QUESTION_MESSAGE);

        if (nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            return;
        }

        for (Activo a : inventario) {
            if (a.getCodigo().equalsIgnoreCase(codigo)) {
                a.setEstado(nuevoEstado.trim());
                break;
            }
        }

        refrescarTabla(inventario);
        JOptionPane.showMessageDialog(this, "Estado actualizado correctamente.");
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un activo para eliminar.",
                    "Sin selección",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigo = modeloTabla.getValueAt(fila, 0).toString();
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que deseas eliminar el activo con código " + codigo + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            inventario.removeIf(a -> a.getCodigo().equalsIgnoreCase(codigo));
            refrescarTabla(inventario);
            JOptionPane.showMessageDialog(this, "Activo eliminado correctamente.");
        }
    }

    private void refrescarTabla(List<Activo> lista) {
        modeloTabla.setRowCount(0);
        for (Activo a : lista) {
            modeloTabla.addRow(new Object[]{
                    a.getCodigo(), a.getNombre(), a.getCategoria(), a.getMarca(), a.getSerie(),
                    a.getResponsable(), a.getUbicacion(), a.getFechaRegistro(), a.getEstado()
            });
        }
    }

    private void cargarDatosDemo() {
        inventario.add(new Activo("ACT-001", "Llave de torsión", "Herramienta manual", "RIDGID", "SR-9981", "Juan Pérez", "Pozo A-17", "2026-03-26", "Asignado"));
        inventario.add(new Activo("ACT-002", "Taladro industrial", "Herramienta eléctrica", "Bosch", "SR-8821", "Carlos Gómez", "Taller Central", "2026-03-26", "Disponible"));
        inventario.add(new Activo("ACT-003", "Detector de gas", "Seguridad", "Honeywell", "SR-6654", "Luis Méndez", "Plataforma Norte", "2026-03-26", "En mantenimiento"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new ControlActivosApp().setVisible(true);
        });
    }
}

class Activo {
    private String codigo;
    private String nombre;
    private String categoria;
    private String marca;
    private String serie;
    private String responsable;
    private String ubicacion;
    private String fechaRegistro;
    private String estado;

    public Activo(String codigo, String nombre, String categoria, String marca, String serie,
                  String responsable, String ubicacion, String fechaRegistro, String estado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.marca = marca;
        this.serie = serie;
        this.responsable = responsable;
        this.ubicacion = ubicacion;
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public String getMarca() { return marca; }
    public String getSerie() { return serie; }
    public String getResponsable() { return responsable; }
    public String getUbicacion() { return ubicacion; }
    public String getFechaRegistro() { return fechaRegistro; }
    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }
}
