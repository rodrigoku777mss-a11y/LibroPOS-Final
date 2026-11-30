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
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("La venta debe incluir al menos un libro.");
        }
        if (descuento < 0) {
            throw new IllegalArgumentException("El descuento no puede ser negativo.");
        }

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
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }
        if (venta.getIdUsuario() <= 0) {
            throw new IllegalArgumentException("Debe indicarse un usuario válido para registrar la venta.");
        }
        if (venta.getMetodoPago() == null || venta.getMetodoPago().trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicarse el método de pago.");
        }

        Usuario usuario = usuarioDAO.buscarPorId(venta.getIdUsuario());
        if (usuario == null || !usuario.isActivo()) {
            throw new IllegalArgumentException("El usuario que registra la venta no existe o está inactivo.");
        }

        if (venta.getIdCliente() != null && venta.getIdCliente() > 0) {
            Cliente cliente = clienteDAO.buscarPorId(venta.getIdCliente());
            if (cliente == null) {
                throw new IllegalArgumentException("El cliente especificado (ID " + venta.getIdCliente() + ") no existe.");
            }
        }

        calcularTotales(venta, detalles, descuento);

        for (DetalleVenta item : detalles) {
            Libro libro = libroDAO.buscarPorIsbn(item.getIsbn());
            if (libro == null || !libro.isActivo()) {
                throw new IllegalArgumentException("El libro con ISBN " + item.getIsbn() + " no está disponible.");
            }
            if (libro.getExistencia() < item.getCantidad()) {
                throw new IllegalArgumentException(
                    "Stock insuficiente para '" + libro.getTitulo() + "'. Disponible: "
                    + libro.getExistencia() + ", solicitado: " + item.getCantidad()
                );
            }
            if (item.getTituloLibro() == null || item.getTituloLibro().trim().isEmpty()) {
                item.setTituloLibro(libro.getTitulo());
            }
            if (item.getPrecioUnitario() <= 0) {
                item.setPrecioUnitario(libro.getPrecio());
            }
        }

        if (venta.getEstado() == null || venta.getEstado().trim().isEmpty()) {
            venta.setEstado("COMPLETADA");
        }
        if (venta.getFecha() == null) {
            venta.setFecha(new Date());
        }
        venta.setMetodoPago(venta.getMetodoPago().trim().toUpperCase());

        int idGenerado = ventaDAO.registrarVenta(venta, detalles);
        venta.setId(idGenerado);
        return idGenerado;
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}

