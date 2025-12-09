package com.example.supermarket;

import android.graphics.Bitmap;

public class Producto {
    long id; // El ID de la base de datos
    String nombre;
    Bitmap imagen;
    double precioUnidad;
    int cantidad;

    public Producto(long id, String nombre, Bitmap imagen, double precioUnidad, int cantidad) {
        this.id = id;
        this.nombre = nombre;
        this.imagen = imagen;
        this.precioUnidad = precioUnidad;
        this.cantidad = cantidad;
    }

    // Getters
    public long getId() { return id; }
    public String getNombre() { return nombre; }
    public Bitmap getImagen() { return imagen; }
    public double getPrecioUnidad() { return precioUnidad; }
    public int getCantidad() { return cantidad; }

    // Setters
    public void setCantidad(int cantidad) {
        if (cantidad >= 0) {
            this.cantidad = cantidad;
        }
    }

    public double getPrecioTotal() {
        return this.precioUnidad * this.cantidad;
    }
}
