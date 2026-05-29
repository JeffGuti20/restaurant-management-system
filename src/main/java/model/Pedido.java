package model;

import java.util.Date;

public class Pedido {
    private int idPedido;
    private int idUsuario;
    private double total;
    private String estado;
    private Date fecha;
    
    // NUEVO: Usuario completo
    private Usuario usuario;

    public Pedido() {} // Constructor vacío necesario para DAO

    public Pedido(int idPedido, int idUsuario, double total, String estado, Date fecha) {
        this.idPedido = idPedido;
        this.idUsuario = idUsuario;
        this.total = total;
        this.estado = estado;
        this.fecha = fecha;
    }

    // Getters
    public int getIdPedido() { return idPedido; }
    public int getIdUsuario() { return idUsuario; }
    public double getTotal() { return total; }
    public String getEstado() { return estado; }
    public Date getFecha() { return fecha; }
    public Usuario getUsuario() { return usuario; } // NUEVO

    // Setters
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public void setTotal(double total) { this.total = total; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; } // NUEVO
}
