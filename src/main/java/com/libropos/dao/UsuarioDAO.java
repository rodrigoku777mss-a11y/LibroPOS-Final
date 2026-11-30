package com.libropos.dao;

import com.libropos.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public int registrarUsuario(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuario (nombre, usuario, hash_contrasena, rol, activo) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, usuario.getNombre().trim());
            ps.setString(2, usuario.getUsuarioLogin().trim());
            ps.setString(3, usuario.getContrasena());
            ps.setString(4, usuario.getRol().trim().toUpperCase());
            ps.setInt(5, usuario.isActivo() ? 1 : 0);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    usuario.setId(idGenerado);
                    return idGenerado;
                }
            }
        }
        throw new SQLException("No se pudo registrar el usuario.");
    }

    public Usuario buscarPorId(int idUsuario) throws SQLException {
        String sql = "SELECT id, nombre, usuario, rol, activo FROM usuario WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setNombre(rs.getString("nombre"));
                    u.setUsuarioLogin(rs.getString("usuario"));
                    u.setRol(rs.getString("rol"));
                    u.setActivo(rs.getInt("activo") == 1);
                    return u;
                }
            }
        }
        return null;
    }

    public List<Usuario> listarActivos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, usuario, rol, activo FROM usuario WHERE activo = 1 ORDER BY nombre";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setNombre(rs.getString("nombre"));
                u.setUsuarioLogin(rs.getString("usuario"));
                u.setRol(rs.getString("rol"));
                u.setActivo(rs.getInt("activo") == 1);
                lista.add(u);
            }
        }
        return lista;
    }
}

