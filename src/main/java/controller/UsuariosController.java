package controller;

import dao.RolDAO;
import dao.UsuarioDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import model.Usuario;
import model.Rol;

@WebServlet("/admin/usuarios")
public class UsuariosController extends HttpServlet {

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private RolDAO rolDAO = new RolDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";
        switch (accion) {
            case "listar":
                listar(request, response);
                break;
            case "editar":
                mostrarEditar(request, response);
                break;
            case "eliminar":
                eliminar(request, response);
                break;
            default:
                listar(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";
        switch (accion) {
            case "insertar":
                insertar(request, response);
                break;
            case "actualizar":
                actualizar(request, response);
                break;
            default:
                listar(request, response);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    List<Rol> roles = rolDAO.listarRoles();
    String q = Optional.ofNullable(request.getParameter("q")).orElse("").trim();
    String rolFiltroStr = Optional.ofNullable(request.getParameter("rolFiltro")).orElse("0");
    int parsedRolFiltro;
    try { parsedRolFiltro = Integer.parseInt(rolFiltroStr); } catch (Exception ignored) { parsedRolFiltro = 0; }
    int page = 1;
    try { if (request.getParameter("page") != null) page = Integer.parseInt(request.getParameter("page")); } catch (Exception ignored) {}
    int pageSize = 10;
    try { if (request.getParameter("pageSize") != null) pageSize = Integer.parseInt(request.getParameter("pageSize")); } catch (Exception ignored) {}
    if (page < 1) page = 1;
    if (pageSize <= 0) pageSize = 10;

    int total = usuarioDAO.contarFiltrados(q, parsedRolFiltro);
    int totalPages = (int)Math.ceil(Math.max(1, total) * 1.0 / pageSize);
    if (page > totalPages) page = totalPages;
    int offset = (page - 1) * pageSize;

    List<Usuario> usuarios = usuarioDAO.listarFiltradosPaginado(q, parsedRolFiltro, pageSize, offset);

    int from = total == 0 ? 0 : offset + 1;
    int to = Math.min(total, offset + usuarios.size());

    int maxBtns = 7;
    int start = Math.max(1, page - 3);
    int end = Math.min(totalPages, start + maxBtns - 1);
    if (end - start + 1 < maxBtns) start = Math.max(1, end - maxBtns + 1);

    request.setAttribute("usuarios", usuarios);
    request.setAttribute("roles", roles);
    request.setAttribute("rolFiltro", parsedRolFiltro);
    request.setAttribute("q", q);
    request.setAttribute("total", total);
    request.setAttribute("page", page);
    request.setAttribute("pageSize", pageSize);
    request.setAttribute("totalPages", totalPages);
    request.setAttribute("from", from);
    request.setAttribute("to", to);
    request.setAttribute("start", start);
    request.setAttribute("end", end);
    request.getRequestDispatcher("/WEB-INF/pages/admin/usuarios.jsp").forward(request, response);
}


    private void insertar(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        String contraseña = request.getParameter("contrasena");
        String direccion = request.getParameter("direccion");
        String rolStr = request.getParameter("rol");

        if(nombre == null || correo == null || contraseña == null || direccion == null || rolStr == null ||
           nombre.isEmpty() || correo.isEmpty() || contraseña.isEmpty() || direccion.isEmpty() || rolStr.isEmpty()) {
            request.setAttribute("errorInsertar", "Todos los campos son obligatorios.");
            listar(request, response);
            return;
        }

        int rolId;
        try { rolId = Integer.parseInt(rolStr); }
        catch (NumberFormatException e) {
            request.setAttribute("errorInsertar", "Rol inválido.");
            listar(request, response);
            return;
        }

        boolean exito = usuarioDAO.registrarUsuarioConRol(nombre, correo, contraseña, direccion, rolId);

        if(!exito) {
            request.setAttribute("errorInsertar", "El correo ya está registrado.");
            listar(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/usuarios?accion=listar");
        }
    }

    private void mostrarEditar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        Usuario usuario = usuarioDAO.obtenerPorId(id);
        request.setAttribute("usuarioEditar", usuario);
        listar(request, response);
    }

    private void actualizar(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String idStr = request.getParameter("idUsuario");
        String rolStr = request.getParameter("rol");
        if(idStr == null || rolStr == null || idStr.isEmpty() || rolStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/usuarios?accion=listar");
            return;
        }

        int id = Integer.parseInt(idStr);
        int rolId = Integer.parseInt(rolStr);
        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        String contraseña = request.getParameter("contrasena");
        String direccion = request.getParameter("direccion");

        if(contraseña == null || contraseña.isEmpty())
            contraseña = usuarioDAO.obtenerPorId(id).getContraseña();
        if(direccion == null || direccion.isEmpty())
            direccion = usuarioDAO.obtenerPorId(id).getDireccion();

        Usuario usuarioExistente = usuarioDAO.obtenerPorCorreo(correo);
        if(usuarioExistente != null && usuarioExistente.getIdUsuario() != id) {
            request.setAttribute("errorEditar", "El correo ya está registrado por otro usuario.");
            Usuario usuarioEditar = new Usuario(id, nombre, correo, direccion, contraseña, new Rol(rolId, "", ""));
            request.setAttribute("usuarioEditar", usuarioEditar);
            listar(request, response);
            return;
        }

        Rol rol = new Rol(rolId, "", "");
        Usuario usuario = new Usuario(id, nombre, correo, direccion, contraseña, rol);
        boolean exito = usuarioDAO.actualizarUsuario(usuario);

        if(!exito) {
            request.setAttribute("errorEditar", "No se pudo actualizar el usuario. Intenta de nuevo.");
            request.setAttribute("usuarioEditar", usuario);
            listar(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/usuarios?accion=listar");
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        usuarioDAO.eliminarUsuario(id);
        response.sendRedirect(request.getContextPath() + "/admin/usuarios?accion=listar");
    }
    
}
