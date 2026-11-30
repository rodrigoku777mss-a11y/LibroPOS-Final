package com.libropos.dao;

import com.libropos.modelo.Libro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    public List<Libro> listarActivos() throws SQLException {
        List<Libro> libros = new ArrayList<>();
        String sql = "SELECT isbn, titulo, autor, editorial, precio, existencia, existencia_minima, activo "
                   + "FROM libro WHERE activo = 1 ORDER BY titulo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                libros.add(mapearLibro(rs));
            }
        }
        return libros;
    }

    public Libro buscarPorIsbn(String isbn) throws SQLException {
        String sql = "SELECT isbn, titulo, autor, editorial, precio, existencia, existencia_minima, activo "
                   + "FROM libro WHERE isbn = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, isbn.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearLibro(rs);
                }
            }
        }
        return null;
    }

    public List<Libro> buscarPorTitulo(String titulo) throws SQLException {
        List<Libro> libros = new ArrayList<>();
        String sql = "SELECT isbn, titulo, autor, editorial, precio, existencia, existencia_minima, activo "
                   + "FROM libro WHERE titulo LIKE ? AND activo = 1 ORDER BY titulo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + titulo.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    libros.add(mapearLibro(rs));
                }
            }
        }
        return libros;
    }

    public void insertar(Libro libro) throws SQLException {
        String sql = "INSERT INTO libro (isbn, titulo, autor, editorial, precio, existencia, existencia_minima, activo) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            ps.setString(3, libro.getAutor());
            ps.setString(4, libro.getEditorial());
            ps.setDouble(5, libro.getPrecio());
            ps.setInt(6, libro.getExistencia());
            ps.setInt(7, libro.getExistenciaMinima());
            ps.setInt(8, libro.isActivo() ? 1 : 0);

            ps.executeUpdate();
        }
    }

    public void actualizar(Libro libro) throws SQLException {
        String sql = "UPDATE libro SET titulo = ?, autor = ?, editorial = ?, precio = ?, "
                   + "existencia = ?, existencia_minima = ?, activo = ? WHERE isbn = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getEditorial());
            ps.setDouble(4, libro.getPrecio());
            ps.setInt(5, libro.getExistencia());
            ps.setInt(6, libro.getExistenciaMinima());
            ps.setInt(7, libro.isActivo() ? 1 : 0);
            ps.setString(8, libro.getIsbn());

            ps.executeUpdate();
        }
    }

    private Libro mapearLibro(ResultSet rs) throws SQLException {
        return new Libro(
            rs.getString("isbn"),
            rs.getString("titulo"),
            rs.getString("autor"),
            rs.getString("editorial"),
            rs.getDouble("precio"),
            rs.getInt("existencia"),
            rs.getInt("existencia_minima"),
            rs.getInt("activo") == 1
        );
    }
}

