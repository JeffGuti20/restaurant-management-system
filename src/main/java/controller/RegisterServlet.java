package controller;

import dao.UsuarioDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UsuarioDAO dao = new UsuarioDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/pages/auth/register.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        String contraseña = request.getParameter("password");
        String direccion = request.getParameter("direccion"); // NUEVO

        boolean registrado = dao.registrarCliente(nombre, correo, contraseña, direccion);

        if (registrado) {
            response.sendRedirect(request.getContextPath() + "/login?register=1");
        } else {
            request.setAttribute("registerError", "No se pudo registrar el usuario (correo duplicado?)");
            request.getRequestDispatcher("/WEB-INF/pages/auth/register.jsp").forward(request, response);
        }
    }
}
