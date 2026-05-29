package controller;

import dao.UsuarioDAO;
import model.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Acceder como invitado
        String guestParam = request.getParameter("guest");
        if ("1".equals(guestParam)) {
            HttpSession session = request.getSession();
            session.setAttribute("authUser", null);        // No hay usuario real
            session.setAttribute("authRole", "INVITADO");  // Rol de invitado
            session.setAttribute("authUsername", "Invitado");
            response.sendRedirect(request.getContextPath() + "/user/menu");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/pages/auth/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String correo = request.getParameter("username");
        String contraseña = request.getParameter("password");

        Usuario usuario = dao.login(correo, contraseña);

        if (usuario != null) {
            HttpSession session = request.getSession();
            session.setAttribute("authUser", usuario);
            session.setAttribute("authUserId", usuario.getIdUsuario());  // <-- Aquí el cambio
            session.setAttribute("authRole", usuario.getRol().getNombre());
            session.setAttribute("authUsername", usuario.getNombre());

            String rol = usuario.getRol().getNombre().toLowerCase();

            if ("cliente".equals(rol)) {
                response.sendRedirect(request.getContextPath() + "/user/menu");
            } else if ("administrador".equals(rol)) {
                response.sendRedirect(request.getContextPath() + "/admin/adminDashboard");
            } else if ("repartidor".equals(rol)) {
                response.sendRedirect(request.getContextPath() + "/repartidor/envios");
            } else if ("cocinero".equals(rol)) {
                response.sendRedirect(request.getContextPath() + "/cocinero/pedidos");
            } else {
                request.setAttribute("loginError", "Usuario o contraseña incorrectos");
                request.setAttribute("username", correo);
                request.getRequestDispatcher("/WEB-INF/pages/auth/login.jsp").forward(request, response);
            }
        } else {
            // Usuario no encontrado
            request.setAttribute("loginError", "Usuario o contraseña incorrectos");
            request.setAttribute("username", correo);
            request.getRequestDispatcher("/WEB-INF/pages/auth/login.jsp").forward(request, response);
        }
    }
}
