package com.libropos.modelo;

public class Usuario {
    private int id;
    private String nombre;
    private String usuarioLogin;
    private String contrasena;
    private String rol;
    private boolean activo;

    public Usuario() {
    }

    public Usuario(int id, String nombre, String rol, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.rol = rol;
        this.activo = activo;
    }

    public Usuario(String nombre, String usuarioLogin, String contrasena, String rol, boolean activo) {
        this.nombre = nombre;
        this.usuarioLogin = usuarioLogin;
        this.contrasena = contrasena;
        this.rol = rol;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }
    public String getUsuarioLogin() {
        return usuarioLogin;
    }
    public String getContrasena() {
        return contrasena;
    }
    public String getRol() {
        return rol;
    }
    public boolean isActivo() {
        return activo;
    }

    public void setId(int id) {
        this.id = id;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public void setUsuarioLogin(String usuarioLogin) {
        this.usuarioLogin = usuarioLogin;
    }
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
    public void setRol(String rol) {
        this.rol = rol;
    }
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    
}
