package com.libropos.controlador;

import com.libropos.modelo.Libro;
import com.libropos.servicio.CatalogoServicio;
import java.sql.SQLException;
import java.util.List;

public class CatalogoControlador {

    private final CatalogoServicio catalogoServicio;

    public CatalogoControlador() {
        this.catalogoServicio = new CatalogoServicio();
    }

    public List<Libro> listarLibrosActivos() throws SQLException {
        return catalogoServicio.listarLibrosActivos();
    }

    public Libro buscarPorIsbn(String isbn) throws SQLException {
        return catalogoServicio.buscarPorIsbn(isbn);
    }

    public List<Libro> buscarPorTitulo(String titulo) throws SQLException {
        return catalogoServicio.buscarPorTitulo(titulo);
    }

    public void registrarLibro(String isbn, String titulo, String autor, String editorial,
                               double precio, int existencia, int existenciaMinima) throws SQLException {
        Libro libro = new Libro(
            isbn,
            titulo,
            autor,
            editorial,
            precio,
            existencia,
            existenciaMinima,
            true
        );
        catalogoServicio.registrarLibro(libro);
    }

    public void actualizarLibro(String isbn, String titulo, String autor, String editorial,
                                double precio, int existencia, int existenciaMinima, boolean activo) throws SQLException {
        Libro libro = new Libro(
            isbn,
            titulo,
            autor,
            editorial,
            precio,
            existencia,
            existenciaMinima,
            activo
        );
        catalogoServicio.actualizarLibro(libro);
    }

    public void ajustarExistencia(String isbn, int delta) throws SQLException {
        catalogoServicio.ajustarExistencia(isbn, delta);
    }

    public void darDeBajaLibro(String isbn) throws SQLException {
        catalogoServicio.darDeBajaLibro(isbn);
    }
}

