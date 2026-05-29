/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ingenieria.una
 */
public class CarritoItem {
    private int id;
    private String nombre;
    private double precio;
    private int cantidad;

    // Constructor vacío (necesario para frameworks/servlets)
    public CarritoItem() {}

    // Constructor con parámetros
    public CarritoItem(int id, String nombre, double precio, int cantidad) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    // Método para obtener el subtotal de este ítem
    public double getSubtotal() {
        return precio * cantidad;
    }

    // Método útil para aumentar la cantidad
    public void incrementarCantidad(int extra) {
        this.cantidad += extra;
        if (this.cantidad < 1) {
            this.cantidad = 1;
        }
    }

    // Método toString (útil para debug)
    @Override
    public String toString() {
        return "CarritoItem{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", precio=" + precio +
                ", cantidad=" + cantidad +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}

