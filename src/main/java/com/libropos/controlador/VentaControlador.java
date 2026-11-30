package com.libropos.controlador;

import com.libropos.dao.LibroDAO;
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
    private final LibroDAO libroDAO;
    private final List<DetalleVenta> carrito;

    public VentaControlador() {
        this.ventaServicio = new VentaServicio();
        this.libroDAO = new LibroDAO();
        this.carrito = new ArrayList<>();
    }

    public void agregarAlCarrito(String isbn, int cantidad) throws SQLException {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el ISBN del libro.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
        }

        Libro libro = libroDAO.buscarPorIsbn(isbn.trim());
        if (libro == null || !libro.isActivo()) {
            throw new IllegalArgumentException("El libro con ISBN " + isbn.trim() + " no está disponible.");
        }

        for (DetalleVenta item : carrito) {
            if (item.getIsbn().equalsIgnoreCase(libro.getIsbn())) {
                int nuevaCantidad = item.getCantidad() + cantidad;
                if (nuevaCantidad > libro.getExistencia()) {
                    throw new IllegalArgumentException(
                        "Stock insuficiente para '" + libro.getTitulo() + "'. Disponible: "
                        + libro.getExistencia() + ", en carrito + nuevo: " + nuevaCantidad
                    );
                }
                item.setCantidad(nuevaCantidad);
                return;
            }
        }

        if (cantidad > libro.getExistencia()) {
            throw new IllegalArgumentException(
                "Stock insuficiente para '" + libro.getTitulo() + "'. Disponible: "
                + libro.getExistencia() + ", solicitado: " + cantidad
            );
        }

        DetalleVenta nuevoDetalle = new DetalleVenta();
        nuevoDetalle.setIsbn(libro.getIsbn());
        nuevoDetalle.setTituloLibro(libro.getTitulo());
        nuevoDetalle.setCantidad(cantidad);
        nuevoDetalle.setPrecioUnitario(libro.getPrecio());
        carrito.add(nuevoDetalle);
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
        Venta borrador = new Venta();
        borrador.setIdUsuario(idUsuario);
        borrador.setIdCliente(idCliente);
        borrador.setFecha(new Date());
        borrador.setMetodoPago(metodoPago);
        borrador.setEstado("BORRADOR");

        ventaServicio.calcularTotales(borrador, carrito, descuento);
        return borrador;
    }

    public int confirmarVenta(int idUsuario, Integer idCliente, String metodoPago, double descuento) throws SQLException {
        Venta venta = new Venta();
        venta.setIdUsuario(idUsuario);
        venta.setIdCliente(idCliente);
        venta.setFecha(new Date());
        venta.setMetodoPago(metodoPago);
        venta.setEstado("COMPLETADA");

        int idVenta = ventaServicio.procesarVenta(venta, carrito, descuento);
        limpiarCarrito();
        return idVenta;
    }
}


