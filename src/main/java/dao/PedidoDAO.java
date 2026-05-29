package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Pedido;
import model.Usuario;
import utils.DbUtil;

public class PedidoDAO {

    private UsuarioDAO usuarioDAO = new UsuarioDAO(); // Para obtener datos completos del usuario

    // Insertar un pedido y devolver el ID generado
    public int insertarPedido(Pedido pedido) throws SQLException {
        String sql = "INSERT INTO pedidos (id_usuario, total, estado) VALUES (?, ?, ?)";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pedido.getIdUsuario());
            ps.setDouble(2, pedido.getTotal());
            ps.setString(3, pedido.getEstado());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    // Obtener pedido por ID
    public Pedido obtenerPedidoPorId(int idPedido) throws SQLException {
        String sql = "SELECT * FROM pedidos WHERE id_pedido=?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPedido(rs);
                }
            }
        }
        return null;
    }

    // Listar todos los pedidos
    public List<Pedido> listarTodos() throws SQLException {
        String sql = "SELECT * FROM pedidos ORDER BY fecha DESC";
        List<Pedido> lista = new ArrayList<>();

        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapResultSetToPedido(rs));
            }
        }
        return lista;
    }

    // Listar N pedidos recientes
    public List<Pedido> listarRecientes(int n) throws SQLException {
        String sql = "SELECT * FROM pedidos ORDER BY fecha DESC LIMIT ?";
        List<Pedido> lista = new ArrayList<>();

        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, n);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetToPedido(rs));
                }
            }
        }
        return lista;
    }

    // Obtener pedidos de un usuario específico (cliente)
    public List<Pedido> obtenerPedidosPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM pedidos WHERE id_usuario=? ORDER BY fecha DESC";
        List<Pedido> lista = new ArrayList<>();

        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetToPedido(rs));
                }
            }
        }
        return lista;
    }

    // 🔹 Obtener pedidos por estado (para el cocinero, repartidor, etc.)
    public List<Pedido> obtenerPedidosPorEstado(String estado) throws SQLException {
        String sql = "SELECT * FROM pedidos WHERE estado=? ORDER BY fecha ASC";
        List<Pedido> lista = new ArrayList<>();

        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetToPedido(rs));
                }
            }
        }
        return lista;
    }

    // Actualizar estado de un pedido
    public void actualizarEstado(int idPedido, String estado) throws SQLException {
        String sql = "UPDATE pedidos SET estado=? WHERE id_pedido=?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, idPedido);
            ps.executeUpdate();
        }
    }

    // Mapear ResultSet a Pedido con Usuario completo
    private Pedido mapResultSetToPedido(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setIdPedido(rs.getInt("id_pedido"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        p.setTotal(rs.getDouble("total"));
        p.setEstado(rs.getString("estado"));
        p.setFecha(rs.getTimestamp("fecha"));

        // Obtener usuario completo
        Usuario u = usuarioDAO.obtenerPorId(p.getIdUsuario());
        p.setUsuario(u); // Tu clase Pedido debe tener atributo Usuario y sus getters/setters

        return p;
    }
    // 🔹 Obtener pedidos por múltiples estados (para cocinero)
public List<Pedido> obtenerPedidosPorEstados(List<String> estados) throws SQLException {
    List<Pedido> lista = new ArrayList<>();
    if (estados == null || estados.isEmpty()) return lista;

    // Creamos los placeholders (?, ?, ?) dinámicos según la cantidad de estados
    String placeholders = String.join(",", estados.stream().map(e -> "?").toArray(String[]::new));
    String sql = "SELECT * FROM pedidos WHERE estado IN (" + placeholders + ") ORDER BY fecha ASC";

    try (Connection conn = DbUtil.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        for (int i = 0; i < estados.size(); i++) {
            ps.setString(i + 1, estados.get(i));
        }

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapResultSetToPedido(rs));
            }
        }
    }
    return lista;
}
public int contarPorEstado(String estado) {
    StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM pedidos p");
    boolean filtra = estado != null && !"Todos".equals(estado);
    if (filtra) sql.append(" WHERE p.estado=?");
    try (Connection conn = DbUtil.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql.toString())) {
        if (filtra) ps.setString(1, estado);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
    } catch (SQLException e) { e.printStackTrace(); }
    return 0;
}

public List<Pedido> listarPaginado(int offset, int limit, String estado, String sort) {
    List<Pedido> lista = new ArrayList<>();
    StringBuilder sql = new StringBuilder("SELECT p.*");
    boolean ordenarPorCliente = "cliente".equals(sort);
    if (ordenarPorCliente) sql.append(", u.nombre AS nombre_usuario");
    sql.append(" FROM pedidos p");
    if (ordenarPorCliente) sql.append(" JOIN usuarios u ON u.id_usuario = p.id_usuario");
    boolean filtra = estado != null && !"Todos".equals(estado);
    if (filtra) sql.append(" WHERE p.estado=?");

    String order;
    if ("antiguo".equals(sort)) order = "p.fecha ASC";
    else if ("total".equals(sort)) order = "p.total DESC";
    else if ("cliente".equals(sort)) order = "u.nombre ASC";
    else order = "p.fecha DESC";
    sql.append(" ORDER BY ").append(order).append(" LIMIT ? OFFSET ?");

    try (Connection conn = DbUtil.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql.toString())) {
        int i = 1;
        if (filtra) ps.setString(i++, estado);
        ps.setInt(i++, limit);
        ps.setInt(i, offset);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToPedido(rs));
        }
    } catch (SQLException e) { e.printStackTrace(); }
    return lista;
}
}

