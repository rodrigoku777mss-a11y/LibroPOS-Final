package com.libropos.servicio;

import com.libropos.dao.ClienteDAO;
import com.libropos.dao.LibroDAO;
import com.libropos.dao.UsuarioDAO;
import com.libropos.dao.VentaDAO;
import com.libropos.modelo.Cliente;
import com.libropos.modelo.DetalleVenta;
import com.libropos.modelo.Libro;
import com.libropos.modelo.Usuario;
import com.libropos.modelo.Venta;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class VentaServicio {

    private static final double TASA_IVA = 0.16;
    private static final String ESTADO_POR_DEFECTO = "COMPLETADA";

    private final LibroDAO libroDAO;
    private final UsuarioDAO usuarioDAO;
    private final ClienteDAO clienteDAO;
    private final VentaDAO ventaDAO;

    public VentaServicio() {
        this.libroDAO = new LibroDAO();
        this.usuarioDAO = new UsuarioDAO();
        this.clienteDAO = new ClienteDAO();
        this.ventaDAO = new VentaDAO();
    }

    public void calcularTotales(Venta venta, List<DetalleVenta> detalles, double descuento) {
        validarEntradasCalculo(venta, detalles, descuento);

        double subtotal = calcularSubtotal(detalles);
        double descuentoAplicado = Math.min(descuento, subtotal);
        double baseImponible = subtotal - descuentoAplicado;
        double iva = baseImponible * TASA_IVA;
        double total = baseImponible + iva;

        venta.setSubtotal(redondear(subtotal));
        venta.setDescuento(redondear(descuentoAplicado));
        venta.setIva(redondear(iva));
        venta.setTotal(redondear(total));
    }

    public int procesarVenta(Venta venta, List<DetalleVenta> detalles, double descuento) throws SQLException {
        validarCabeceraVenta(venta);
        validarUsuarioActivo(venta.getIdUsuario());
        validarClienteSiExiste(venta.getIdCliente());

        calcularTotales(venta, detalles, descuento);
        validarYCompletarDetalles(detalles);
        prepararVentaParaRegistro(venta);

        int idGenerado = ventaDAO.registrarVenta(venta, detalles);
        venta.setId(idGenerado);
        return idGenerado;
    }

    public Libro validarDisponibilidadYStock(String isbn, int cantidadSolicitada) throws SQLException {
        if (esTextoVacio(isbn)) {
            throw new IllegalArgumentException("Debe indicar el ISBN del libro.");
        }
        if (cantidadSolicitada <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
        }

        Libro libro = libroDAO.buscarPorIsbn(isbn.trim());
        if (libro == null || !libro.isActivo()) {
            throw new IllegalArgumentException("El libro con ISBN " + isbn.trim() + " no está disponible.");
        }
        if (libro.getExistencia() < cantidadSolicitada) {
            throw new IllegalArgumentException(
                "Stock insuficiente para '" + libro.getTitulo() + "'. Disponible: "
                + libro.getExistencia() + ", solicitado: " + cantidadSolicitada
            );
        }
        return libro;
    }

    private void validarEntradasCalculo(Venta venta, List<DetalleVenta> detalles, double descuento) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("La venta debe incluir al menos un libro.");
        }
        if (descuento < 0) {
            throw new IllegalArgumentException("El descuento no puede ser negativo.");
        }
    }

    private double calcularSubtotal(List<DetalleVenta> detalles) {
        double subtotal = 0.0;
        for (DetalleVenta item : detalles) {
            if (item.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad de cada libro debe ser mayor a 0.");
            }
            if (item.getPrecioUnitario() < 0) {
                throw new IllegalArgumentException("El precio unitario no puede ser negativo.");
            }
            subtotal += item.getCantidad() * item.getPrecioUnitario();
        }
        return subtotal;
    }

    private void validarCabeceraVenta(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }
        if (venta.getIdUsuario() <= 0) {
            throw new IllegalArgumentException("Debe indicarse un usuario válido para registrar la venta.");
        }
        if (esTextoVacio(venta.getMetodoPago())) {
            throw new IllegalArgumentException("Debe indicarse el método de pago.");
        }
    }

    private void validarUsuarioActivo(int idUsuario) throws SQLException {
        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario == null || !usuario.isActivo()) {
            throw new IllegalArgumentException("El usuario que registra la venta no existe o está inactivo.");
        }
    }

    private void validarClienteSiExiste(Integer idCliente) throws SQLException {
        if (idCliente != null && idCliente > 0) {
            Cliente cliente = clienteDAO.buscarPorId(idCliente);
            if (cliente == null) {
                throw new IllegalArgumentException("El cliente especificado (ID " + idCliente + ") no existe.");
            }
        }
    }

    private void validarYCompletarDetalles(List<DetalleVenta> detalles) throws SQLException {
        for (DetalleVenta item : detalles) {
            Libro libro = validarDisponibilidadYStock(item.getIsbn(), item.getCantidad());
            if (esTextoVacio(item.getTituloLibro())) {
                item.setTituloLibro(libro.getTitulo());
            }
            if (item.getPrecioUnitario() <= 0) {
                item.setPrecioUnitario(libro.getPrecio());
            }
        }
    }

    private void prepararVentaParaRegistro(Venta venta) {
        if (esTextoVacio(venta.getEstado())) {
            venta.setEstado(ESTADO_POR_DEFECTO);
        }
        if (venta.getFecha() == null) {
            venta.setFecha(new Date());
        }
        venta.setMetodoPago(venta.getMetodoPago().trim().toUpperCase());
    }

    private boolean esTextoVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}


