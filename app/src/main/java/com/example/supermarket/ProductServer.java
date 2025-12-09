package com.example.supermarket;

import com.google.gson.annotations.SerializedName;

// Esta clase es un "molde" que representa a un producto TAL CUAL VIENE DEL SERVIDOR
public class ProductServer {

    @SerializedName("id")
    private int id;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("precio")
    private double precio;

    @SerializedName("coordX")
    private int coordX;

    @SerializedName("coordY")
    private int coordY;

    // Getters para poder acceder a los datos
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public int getCoordX() {
        return coordX;
    }

    public int getCoordY() {
        return coordY;
    }
}
