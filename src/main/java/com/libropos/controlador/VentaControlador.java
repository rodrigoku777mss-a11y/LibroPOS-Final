package com.libropos.controlador;

import com.libropos.modelo.DetalleVenta;
import com.libropos.modelo.Libro;
import com.libropos.modelo.Venta;
import com.libropos.servicio.VentaServicio;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VentaControlador {

    private final VentaServicio ventaServicio;
    private final List<DetalleVenta> carrito;

    public VentaControlador() {
        this.ventaServicio = new VentaServicio();
        this.carrito = new ArrayList<>();
    }

    public void agregarAlCarrito(String isbn, int cantidad) throws SQLException {
        Libro libro = ventaServicio.validarDisponibilidadYStock(isbn, cantidad);

        DetalleVenta existente = buscarEnCarrito(libro.getIsbn());
        if (existente != null) {
            int nuevaCantidad = existente.getCantidad() + cantidad;
            ventaServicio.validarDisponibilidadYStock(libro.getIsbn(), nuevaCantidad);
            existente.setCantidad(nuevaCantidad);
            return;
        }

        carrito.add(crearDetalleDesdeLibro(libro, cantidad));
    }

    public void quitarDelCarrito(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return;
        }
        carrito.removeIf(item -> item.getIsbn().equalsIgnoreCase(isbn.trim()));
    }

    public void limpiarCarrito() {
        carrito.clear();
    }

    public List<DetalleVenta> getCarrito() {
        return new ArrayList<>(carrito);
    }

    public Venta calcularResumen(double descuento, Integer idCliente, int idUsuario, String metodoPago) {
        Venta borrador = construirVenta(idUsuario, idCliente, metodoPago, "BORRADOR");
        ventaServicio.calcularTotales(borrador, carrito, descuento);
        return borrador;
    }

    public int confirmarVenta(int idUsuario, Integer idCliente, String metodoPago, double descuento) throws SQLException {
        Venta venta = construirVenta(idUsuario, idCliente, metodoPago, "COMPLETADA");
        int idVenta = ventaServicio.procesarVenta(venta, carrito, descuento);
        limpiarCarrito();
        return idVenta;
    }

    private DetalleVenta buscarEnCarrito(String isbn) {
        for (DetalleVenta item : carrito) {
            if (item.getIsbn().equalsIgnoreCase(isbn)) {
                return item;
            }
        }
        return null;
    }

    private DetalleVenta crearDetalleDesdeLibro(Libro libro, int cantidad) {
        DetalleVenta nuevoDetalle = new DetalleVenta();
        nuevoDetalle.setIsbn(libro.getIsbn());
        nuevoDetalle.setTituloLibro(libro.getTitulo());
        nuevoDetalle.setCantidad(cantidad);
        nuevoDetalle.setPrecioUnitario(libro.getPrecio());
        return nuevoDetalle;
    }

    private Venta construirVenta(int idUsuario, Integer idCliente, String metodoPago, String estado) {
        Venta venta = new Venta();
        venta.setIdUsuario(idUsuario);
        venta.setIdCliente(idCliente);
        venta.setFecha(new Date());
        venta.setMetodoPago(metodoPago);
        venta.setEstado(estado);
        return venta;
    }
}

