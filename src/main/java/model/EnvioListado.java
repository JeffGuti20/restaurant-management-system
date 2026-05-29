package model;

import java.sql.Timestamp;

public class EnvioListado {
    public int idEnvio;
    public int idPedido;
    public String estadoEnvio;
    public String direccionEntrega;
    public int repartidor;
    public Timestamp fechaPedido;
    public String clienteNombre;
    public double total;

    public EnvioListado(int idEnvio, int idPedido, String estadoEnvio, String direccionEntrega, int repartidor, Timestamp fechaPedido, String clienteNombre, double total) {
        this.idEnvio = idEnvio;
        this.idPedido = idPedido;
        this.estadoEnvio = estadoEnvio;
        this.direccionEntrega = direccionEntrega;
        this.repartidor = repartidor;
        this.fechaPedido = fechaPedido;
        this.clienteNombre = clienteNombre;
        this.total = total;
    }
}
