package com.libropos.servicio;

import com.libropos.dao.LibroDAO;
import com.libropos.modelo.Libro;
import java.sql.SQLException;
import java.util.List;

public class CatalogoServicio {

    private final LibroDAO libroDAO;

    public CatalogoServicio() {
        this.libroDAO = new LibroDAO();
    }

    public List<Libro> listarLibrosActivos() throws SQLException {
        return libroDAO.listarActivos();
    }

    public Libro buscarPorIsbn(String isbn) throws SQLException {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar un ISBN para buscar.");
        }
        return libroDAO.buscarPorIsbn(isbn.trim());
    }

    public List<Libro> buscarPorTitulo(String titulo) throws SQLException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar un título o palabra clave para buscar.");
        }
        return libroDAO.buscarPorTitulo(titulo.trim());
    }

    public void registrarLibro(Libro libro) throws SQLException {
        validarDatosLibro(libro);

        Libro existente = libroDAO.buscarPorIsbn(libro.getIsbn().trim());
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un libro registrado con el ISBN " + libro.getIsbn().trim() + ".");
        }

        libro.setIsbn(libro.getIsbn().trim());
        libro.setTitulo(libro.getTitulo().trim());
        if (libro.getAutor() != null) {
            libro.setAutor(libro.getAutor().trim());
        }
        if (libro.getEditorial() != null) {
            libro.setEditorial(libro.getEditorial().trim());
        }
        libro.setActivo(true);

        libroDAO.insertar(libro);
    }

    public void actualizarLibro(Libro libro) throws SQLException {
        validarDatosLibro(libro);

        Libro existente = libroDAO.buscarPorIsbn(libro.getIsbn().trim());
        if (existente == null) {
            throw new IllegalArgumentException("No se encontró el libro con ISBN " + libro.getIsbn().trim() + ".");
        }

        libro.setIsbn(libro.getIsbn().trim());
        libro.setTitulo(libro.getTitulo().trim());
        libroDAO.actualizar(libro);
    }

    public void ajustarExistencia(String isbn, int delta) throws SQLException {
        if (delta == 0) {
            throw new IllegalArgumentException("El ajuste de existencia no puede ser cero.");
        }
        Libro libro = buscarPorIsbn(isbn);
        if (libro == null) {
            throw new IllegalArgumentException("No existe el libro con ISBN " + isbn.trim() + ".");
        }

        int nuevaExistencia = libro.getExistencia() + delta;
        if (nuevaExistencia < 0) {
            throw new IllegalArgumentException(
                "La existencia resultante no puede ser negativa. Actual: "
                + libro.getExistencia() + ", ajuste: " + delta
            );
        }

        libro.setExistencia(nuevaExistencia);
        libroDAO.actualizar(libro);
    }

    public void darDeBajaLibro(String isbn) throws SQLException {
        Libro libro = buscarPorIsbn(isbn);
        if (libro == null) {
            throw new IllegalArgumentException("No se encontró el libro con ISBN " + isbn.trim() + ".");
        }
        libro.setActivo(false);
        libroDAO.actualizar(libro);
    }

    private void validarDatosLibro(Libro libro) {
        if (libro == null) {
            throw new IllegalArgumentException("Los datos del libro no pueden ser nulos.");
        }
        if (libro.getIsbn() == null || libro.getIsbn().trim().isEmpty()) {
            throw new IllegalArgumentException("El ISBN es obligatorio.");
        }
        if (libro.getTitulo() == null || libro.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título del libro es obligatorio.");
        }
        if (libro.getPrecio() <= 0) {
            throw new IllegalArgumentException("El precio del libro debe ser mayor a 0.");
        }
        if (libro.getExistencia() < 0) {
            throw new IllegalArgumentException("La existencia inicial no puede ser negativa.");
        }
        if (libro.getExistenciaMinima() < 0) {
            throw new IllegalArgumentException("La existencia mínima no puede ser negativa.");
        }
    }
}

