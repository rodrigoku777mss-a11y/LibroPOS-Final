package com.libropos.modelo;

public class Cliente {
    private int id;
    private String nombre;
    private String telefono;
    private String email;
    private boolean activo;
    
    public Cliente() {
    }

    public Cliente(int id, String nombre, String telefono, String email, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.activo = activo;
    }

    public Cliente(String nombre, String telefono, String email, boolean activo) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }
    public String getTelefono() {
        return telefono;
    }
    public String getEmail() {
        return email;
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
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}

