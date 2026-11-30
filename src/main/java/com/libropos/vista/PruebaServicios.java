package com.libropos.vista;

import com.libropos.dao.LibroDAO;
import com.libropos.modelo.Cliente;
import com.libropos.modelo.DetalleVenta;
import com.libropos.modelo.Libro;
import com.libropos.modelo.Usuario;
import com.libropos.modelo.Venta;
import com.libropos.servicio.AuthServicio;
import com.libropos.servicio.CatalogoServicio;
import com.libropos.servicio.ClienteServicio;
import com.libropos.servicio.VentaServicio;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PruebaServicios {

    public static void main(String[] args) {
        System.out.println("=== PRUEBA INTEGRAL DE CAPA DE SERVICIOS (LibroPOS) ===");

        AuthServicio authServicio = new AuthServicio();
        CatalogoServicio catalogoServicio = new CatalogoServicio();
        ClienteServicio clienteServicio = new ClienteServicio();
        VentaServicio ventaServicio = new VentaServicio();
        LibroDAO libroDAO = new LibroDAO();

        try {
            // 1. Probar inicio de sesión (ajusta usuario y contraseña si usas otro en tu BD)
            System.out.println("\n[1] Probando AuthServicio.iniciarSesion...");
            Usuario sesion = authServicio.iniciarSesion("admin", "1234");
            System.out.println("Login exitoso -> " + sesion.getNombre()
                    + " | Rol: " + sesion.getRol()
                    + " | Es Admin: " + authServicio.esAdministrador(sesion));

            // 2. Probar consulta de catálogo activo
            System.out.println("\n[2] Probando CatalogoServicio.listarLibrosActivos...");
            List<Libro> activos = catalogoServicio.listarLibrosActivos();
            System.out.println("Libros activos encontrados: " + activos.size());
            if (activos.isEmpty()) {
                System.out.println("No hay libros activos en la tabla 'libro'. Agrega al menos uno en BD para probar ventas.");
                return;
            }
            for (Libro l : activos) {
                System.out.println("  - ISBN: " + l.getIsbn()
                        + " | Título: " + l.getTitulo()
                        + " | Precio: $" + l.getPrecio()
                        + " | Stock: " + l.getExistencia());
            }

            // 3. Probar listado de clientes
            System.out.println("\n[3] Probando ClienteServicio.listarClientes...");
            List<Cliente> clientes = clienteServicio.listarClientes();
            System.out.println("Clientes registrados: " + clientes.size());

            // 4. Probar cálculo de totales y procesamiento de venta con el primer libro con stock
            Libro libroPrueba = null;
            for (Libro l : activos) {
                if (l.getExistencia() >= 1) {
                    libroPrueba = l;
                    break;
                }
            }

            if (libroPrueba != null) {
                System.out.println("\n[4] Probando VentaServicio.procesarVenta con ISBN " + libroPrueba.getIsbn() + "...");
                DetalleVenta detalle = new DetalleVenta();
                detalle.setIsbn(libroPrueba.getIsbn());
                detalle.setTituloLibro(libroPrueba.getTitulo());
                detalle.setCantidad(1);
                detalle.setPrecioUnitario(libroPrueba.getPrecio());

                List<DetalleVenta> detalles = new ArrayList<>();
                detalles.add(detalle);

                Venta venta = new Venta();
                venta.setIdUsuario(sesion.getId());
                venta.setIdCliente(clientes.isEmpty() ? null : clientes.get(0).getId());
                venta.setFecha(new Date());
                venta.setMetodoPago("EFECTIVO");
                venta.setEstado("COMPLETADA");

                double descuentoPrueba = 0.0;
                ventaServicio.calcularTotales(venta, detalles, descuentoPrueba);
                System.out.println("Cálculo previo -> Subtotal: $" + venta.getSubtotal()
                        + " | IVA (16%): $" + venta.getIva()
                        + " | Total: $" + venta.getTotal());

                int idVenta = ventaServicio.procesarVenta(venta, detalles, descuentoPrueba);
                Libro libroActualizado = libroDAO.buscarPorIsbn(libroPrueba.getIsbn());
                System.out.println("Venta registrada con ID: " + idVenta
                        + " | Nuevo stock de '" + libroActualizado.getTitulo() + "': " + libroActualizado.getExistencia());
            } else {
                System.out.println("\n[4] Ningún libro activo tiene existencia >= 1 para simular venta.");
            }

            // 5. Probar validación de regla de negocio (cantidad mayor a existencia disponible)
            if (libroPrueba != null) {
                System.out.println("\n[5] Probando validación de stock insuficiente...");
                DetalleVenta detalleExcesivo = new DetalleVenta();
                detalleExcesivo.setIsbn(libroPrueba.getIsbn());
                detalleExcesivo.setTituloLibro(libroPrueba.getTitulo());
                detalleExcesivo.setCantidad(libroPrueba.getExistencia() + 999);
                detalleExcesivo.setPrecioUnitario(libroPrueba.getPrecio());

                List<DetalleVenta> carritoExcesivo = new ArrayList<>();
                carritoExcesivo.add(detalleExcesivo);

                Venta ventaInvalida = new Venta();
                ventaInvalida.setIdUsuario(sesion.getId());
                ventaInvalida.setFecha(new Date());
                ventaInvalida.setMetodoPago("EFECTIVO");
                ventaInvalida.setEstado("COMPLETADA");

                try {
                    ventaServicio.procesarVenta(ventaInvalida, carritoExcesivo, 0.0);
                    System.out.println("ADVERTENCIA: No bloqueó el exceso de stock.");
                } catch (IllegalArgumentException ex) {
                    System.out.println("Validación correcta -> Bloqueó la venta: " + ex.getMessage());
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL durante la prueba de servicios: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.err.println("Error de validación en servicio: " + e.getMessage());
        }
    }
}


