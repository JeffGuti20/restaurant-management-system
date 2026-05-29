package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Categoria;
import model.Producto;
import utils.DbUtil;

public class ProductoDAO {

    public List<Producto> listarTodos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos";
        try (Connection con = DbUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Producto(
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getDouble("precio"),
                    rs.getInt("id_categoria"),
                    rs.getInt("estado"),
                    rs.getBytes("imagen")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public List<Producto> listarActivos(int idCategoria, String busqueda) {
        List<Producto> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM productos WHERE estado=1");
        if (idCategoria > 0) sql.append(" AND id_categoria=?");
        if (busqueda != null && !busqueda.isEmpty()) sql.append(" AND nombre LIKE ?");
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int index = 1;
            if (idCategoria > 0) ps.setInt(index++, idCategoria);
            if (busqueda != null && !busqueda.isEmpty()) ps.setString(index, "%" + busqueda + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Producto(
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getDouble("precio"),
                    rs.getInt("id_categoria"),
                    rs.getInt("estado"),
                    rs.getBytes("imagen")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean insertar(Producto p) {
        String sql = "INSERT INTO productos(nombre, descripcion, precio, id_categoria, estado, imagen) VALUES (?,?,?,?,?,?)";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getIdCategoria());
            ps.setInt(5, p.getEstado());
            ps.setBytes(6, p.getImagen());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizar(Producto p) {
        String sql = "UPDATE productos SET nombre=?, descripcion=?, precio=?, id_categoria=?, estado=?, imagen=? WHERE id_producto=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getIdCategoria());
            ps.setInt(5, p.getEstado());
            ps.setBytes(6, p.getImagen());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean cambiarEstado(int id, int estado) {
        String sql = "UPDATE productos SET estado=? WHERE id_producto=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public Producto obtenerPorId(int id) {
        String sql = "SELECT * FROM productos WHERE id_producto=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Producto(
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getDouble("precio"),
                    rs.getInt("id_categoria"),
                    rs.getInt("estado"),
                    rs.getBytes("imagen")
                );
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM productos WHERE id_producto=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Categoria> listarCategorias() {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM categoria";
        try (Connection con = DbUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("id_categoria"), rs.getString("nombre")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean actualizarEstado(int id, int estado) {
        return cambiarEstado(id, estado);
    }

    public boolean actualizarSinImagen(Producto p) {
        String sql = "UPDATE productos SET nombre=?, descripcion=?, precio=?, id_categoria=?, estado=? WHERE id_producto=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getIdCategoria());
            ps.setInt(5, p.getEstado());
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean actualizarSoloImagen(int id, byte[] imagen) {
        String sql = "UPDATE productos SET imagen=? WHERE id_producto=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBytes(1, imagen);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Producto> listarPorCategoria(int idCategoria) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE id_categoria=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Producto(
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getDouble("precio"),
                    rs.getInt("id_categoria"),
                    rs.getInt("estado"),
                    rs.getBytes("imagen")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public List<Producto> buscarPorNombre(String q) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE nombre LIKE ?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + (q == null ? "" : q) + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Producto(
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getDouble("precio"),
                    rs.getInt("id_categoria"),
                    rs.getInt("estado"),
                    rs.getBytes("imagen")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean existe(int id) {
        String sql = "SELECT 1 FROM productos WHERE id_producto=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM productos";
        try (Connection con = DbUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    
    public String obtenerNombrePorId(int idProducto) throws java.sql.SQLException {
    String sql = "SELECT nombre FROM producto WHERE id_producto=?";
    try (java.sql.Connection con = utils.DbUtil.getConnection();
         java.sql.PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idProducto);
        try (java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getString("nombre");
        }
    }
    return null;
}
    public List<Producto> listarActivosPaginado(int idCategoria, String busqueda, int offset, int limit) {
    List<Producto> lista = new ArrayList<>();
    StringBuilder sql = new StringBuilder("SELECT * FROM productos WHERE estado=1");
    if (idCategoria > 0) sql.append(" AND id_categoria=?");
    if (busqueda != null && !busqueda.isEmpty()) sql.append(" AND nombre LIKE ?");
    sql.append(" ORDER BY id_producto DESC LIMIT ? OFFSET ?");
    try (Connection con = DbUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql.toString())) {
        int idx = 1;
        if (idCategoria > 0) ps.setInt(idx++, idCategoria);
        if (busqueda != null && !busqueda.isEmpty()) ps.setString(idx++, "%" + busqueda + "%");
        ps.setInt(idx++, limit);
        ps.setInt(idx, offset);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            lista.add(new Producto(
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getDouble("precio"),
                rs.getInt("id_categoria"),
                rs.getInt("estado"),
                rs.getBytes("imagen")
            ));
        }
    } catch (SQLException e) { e.printStackTrace(); }
    return lista;
}

public int contarActivos(int idCategoria, String busqueda) {
    StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM productos WHERE estado=1");
    if (idCategoria > 0) sql.append(" AND id_categoria=?");
    if (busqueda != null && !busqueda.isEmpty()) sql.append(" AND nombre LIKE ?");
    try (Connection con = DbUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql.toString())) {
        int idx = 1;
        if (idCategoria > 0) ps.setInt(idx++, idCategoria);
        if (busqueda != null && !busqueda.isEmpty()) ps.setString(idx++, "%" + busqueda + "%");
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getInt(1);
    } catch (SQLException e) { e.printStackTrace(); }
    return 0;
}
}
