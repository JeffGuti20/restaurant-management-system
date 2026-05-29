package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import model.Envio;
import model.EnvioListado;
import utils.DbUtil;

public class EnvioDAO {

    public List<Envio> obtenerEnviosPorRepartidor(int idRepartidor) throws SQLException {
        String sql = "SELECT * FROM envios WHERE repartidor=? AND estado_envio!='Entregado' ORDER BY id_envio DESC";
        List<Envio> lista = new ArrayList<>();
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idRepartidor);
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    Envio e = new Envio(
                        rs.getInt("id_envio"),
                        rs.getInt("id_pedido"),
                        rs.getString("direccion_entrega"),
                        rs.getInt("repartidor"),
                        rs.getString("estado_envio"),
                        rs.getTimestamp("fecha_entrega") != null ? rs.getTimestamp("fecha_entrega").toLocalDateTime() : null
                    );
                    lista.add(e);
                }
            }
        }
        return lista;
    }

    public int insertarEnvio(Envio envio) throws SQLException {
        String sql = "INSERT INTO envios (id_pedido, direccion_entrega, repartidor, estado_envio, fecha_entrega) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, envio.getIdPedido());
            ps.setString(2, envio.getDireccionEntrega());
            ps.setInt(3, envio.getRepartidor());
            ps.setString(4, envio.getEstadoEnvio() != null ? envio.getEstadoEnvio() : "Empacando");
            if(envio.getFechaEntrega() != null) ps.setTimestamp(5, Timestamp.valueOf(envio.getFechaEntrega()));
            else ps.setNull(5, Types.TIMESTAMP);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public Envio obtenerEnvioPorId(int idEnvio) throws SQLException {
        String sql = "SELECT * FROM envios WHERE id_envio=?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEnvio);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return new Envio(
                        rs.getInt("id_envio"),
                        rs.getInt("id_pedido"),
                        rs.getString("direccion_entrega"),
                        rs.getInt("repartidor"),
                        rs.getString("estado_envio"),
                        rs.getTimestamp("fecha_entrega") != null ? rs.getTimestamp("fecha_entrega").toLocalDateTime() : null
                    );
                }
            }
        }
        return null;
    }

    public void actualizarEstado(int idEnvio, String nuevoEstado) throws SQLException {
        String sql = "UPDATE envios SET estado_envio=? WHERE id_envio=?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idEnvio);
            ps.executeUpdate();
        }
        Envio envio = obtenerEnvioPorId(idEnvio);
        if(envio != null){
            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.actualizarEstado(envio.getIdPedido(), nuevoEstado);
        }
    }

    public void finalizarEnvio(int idEnvio, LocalDateTime fechaEntrega) throws SQLException {
        String sql = "UPDATE envios SET estado_envio='Entregado', fecha_entrega=? WHERE id_envio=?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(fechaEntrega));
            ps.setInt(2, idEnvio);
            ps.executeUpdate();
        }
        Envio envio = obtenerEnvioPorId(idEnvio);
        if(envio != null){
            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.actualizarEstado(envio.getIdPedido(), "Entregado");
        }
    }

    public List<EnvioListado> listarEnvios(String sort) throws SQLException {
        String orderBy = "p.fecha DESC";
        if (sort != null) {
            String s = sort.toLowerCase();
            if ("antiguo".equals(s)) orderBy = "p.fecha ASC";
            else if ("cliente".equals(s)) orderBy = "u.nombre ASC, p.fecha DESC";
            else if ("valor".equals(s)) orderBy = "p.total DESC, p.fecha DESC";
        }
        String sql =
            "SELECT e.id_envio, e.id_pedido, e.estado_envio, e.direccion_entrega, e.repartidor, " +
            "       p.fecha AS fecha_pedido, u.nombre AS cliente_nombre, p.total " +
            "FROM envios e " +
            "JOIN pedidos p ON p.id_pedido = e.id_pedido " +
            "JOIN usuarios u ON u.id_usuario = p.id_usuario " +
            "ORDER BY " + orderBy;
        List<EnvioListado> list = new ArrayList<>();
        try (Connection c = DbUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new EnvioListado(
                    rs.getInt("id_envio"),
                    rs.getInt("id_pedido"),
                    rs.getString("estado_envio"),
                    rs.getString("direccion_entrega"),
                    rs.getInt("repartidor"),
                    rs.getTimestamp("fecha_pedido"),
                    rs.getString("cliente_nombre"),
                    rs.getDouble("total")
                ));
            }
        }
        return list;
    }

    public int contarEnvios() {
        String sql = "SELECT COUNT(*) FROM envios";
        try (Connection c = DbUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<EnvioListado> listarEnviosPaginado(String sort, int limit, int offset) throws SQLException {
        String orderBy = "p.fecha DESC";
        if (sort != null) {
            String s = sort.toLowerCase();
            if ("antiguo".equals(s)) orderBy = "p.fecha ASC";
            else if ("cliente".equals(s)) orderBy = "u.nombre ASC, p.fecha DESC";
            else if ("valor".equals(s)) orderBy = "p.total DESC, p.fecha DESC";
        }
        String sql =
            "SELECT e.id_envio, e.id_pedido, e.estado_envio, e.direccion_entrega, e.repartidor, " +
            "       p.fecha AS fecha_pedido, u.nombre AS cliente_nombre, p.total " +
            "FROM envios e " +
            "JOIN pedidos p ON p.id_pedido = e.id_pedido " +
            "JOIN usuarios u ON u.id_usuario = p.id_usuario " +
            "ORDER BY " + orderBy + " LIMIT ? OFFSET ?";
        List<EnvioListado> list = new ArrayList<>();
        try (Connection c = DbUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new EnvioListado(
                        rs.getInt("id_envio"),
                        rs.getInt("id_pedido"),
                        rs.getString("estado_envio"),
                        rs.getString("direccion_entrega"),
                        rs.getInt("repartidor"),
                        rs.getTimestamp("fecha_pedido"),
                        rs.getString("cliente_nombre"),
                        rs.getDouble("total")
                    ));
                }
            }
        }
        return list;
    }
}
