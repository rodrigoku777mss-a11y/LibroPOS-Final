package com.libropos.vista;

import com.libropos.controlador.AuthControlador;
import com.libropos.controlador.CatalogoControlador;
import com.libropos.controlador.ClienteControlador;
import com.libropos.controlador.VentaControlador;
import com.libropos.modelo.Cliente;
import com.libropos.modelo.DetalleVenta;
import com.libropos.modelo.Libro;
import com.libropos.modelo.Usuario;
import com.libropos.modelo.Venta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class PrincipalVista extends JFrame {

    private final AuthControlador authControlador;
    private final VentaControlador ventaControlador;
    private final CatalogoControlador catalogoControlador;
    private final ClienteControlador clienteControlador;

    // Componentes Punto de Venta
    private JTextField txtBuscarVenta;
    private JTable tablaCatalogoVenta;
    private DefaultTableModel modeloCatalogoVenta;
    private JSpinner spnCantidad;
    private JTable tablaCarrito;
    private DefaultTableModel modeloCarrito;
    private JComboBox<ClienteItem> cmbClientes;
    private JComboBox<String> cmbMetodoPago;
    private JTextField txtDescuento;
    private JLabel lblSubtotal;
    private JLabel lblIva;
    private JLabel lblTotal;

    // Componentes Catálogo
    private JTable tablaCatalogoAdmin;
    private DefaultTableModel modeloCatalogoAdmin;
    private JTextField txtIsbn;
    private JTextField txtTitulo;
    private JTextField txtAutor;
    private JTextField txtEditorial;
    private JTextField txtPrecio;
    private JTextField txtExistencia;
    private JTextField txtExistenciaMin;

    // Componentes Clientes
    private JTable tablaClientes;
    private DefaultTableModel modeloClientes;
    private JTextField txtNombreCliente;
    private JTextField txtTelefonoCliente;
    private JTextField txtCorreoCliente;

    public PrincipalVista(AuthControlador authControlador) {
        this.authControlador = authControlador;
        this.ventaControlador = new VentaControlador();
        this.catalogoControlador = new CatalogoControlador();
        this.clienteControlador = new ClienteControlador();

        inicializarVentana();
        cargarDatosIniciales();
    }

    private void inicializarVentana() {
        Usuario actual = authControlador.getUsuarioActual();
        setTitle("LibroPOS - Punto de Venta");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 700);
        setLocationRelativeTo(null);

        JPanel contenedor = new JPanel(new BorderLayout());

        // Barra superior
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(new Color(30, 58, 95));
        barraSuperior.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JLabel lblMarca = new JLabel("LibroPOS  |  Gestión de Librería");
        lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblMarca.setForeground(Color.WHITE);

        JPanel panelSesion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panelSesion.setOpaque(false);

        JLabel lblUsuario = new JLabel("Usuario: " + actual.getNombre() + " (" + actual.getRol() + ")");
        lblUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUsuario.setForeground(new Color(226, 232, 240));

        JButton btnCerrarSesion = crearBotonSolido("Cerrar Sesión", new Color(185, 28, 28), Color.WHITE);
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        panelSesion.add(lblUsuario);
        panelSesion.add(btnCerrarSesion);

        barraSuperior.add(lblMarca, BorderLayout.WEST);
        barraSuperior.add(panelSesion, BorderLayout.EAST);

        // Pestañas principales
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));

        pestanas.addTab("Punto de Venta", crearPanelPuntoVenta());
        if (authControlador.esAdministrador()) {
            pestanas.addTab("Catálogo de Libros", crearPanelCatalogo());
        }
        pestanas.addTab("Clientes", crearPanelClientes());

        contenedor.add(barraSuperior, BorderLayout.NORTH);
        contenedor.add(pestanas, BorderLayout.CENTER);
        setContentPane(contenedor);
    }

    private JButton crearBotonSolido(String texto, Color fondo, Color colorTexto) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(isEnabled() ? getBackground() : getBackground().darker());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        boton.setBackground(fondo);
        boton.setForeground(colorTexto);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

   
    // PESTAÑA 1: PUNTO DE VENTA
    
    private JPanel crearPanelPuntoVenta() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Izquierda: Búsqueda y selección de libros
        JPanel panelIzquierdo = new JPanel(new BorderLayout(8, 8));
        panelIzquierdo.setBorder(BorderFactory.createTitledBorder("1. Selección de Libros"));

        JPanel barraBusqueda = new JPanel(new BorderLayout(6, 6));
        txtBuscarVenta = new JTextField();
        txtBuscarVenta.setToolTipText("Buscar por título o ISBN...");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnTodos = new JButton("Ver Todos");

        btnBuscar.addActionListener(e -> filtrarLibrosVenta());
        txtBuscarVenta.addActionListener(e -> filtrarLibrosVenta());
        btnTodos.addActionListener(e -> {
            txtBuscarVenta.setText("");
            recargarCatalogo();
        });

        JPanel botonesBusqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        botonesBusqueda.add(btnBuscar);
        botonesBusqueda.add(btnTodos);

        barraBusqueda.add(new JLabel("Título / ISBN:"), BorderLayout.WEST);
        barraBusqueda.add(txtBuscarVenta, BorderLayout.CENTER);
        barraBusqueda.add(botonesBusqueda, BorderLayout.EAST);

        modeloCatalogoVenta = new DefaultTableModel(new String[]{"ISBN", "Título", "Autor", "Precio", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaCatalogoVenta = new JTable(modeloCatalogoVenta);
        tablaCatalogoVenta.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCatalogoVenta.setRowHeight(24);

        JPanel panelAgregar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        panelAgregar.add(new JLabel("Cantidad:"));
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        spnCantidad.setPreferredSize(new Dimension(65, 28));
        panelAgregar.add(spnCantidad);

        JButton btnAgregarCarrito = crearBotonSolido("Agregar al Carrito", new Color(21, 128, 61), Color.WHITE);
        btnAgregarCarrito.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAgregarCarrito.addActionListener(e -> agregarSeleccionAlCarrito());
        panelAgregar.add(btnAgregarCarrito);

        panelIzquierdo.add(barraBusqueda, BorderLayout.NORTH);
        panelIzquierdo.add(new JScrollPane(tablaCatalogoVenta), BorderLayout.CENTER);
        panelIzquierdo.add(panelAgregar, BorderLayout.SOUTH);

        // Derecha: Carrito y cobro
        JPanel panelDerecho = new JPanel(new BorderLayout(8, 8));
        panelDerecho.setBorder(BorderFactory.createTitledBorder("2. Carrito de Venta y Cobro"));

        modeloCarrito = new DefaultTableModel(new String[]{"ISBN", "Libro", "Cant.", "P. Unit.", "Importe"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaCarrito = new JTable(modeloCarrito);
        tablaCarrito.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCarrito.setRowHeight(24);

        JPanel panelAccionesCarrito = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnQuitar = new JButton("Quitar Seleccionado");
        JButton btnVaciar = new JButton("Vaciar Carrito");
        btnQuitar.addActionListener(e -> quitarSeleccionDelCarrito());
        btnVaciar.addActionListener(e -> {
            ventaControlador.limpiarCarrito();
            refrescarTablaCarrito();
        });
        panelAccionesCarrito.add(btnQuitar);
        panelAccionesCarrito.add(btnVaciar);

        JPanel centroDerecho = new JPanel(new BorderLayout(4, 4));
        centroDerecho.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        centroDerecho.add(panelAccionesCarrito, BorderLayout.SOUTH);

        JPanel panelCobro = new JPanel(new GridBagLayout());
        panelCobro.setBorder(BorderFactory.createEmptyBorder(8, 6, 4, 6));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbClientes = new JComboBox<>();
        cmbMetodoPago = new JComboBox<>(new String[]{"EFECTIVO", "TARJETA", "TRANSFERENCIA"});
        txtDescuento = new JTextField("0.00");
        txtDescuento.addActionListener(e -> actualizarTotalesVisuales());

        JButton btnRecalcular = new JButton("Aplicar Desc.");
        btnRecalcular.addActionListener(e -> actualizarTotalesVisuales());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        panelCobro.add(new JLabel("Cliente:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 0.7;
        panelCobro.add(cmbClientes, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        panelCobro.add(new JLabel("Método Pago:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weightx = 0.7;
        panelCobro.add(cmbMetodoPago, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        panelCobro.add(new JLabel("Descuento ($):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.45;
        panelCobro.add(txtDescuento, gbc);
        gbc.gridx = 2; gbc.gridy = 2; gbc.weightx = 0.25;
        panelCobro.add(btnRecalcular, gbc);

        lblSubtotal = new JLabel("Subtotal: $0.00");
        lblIva = new JLabel("IVA (16%): $0.00");
        lblTotal = new JLabel("TOTAL: $0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTotal.setForeground(new Color(22, 101, 52));

        JPanel panelTotales = new JPanel(new GridLayout(3, 1, 2, 2));
        panelTotales.add(lblSubtotal);
        panelTotales.add(lblIva);
        panelTotales.add(lblTotal);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        panelCobro.add(panelTotales, gbc);

        JButton btnConfirmarVenta = crearBotonSolido("Confirmar y Cobrar Venta", new Color(29, 78, 216), Color.WHITE);
        btnConfirmarVenta.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConfirmarVenta.setPreferredSize(new Dimension(200, 38));
        btnConfirmarVenta.addActionListener(e -> procesarVentaUI());

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 3;
        panelCobro.add(btnConfirmarVenta, gbc);

        panelDerecho.add(centroDerecho, BorderLayout.CENTER);
        panelDerecho.add(panelCobro, BorderLayout.SOUTH);

        panel.add(panelIzquierdo);
        panel.add(panelDerecho);
        return panel;
    }

    
    // PESTAÑA 2: CATÁLOGO DE LIBROS (ADMIN)

    private JPanel crearPanelCatalogo() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        modeloCatalogoAdmin = new DefaultTableModel(
            new String[]{"ISBN", "Título", "Autor", "Editorial", "Precio", "Existencia", "Mínimo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaCatalogoAdmin = new JTable(modeloCatalogoAdmin);
        tablaCatalogoAdmin.setRowHeight(24);
        tablaCatalogoAdmin.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaCatalogoAdmin.getSelectedRow() != -1) {
                int fila = tablaCatalogoAdmin.getSelectedRow();
                txtIsbn.setText(modeloCatalogoAdmin.getValueAt(fila, 0).toString());
                txtTitulo.setText(modeloCatalogoAdmin.getValueAt(fila, 1).toString());
                txtAutor.setText(String.valueOf(modeloCatalogoAdmin.getValueAt(fila, 2)));
                txtEditorial.setText(String.valueOf(modeloCatalogoAdmin.getValueAt(fila, 3)));
                txtPrecio.setText(modeloCatalogoAdmin.getValueAt(fila, 4).toString());
                txtExistencia.setText(modeloCatalogoAdmin.getValueAt(fila, 5).toString());
                txtExistenciaMin.setText(modeloCatalogoAdmin.getValueAt(fila, 6).toString());
            }
        });

        JPanel panelForm = new JPanel(new GridLayout(4, 4, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Gestión de Libro"));

        txtIsbn = new JTextField();
        txtTitulo = new JTextField();
        txtAutor = new JTextField();
        txtEditorial = new JTextField();
        txtPrecio = new JTextField();
        txtExistencia = new JTextField();
        txtExistenciaMin = new JTextField("2");

        panelForm.add(new JLabel("ISBN:"));
        panelForm.add(txtIsbn);
        panelForm.add(new JLabel("Título:"));
        panelForm.add(txtTitulo);
        panelForm.add(new JLabel("Autor:"));
        panelForm.add(txtAutor);
        panelForm.add(new JLabel("Editorial:"));
        panelForm.add(txtEditorial);
        panelForm.add(new JLabel("Precio ($):"));
        panelForm.add(txtPrecio);
        panelForm.add(new JLabel("Existencia:"));
        panelForm.add(txtExistencia);
        panelForm.add(new JLabel("Existencia Mínima:"));
        panelForm.add(txtExistenciaMin);

        JButton btnGuardarLibro = crearBotonSolido("Registrar Nuevo", new Color(21, 128, 61), Color.WHITE);
        JButton btnActualizarLibro = crearBotonSolido("Actualizar Seleccionado", new Color(29, 78, 216), Color.WHITE);
        JButton btnLimpiarLibro = new JButton("Limpiar");

        btnGuardarLibro.addActionListener(e -> guardarLibroUI(false));
        btnActualizarLibro.addActionListener(e -> guardarLibroUI(true));
        btnLimpiarLibro.addActionListener(e -> limpiarFormularioLibro());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        panelBotones.add(btnLimpiarLibro);
        panelBotones.add(btnGuardarLibro);
        panelBotones.add(btnActualizarLibro);

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(panelForm, BorderLayout.CENTER);
        sur.add(panelBotones, BorderLayout.SOUTH);

        panel.add(new JScrollPane(tablaCatalogoAdmin), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    
    // PESTAÑA 3: CLIENTES
    
    private JPanel crearPanelClientes() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        modeloClientes = new DefaultTableModel(new String[]{"ID", "Nombre", "Teléfono", "Correo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaClientes = new JTable(modeloClientes);
        tablaClientes.setRowHeight(24);

        JPanel panelForm = new JPanel(new GridLayout(1, 6, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Registrar Nuevo Cliente"));

        txtNombreCliente = new JTextField();
        txtTelefonoCliente = new JTextField();
        txtCorreoCliente = new JTextField();

        panelForm.add(new JLabel("Nombre:"));
        panelForm.add(txtNombreCliente);
        panelForm.add(new JLabel("Teléfono:"));
        panelForm.add(txtTelefonoCliente);
        panelForm.add(new JLabel("Correo:"));
        panelForm.add(txtCorreoCliente);

        JButton btnRegistrarCliente = crearBotonSolido("Guardar Cliente", new Color(29, 78, 216), Color.WHITE);
        btnRegistrarCliente.addActionListener(e -> registrarClienteUI());

        JPanel sur = new JPanel(new BorderLayout(8, 8));
        sur.add(panelForm, BorderLayout.CENTER);
        sur.add(btnRegistrarCliente, BorderLayout.EAST);

        panel.add(new JScrollPane(tablaClientes), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    
    // LÓGICA DE INTERACCIÓN CON CONTROLADORES
    
    private void cargarDatosIniciales() {
        recargarCatalogo();
        recargarClientes();
    }

    private void recargarCatalogo() {
        try {
            List<Libro> libros = catalogoControlador.listarLibrosActivos();
            modeloCatalogoVenta.setRowCount(0);
            if (modeloCatalogoAdmin != null) {
                modeloCatalogoAdmin.setRowCount(0);
            }
            for (Libro l : libros) {
                modeloCatalogoVenta.addRow(new Object[]{
                    l.getIsbn(), l.getTitulo(), l.getAutor(), l.getPrecio(), l.getExistencia()
                });
                if (modeloCatalogoAdmin != null) {
                    modeloCatalogoAdmin.addRow(new Object[]{
                        l.getIsbn(), l.getTitulo(), l.getAutor(), l.getEditorial(),
                        l.getPrecio(), l.getExistencia(), l.getExistenciaMinima()
                    });
                }
            }
        } catch (SQLException ex) {
            mostrarError("Error al cargar el catálogo: " + ex.getMessage());
        }
    }

    private void filtrarLibrosVenta() {
        String criterio = txtBuscarVenta.getText().trim();
        if (criterio.isEmpty()) {
            recargarCatalogo();
            return;
        }
        try {
            modeloCatalogoVenta.setRowCount(0);
            Libro porIsbn = catalogoControlador.buscarPorIsbn(criterio);
            if (porIsbn != null && porIsbn.isActivo()) {
                modeloCatalogoVenta.addRow(new Object[]{
                    porIsbn.getIsbn(), porIsbn.getTitulo(), porIsbn.getAutor(),
                    porIsbn.getPrecio(), porIsbn.getExistencia()
                });
                return;
            }
            List<Libro> coincidencias = catalogoControlador.buscarPorTitulo(criterio);
            for (Libro l : coincidencias) {
                modeloCatalogoVenta.addRow(new Object[]{
                    l.getIsbn(), l.getTitulo(), l.getAutor(), l.getPrecio(), l.getExistencia()
                });
            }
        } catch (SQLException ex) {
            mostrarError("Error al buscar libros: " + ex.getMessage());
        }
    }

    private void recargarClientes() {
        try {
            List<Cliente> clientes = clienteControlador.listarClientes();
            modeloClientes.setRowCount(0);
            cmbClientes.removeAllItems();
            cmbClientes.addItem(new ClienteItem(null, "Público en General"));

            for (Cliente c : clientes) {
                modeloClientes.addRow(new Object[]{
                    c.getId(), c.getNombre(), c.getTelefono(), c.getEmail()
                });
                cmbClientes.addItem(new ClienteItem(c.getId(), c.getId() + " - " + c.getNombre()));
            }
        } catch (SQLException ex) {
            mostrarError("Error al cargar clientes: " + ex.getMessage());
        }
    }

    private void agregarSeleccionAlCarrito() {
        int fila = tablaCatalogoVenta.getSelectedRow();
        if (fila == -1) {
            mostrarAdvertencia("Seleccione un libro de la tabla primero.");
            return;
        }
        String isbn = modeloCatalogoVenta.getValueAt(fila, 0).toString();
        int cantidad = (Integer) spnCantidad.getValue();

        try {
            ventaControlador.agregarAlCarrito(isbn, cantidad);
            spnCantidad.setValue(1);
            refrescarTablaCarrito();
        } catch (IllegalArgumentException ex) {
            mostrarAdvertencia(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error al agregar libro: " + ex.getMessage());
        }
    }

    private void quitarSeleccionDelCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila == -1) {
            mostrarAdvertencia("Seleccione un artículo del carrito para quitarlo.");
            return;
        }
        String isbn = modeloCarrito.getValueAt(fila, 0).toString();
        ventaControlador.quitarDelCarrito(isbn);
        refrescarTablaCarrito();
    }

    private void refrescarTablaCarrito() {
        modeloCarrito.setRowCount(0);
        for (DetalleVenta item : ventaControlador.getCarrito()) {
            double importe = Math.round(item.getCantidad() * item.getPrecioUnitario() * 100.0) / 100.0;
            modeloCarrito.addRow(new Object[]{
                item.getIsbn(), item.getTituloLibro(), item.getCantidad(), item.getPrecioUnitario(), importe
            });
        }
        actualizarTotalesVisuales();
    }

    private void actualizarTotalesVisuales() {
        if (ventaControlador.getCarrito().isEmpty()) {
            lblSubtotal.setText("Subtotal: $0.00");
            lblIva.setText("IVA (16%): $0.00");
            lblTotal.setText("TOTAL: $0.00");
            return;
        }
        try {
            double descuento = leerDescuento();
            ClienteItem clienteSel = (ClienteItem) cmbClientes.getSelectedItem();
            Integer idCliente = (clienteSel != null) ? clienteSel.id : null;
            String metodo = (String) cmbMetodoPago.getSelectedItem();

            Venta resumen = ventaControlador.calcularResumen(
                descuento, idCliente, authControlador.getUsuarioActual().getId(), metodo
            );
            lblSubtotal.setText(String.format("Subtotal: $%.2f", resumen.getSubtotal()));
            lblIva.setText(String.format("IVA (16%%): $%.2f", resumen.getIva()));
            lblTotal.setText(String.format("TOTAL: $%.2f", resumen.getTotal()));
        } catch (IllegalArgumentException ex) {
            mostrarAdvertencia(ex.getMessage());
        }
    }

    private void procesarVentaUI() {
        if (ventaControlador.getCarrito().isEmpty()) {
            mostrarAdvertencia("El carrito está vacío.");
            return;
        }
        try {
            double descuento = leerDescuento();
            ClienteItem clienteSel = (ClienteItem) cmbClientes.getSelectedItem();
            Integer idCliente = (clienteSel != null) ? clienteSel.id : null;
            String metodo = (String) cmbMetodoPago.getSelectedItem();
            int idUsuario = authControlador.getUsuarioActual().getId();

            int idVenta = ventaControlador.confirmarVenta(idUsuario, idCliente, metodo, descuento);
            JOptionPane.showMessageDialog(
                this,
                "¡Venta registrada correctamente!\nFolio de venta: #" + idVenta,
                "Venta Completada",
                JOptionPane.INFORMATION_MESSAGE
            );

            txtDescuento.setText("0.00");
            refrescarTablaCarrito();
            recargarCatalogo();
        } catch (IllegalArgumentException ex) {
            mostrarAdvertencia(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error al procesar la venta: " + ex.getMessage());
        }
    }

    private void guardarLibroUI(boolean esActualizacion) {
        try {
            String isbn = txtIsbn.getText();
            String titulo = txtTitulo.getText();
            String autor = txtAutor.getText();
            String editorial = txtEditorial.getText();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int existencia = Integer.parseInt(txtExistencia.getText().trim());
            int min = Integer.parseInt(txtExistenciaMin.getText().trim());

            if (esActualizacion) {
                catalogoControlador.actualizarLibro(isbn, titulo, autor, editorial, precio, existencia, min, true);
                JOptionPane.showMessageDialog(this, "Libro actualizado correctamente.");
            } else {
                catalogoControlador.registrarLibro(isbn, titulo, autor, editorial, precio, existencia, min);
                JOptionPane.showMessageDialog(this, "Libro registrado correctamente.");
            }
            limpiarFormularioLibro();
            recargarCatalogo();
        } catch (NumberFormatException ex) {
            mostrarAdvertencia("Verifique que Precio, Existencia y Existencia Mínima sean valores numéricos válidos.");
        } catch (IllegalArgumentException ex) {
            mostrarAdvertencia(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error al guardar libro: " + ex.getMessage());
        }
    }

    private void limpiarFormularioLibro() {
        txtIsbn.setText("");
        txtTitulo.setText("");
        txtAutor.setText("");
        txtEditorial.setText("");
        txtPrecio.setText("");
        txtExistencia.setText("");
        txtExistenciaMin.setText("2");
        tablaCatalogoAdmin.clearSelection();
    }
    

    private void registrarClienteUI() {
        try {
            int idGenerado = clienteControlador.registrarCliente(
                txtNombreCliente.getText(),
                txtTelefonoCliente.getText(),
                txtCorreoCliente.getText()
            );
            JOptionPane.showMessageDialog(this, "Cliente registrado con ID: " + idGenerado);
            txtNombreCliente.setText("");
            txtTelefonoCliente.setText("");
            txtCorreoCliente.setText("");
            recargarClientes();
        } catch (IllegalArgumentException ex) {
            mostrarAdvertencia(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error al registrar cliente: " + ex.getMessage());
        }
    }

    private double leerDescuento() {
        try {
            return Double.parseDouble(txtDescuento.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El descuento debe ser un número válido.");
        }
    }

    private void cerrarSesion() {
        authControlador.cerrarSesion();
        new LoginVista().setVisible(true);
        dispose();
    }

    private void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class ClienteItem {
        final Integer id;
        final String etiqueta;

        ClienteItem(Integer id, String etiqueta) {
            this.id = id;
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }
}

