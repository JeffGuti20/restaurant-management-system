package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Usuario;
import model.Rol;
import utils.DbUtil;

public class UsuarioDAO {

    // LOGIN
    public Usuario login(String correo, String contraseña) {
        String sql = "SELECT u.id_usuario, u.nombre, u.correo, u.direccion, u.contraseña, " +
                     "r.id_rol, r.nombre AS rol_nombre, r.descripcion " +
                     "FROM usuarios u JOIN roles r ON u.id_rol = r.id_rol " +
                     "WHERE u.correo=? AND u.contraseña=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);
            ps.setString(2, contraseña);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Rol rol = new Rol(
                            rs.getInt("id_rol"),
                            rs.getString("rol_nombre"),
                            rs.getString("descripcion")
                    );
                    return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            rs.getString("direccion"), // ✅ direccion primero
                            rs.getString("contraseña"),
                            rol
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // REGISTRO: inserta un cliente nuevo
    public boolean registrarCliente(String nombre, String correo, String contraseña, String direccion) {
        if(obtenerPorCorreo(correo) != null) return false;

        String sql = "INSERT INTO usuarios(nombre, correo, direccion, contraseña, id_rol) VALUES (?, ?, ?, ?, 1)";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, correo);
            ps.setString(3, direccion); // ✅ direccion
            ps.setString(4, contraseña);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Obtener usuario por correo
    public Usuario obtenerPorCorreo(String correo) {
        String sql = "SELECT u.id_usuario, u.nombre, u.correo, u.direccion, u.contraseña, " +
                     "r.id_rol, r.nombre AS rol_nombre, r.descripcion " +
                     "FROM usuarios u JOIN roles r ON u.id_rol = r.id_rol WHERE u.correo=?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Rol rol = new Rol(
                            rs.getInt("id_rol"),
                            rs.getString("rol_nombre"),
                            rs.getString("descripcion")
                    );
                    return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            rs.getString("direccion"), // ✅
                            rs.getString("contraseña"),
                            rol
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Listar todos los usuarios
    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.nombre, u.correo, u.direccion, u.contraseña, " +
                     "r.id_rol, r.nombre AS rol_nombre, r.descripcion " +
                     "FROM usuarios u JOIN roles r ON u.id_rol = r.id_rol";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Rol rol = new Rol(
                        rs.getInt("id_rol"),
                        rs.getString("rol_nombre"),
                        rs.getString("descripcion")
                );
                Usuario usuario = new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getString("direccion"), // ✅
                        rs.getString("contraseña"),
                        rol
                );
                lista.add(usuario);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Usuario obtenerPorId(int id) {
        String sql = "SELECT u.id_usuario, u.nombre, u.correo, u.direccion, u.contraseña, " +
                     "r.id_rol, r.nombre AS rolNombre, r.descripcion " +
                     "FROM usuarios u JOIN roles r ON u.id_rol = r.id_rol WHERE u.id_usuario = ?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Rol rol = new Rol(
                        rs.getInt("id_rol"),
                        rs.getString("rolNombre"),
                        rs.getString("descripcion")
                    );
                    return new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getString("direccion"), // ✅
                        rs.getString("contraseña"),
                        rol
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Actualizar usuario
    public boolean actualizarUsuario(Usuario usuario) {
        String sql = "UPDATE usuarios SET nombre=?, correo=?, direccion=?, contraseña=?, id_rol=? WHERE id_usuario=?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getCorreo());
            stmt.setString(3, usuario.getDireccion()); // ✅
            stmt.setString(4, usuario.getContraseña());
            stmt.setInt(5, usuario.getRol().getIdRol());
            stmt.setInt(6, usuario.getIdUsuario());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Eliminar usuario
    public boolean eliminarUsuario(int id) {
        String sql = "DELETE FROM usuarios WHERE id_usuario=?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Registrar usuario con rol
    public boolean registrarUsuarioConRol(String nombre, String correo, String contraseña, String direccion, int idRol) {
        if(obtenerPorCorreo(correo) != null) return false;
        String sql = "INSERT INTO usuarios(nombre, correo, direccion, contraseña, id_rol) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, correo);
            ps.setString(3, direccion); // ✅
            ps.setString(4, contraseña);
            ps.setInt(5, idRol);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public int contarFiltrados(String q, int rolId) {
    StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM usuarios u");
    List<Object> params = new ArrayList<>();
    List<String> where = new ArrayList<>();
    if (rolId > 0) { where.add("u.id_rol = ?"); params.add(rolId); }
    if (q != null && !q.isEmpty()) { where.add("(LOWER(u.nombre) LIKE ? OR LOWER(u.correo) LIKE ?)"); String like = "%" + q.toLowerCase() + "%"; params.add(like); params.add(like); }
    if (!where.isEmpty()) sql.append(" WHERE ").append(String.join(" AND ", where));
    try (Connection con = DbUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql.toString())) {
        for (int i=0;i<params.size();i++) ps.setObject(i+1, params.get(i));
        try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
    } catch (SQLException e) { e.printStackTrace(); }
    return 0;
}

public List<Usuario> listarFiltradosPaginado(String q, int rolId, int limit, int offset) {
    List<Usuario> lista = new ArrayList<>();
    StringBuilder sql = new StringBuilder(
        "SELECT u.id_usuario, u.nombre, u.correo, u.direccion, u.contraseña, r.id_rol, r.nombre AS rol_nombre, r.descripcion " +
        "FROM usuarios u JOIN roles r ON u.id_rol = r.id_rol"
    );
    List<Object> params = new ArrayList<>();
    List<String> where = new ArrayList<>();
    if (rolId > 0) { where.add("u.id_rol = ?"); params.add(rolId); }
    if (q != null && !q.isEmpty()) { where.add("(LOWER(u.nombre) LIKE ? OR LOWER(u.correo) LIKE ?)"); String like = "%" + q.toLowerCase() + "%"; params.add(like); params.add(like); }
    if (!where.isEmpty()) sql.append(" WHERE ").append(String.join(" AND ", where));
    sql.append(" ORDER BY u.id_usuario DESC LIMIT ? OFFSET ?");
    try (Connection con = DbUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql.toString())) {
        int i=1;
        for (Object p: params) ps.setObject(i++, p);
        ps.setInt(i++, limit);
        ps.setInt(i, offset);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Rol rol = new Rol(rs.getInt("id_rol"), rs.getString("rol_nombre"), rs.getString("descripcion"));
                Usuario u = new Usuario(
                    rs.getInt("id_usuario"),
                    rs.getString("nombre"),
                    rs.getString("correo"),
                    rs.getString("direccion"),
                    rs.getString("contraseña"),
                    rol
                );
                lista.add(u);
            }
        }
    } catch (SQLException e) { e.printStackTrace(); }
    return lista;
}
}
