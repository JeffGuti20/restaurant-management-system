package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.DetallePedido;
import utils.DbUtil;

public class DetallePedidoDAO {

    public void insertarDetalle(DetallePedido detalle) throws SQLException {
        String sql = "INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detalle.getIdPedido());
            ps.setInt(2, detalle.getIdProducto());
            ps.setInt(3, detalle.getCantidad());
            ps.setDouble(4, detalle.getSubtotal());
            ps.executeUpdate();
        }
    }

    public List<DetallePedido> obtenerDetallesPorPedido(int idPedido) throws SQLException {
        String sql = "SELECT * FROM detalle_pedido WHERE id_pedido=?";
        List<DetallePedido> lista = new ArrayList<>();
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePedido d = new DetallePedido();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setIdPedido(rs.getInt("id_pedido"));
                    d.setIdProducto(rs.getInt("id_producto"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setSubtotal(rs.getDouble("subtotal"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }

    public List<DetallePedido> listarPorPedido(int idPedido) throws SQLException {
        return obtenerDetallesPorPedido(idPedido);
    }

    public void eliminarDetalle(int idDetalle) throws SQLException {
        String sql = "DELETE FROM detalle_pedido WHERE id_detalle=?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDetalle);
            ps.executeUpdate();
        }
    }

    public void eliminarDetallesPorPedido(int idPedido) throws SQLException {
        String sql = "DELETE FROM detalle_pedido WHERE id_pedido=?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.executeUpdate();
        }
    }
}
