/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;

public class Envio {
    private int idEnvio;
    private int idPedido;
    private String direccionEntrega;
    private int repartidor; // id_usuario del repartidor
    private String estadoEnvio; // "En preparación", "En camino", "Entregado", etc.
    private LocalDateTime fechaEntrega;

    // Constructor vacío
    public Envio() {}

    // Constructor completo
    public Envio(int idEnvio, int idPedido, String direccionEntrega, int repartidor, String estadoEnvio, LocalDateTime fechaEntrega) {
        this.idEnvio = idEnvio;
        this.idPedido = idPedido;
        this.direccionEntrega = direccionEntrega;
        this.repartidor = repartidor;
        this.estadoEnvio = estadoEnvio;
        this.fechaEntrega = fechaEntrega;
    }

    // Getters y Setters
    public int getIdEnvio() { return idEnvio; }
    public void setIdEnvio(int idEnvio) { this.idEnvio = idEnvio; }

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }

    public String getDireccionEntrega() { return direccionEntrega; }
    public void setDireccionEntrega(String direccionEntrega) { this.direccionEntrega = direccionEntrega; }

    public int getRepartidor() { return repartidor; }
    public void setRepartidor(int repartidor) { this.repartidor = repartidor; }

    public String getEstadoEnvio() { return estadoEnvio; }
    public void setEstadoEnvio(String estadoEnvio) { this.estadoEnvio = estadoEnvio; }

    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    @Override
    public String toString() {
        return "Envio{" +
                "idEnvio=" + idEnvio +
                ", idPedido=" + idPedido +
                ", direccionEntrega='" + direccionEntrega + '\'' +
                ", repartidor=" + repartidor +
                ", estadoEnvio='" + estadoEnvio + '\'' +
                ", fechaEntrega=" + fechaEntrega +
                '}';
    }
}
