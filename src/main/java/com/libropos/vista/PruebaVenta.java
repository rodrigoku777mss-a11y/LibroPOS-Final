package com.libropos.vista;
import com.libropos.dao.LibroDAO;
import com.libropos.dao.VentaDAO;
import com.libropos.modelo.DetalleVenta;
import com.libropos.modelo.Libro;
import com.libropos.modelo.Venta;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PruebaVenta {
    public static void main(String[] args) {
        System.out.println("------PRUEBA DE VENTA-------");

        LibroDAO libroDAO = new LibroDAO();
        VentaDAO ventaDAO = new VentaDAO();

        try {
            String isbnPrueba = "9786070750011";
            Libro libro = libroDAO.buscarPorIsbn(isbnPrueba);

            if(libro == null) {
                System.out.println("No se encontro el libro con isbn: " + isbnPrueba);
                return;
            }

            System.out.println("Libro encontrado: " + libro.getTitulo() + " (Existencia actual: " + libro.getExistencia() + ")");

            //Se crea la venta

            int idUsuario = 1;
            Integer idCliente = null; 
            int cantidadAVender = 2;
            double subtotal = libro.getPrecio() * cantidadAVender;
            double descuento = 0.0;
            double iva = subtotal * 0.16;
            double total = subtotal + iva;

            Venta nuevaVenta = new Venta(idUsuario, idCliente, subtotal, descuento, iva, total, "EFECTIVO", "COMPLETADA");
            List<DetalleVenta> detalles = new ArrayList<>();
            DetalleVenta item = new DetalleVenta(libro.getIsbn(), libro.getTitulo(), cantidadAVender, libro.getPrecio());
            detalles.add(item);

            System.out.println("Registro de venta de " + cantidadAVender + " ejemplar(es) de '" + libro.getTitulo() + "'...");

            int idVentaGenerada = ventaDAO.registrarVenta(nuevaVenta, detalles);

            System.out.println("VENTA REGISTRADA CON EXITO");
            System.out.println("ID de Venta generado: " + idVentaGenerada);
            System.out.println("Total cobrado: " + String.format("%.2f", total));

            Libro libroActualizado = libroDAO.buscarPorIsbn(isbnPrueba);
            System.out.println("Nueva existencia en el inventario: " + libroActualizado.getExistencia());


        } catch (SQLException e){
            System.err.println("Error durante la prueba: " + e.getMessage());
            e.printStackTrace();
        }
    }

    
}
