package com.libropos.controlador;

import com.libropos.modelo.Usuario;
import com.libropos.servicio.AuthServicio;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class AuthControlador {

    private final AuthServicio authServicio;
    private Usuario usuarioActual;

    public AuthControlador() {
        this.authServicio = new AuthServicio();
    }

    public Usuario iniciarSesion(String usuarioLogin, String contrasena) throws SQLException {
        Usuario usuario = authServicio.iniciarSesion(usuarioLogin, contrasena);
        this.usuarioActual = usuario;
        return usuario;
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public boolean haySesionActiva() {
        return usuarioActual != null && usuarioActual.isActivo();
    }

    public boolean esAdministrador() {
        return authServicio.esAdministrador(usuarioActual);
    }

    public boolean esCajero() {
        return authServicio.esCajero(usuarioActual);
    }

    public int registrarUsuario(Usuario nuevoUsuario) throws SQLException {
        return authServicio.registrarUsuario(nuevoUsuario);
    }

    public List<Usuario> listarUsuariosActivos() throws SQLException {
        if (!esAdministrador()) {
            return Collections.emptyList();
        }
        return authServicio.listarUsuariosActivos();
    }
}
