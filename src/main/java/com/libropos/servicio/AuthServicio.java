package com.libropos.servicio;

import com.libropos.dao.ConexionBD;
import com.libropos.dao.UsuarioDAO;
import com.libropos.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AuthServicio {

    private final UsuarioDAO usuarioDAO;

    public AuthServicio() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public Usuario iniciarSesion(String usuarioLogin, String contrasena) throws SQLException {
        if (usuarioLogin == null || usuarioLogin.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el nombre de usuario.");
        }
        if (contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar la contraseña.");
        }

        String sql = "SELECT id, nombre, usuario, hash_contrasena, rol, activo FROM usuario WHERE usuario = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuarioLogin.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
                }

                boolean activo = rs.getInt("activo") == 1;
                if (!activo) {
                    throw new IllegalArgumentException("El usuario está inactivo. Contacte al administrador.");
                }

                String hashAlmacenado = rs.getString("hash_contrasena");
                if (hashAlmacenado == null || !hashAlmacenado.equals(contrasena)) {
                    throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
                }

                Usuario usuario = new Usuario();
                usuario.setId(rs.getInt("id"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setUsuarioLogin(rs.getString("usuario"));
                usuario.setRol(rs.getString("rol"));
                usuario.setActivo(true);
                return usuario;
            }
        }
    }

    public int registrarUsuario(Usuario nuevoUsuario) throws SQLException {
        if (nuevoUsuario == null) {
            throw new IllegalArgumentException("Los datos del usuario no pueden ser nulos.");
        }
        if (nuevoUsuario.getNombre() == null || nuevoUsuario.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del usuario es obligatorio.");
        }
        if (nuevoUsuario.getUsuarioLogin() == null || nuevoUsuario.getUsuarioLogin().trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario de acceso es obligatorio.");
        }
        if (nuevoUsuario.getContrasena() == null || nuevoUsuario.getContrasena().trim().length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        }

        String rolNormalizado = (nuevoUsuario.getRol() == null || nuevoUsuario.getRol().trim().isEmpty())
                ? "CAJERO"
                : nuevoUsuario.getRol().trim().toUpperCase();

        if (!rolNormalizado.equals("ADMINISTRADOR") && !rolNormalizado.equals("CAJERO")) {
            throw new IllegalArgumentException("El rol debe ser ADMINISTRADOR o CAJERO.");
        }

        String loginLimpio = nuevoUsuario.getUsuarioLogin().trim();
        if (existeUsuarioLogin(loginLimpio)) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con el login '" + loginLimpio + "'.");
        }

        nuevoUsuario.setNombre(nuevoUsuario.getNombre().trim());
        nuevoUsuario.setUsuarioLogin(loginLimpio);
        nuevoUsuario.setRol(rolNormalizado);
        nuevoUsuario.setActivo(true);

        return usuarioDAO.registrarUsuario(nuevoUsuario);
    }

    public boolean existeUsuarioLogin(String usuarioLogin) throws SQLException {
        if (usuarioLogin == null || usuarioLogin.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM usuario WHERE usuario = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuarioLogin.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public List<Usuario> listarUsuariosActivos() throws SQLException {
        return usuarioDAO.listarActivos();
    }

    public boolean esAdministrador(Usuario usuario) {
        return usuario != null
                && usuario.isActivo()
                && "ADMINISTRADOR".equalsIgnoreCase(usuario.getRol());
    }

    public boolean esCajero(Usuario usuario) {
        return usuario != null
                && usuario.isActivo()
                && "CAJERO".equalsIgnoreCase(usuario.getRol());
    }
}

