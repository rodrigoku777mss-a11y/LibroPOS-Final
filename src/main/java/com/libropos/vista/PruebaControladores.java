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
import java.sql.SQLException;
import java.util.List;

public class PruebaControladores {

    public static void main(String[] args) {
        System.out.println("=== PRUEBA RAPIDA DE CONTROLADORES (LibroPOS) ===");

        AuthControlador authCtrl = new AuthControlador();
        CatalogoControlador catalogoCtrl = new CatalogoControlador();
        ClienteControlador clienteCtrl = new ClienteControlador();
        VentaControlador ventaCtrl = new VentaControlador();

        try {
            // 1. AuthControlador: iniciar sesion y verificar estado
            System.out.println("\n[1] AuthControlador -> iniciarSesion...");
            Usuario usuario = authCtrl.iniciarSesion("admin", "1234");
            System.out.println("Sesion activa: " + authCtrl.haySesionActiva()
                    + " | Usuario: " + usuario.getNombre()
                    + " | Rol: " + usuario.getRol()
                    + " | Admin: " + authCtrl.esAdministrador());

            // 2. CatalogoControlador: listar activos y buscar por titulo
            System.out.println("\n[2] CatalogoControlador -> listarLibrosActivos y buscarPorTitulo...");
            List<Libro> libros = catalogoCtrl.listarLibrosActivos();
            System.out.println("Libros activos: " + libros.size());
            if (libros.isEmpty()) {
                System.out.println("No hay libros activos para probar el carrito.");
                return;
            }

            List<Libro> busqueda = catalogoCtrl.buscarPorTitulo("Clean");
            System.out.println("Resultados con 'Clean': " + busqueda.size());

            // 3. ClienteControlador: listar clientes y buscar primero si existe
            System.out.println("\n[3] ClienteControlador -> listarClientes...");
            List<Cliente> clientes = clienteCtrl.listarClientes();
            System.out.println("Clientes activos: " + clientes.size());
            Integer idCliente = null;
            if (!clientes.isEmpty()) {
                Cliente primerCliente = clienteCtrl.buscarPorId(clientes.get(0).getId());
                if (primerCliente != null) {
                    idCliente = primerCliente.getId();
                    System.out.println("Cliente seleccionado para venta: " + primerCliente.getNombre() + " (ID " + idCliente + ")");
                }
            }

            // 4. VentaControlador: agregar al carrito, calcular resumen y confirmar venta
            Libro libroVenta = null;
            for (Libro l : libros) {
                if (l.getExistencia() >= 1) {
                    libroVenta = l;
                    break;
                }
            }

            if (libroVenta != null) {
                System.out.println("\n[4] VentaControlador -> agregarAlCarrito, calcularResumen y confirmarVenta...");
                ventaCtrl.agregarAlCarrito(libroVenta.getIsbn(), 1);
                List<DetalleVenta> carritoActual = ventaCtrl.getCarrito();
                System.out.println("Articulos en carrito: " + carritoActual.size());

                Venta resumen = ventaCtrl.calcularResumen(0.0, idCliente, usuario.getId(), "EFECTIVO");
                System.out.println("Resumen -> Subtotal: $" + resumen.getSubtotal()
                        + " | IVA: $" + resumen.getIva()
                        + " | Total: $" + resumen.getTotal());

                int idVentaGenerada = ventaCtrl.confirmarVenta(usuario.getId(), idCliente, "EFECTIVO", 0.0);
                System.out.println("Venta confirmada con ID: " + idVentaGenerada
                        + " | Carrito tras confirmar: " + ventaCtrl.getCarrito().size() + " elementos");

                Libro libroRefrescado = catalogoCtrl.buscarPorIsbn(libroVenta.getIsbn());
                System.out.println("Stock actualizado de '" + libroRefrescado.getTitulo() + "': " + libroRefrescado.getExistencia());
            }

            // 5. AuthControlador: cerrar sesion
            System.out.println("\n[5] AuthControlador -> cerrarSesion...");
            authCtrl.cerrarSesion();
            System.out.println("Sesion activa tras cerrar: " + authCtrl.haySesionActiva());

        } catch (IllegalArgumentException e) {
            System.err.println("Validacion rechazada: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
