package com.libropos.modelo;

public class Libro {
    private String isbn;
    private String titulo;
    private String autor;
    private String editorial;
    private double precio;
    private int existencia;
    private int existenciaMinima;
    private boolean activo;

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, String editorial,
                 double precio, int existencia, int existenciaMinima, boolean activo) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.precio = precio;
        this.existencia = existencia;
        this.existenciaMinima = existenciaMinima;
        this.activo = activo;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getEditorial() { return editorial; }
    public void setEditorial(String editorial) { this.editorial = editorial; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getExistencia() { return existencia; }
    public void setExistencia(int existencia) { this.existencia = existencia; }

    public int getExistenciaMinima() { return existenciaMinima; }
    public void setExistenciaMinima(int existenciaMinima) { this.existenciaMinima = existenciaMinima; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}