package controller;

import dao.PedidoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Pedido;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet("/admin/pedidos")
public class AdminPedidosServlet extends HttpServlet {

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = (String) req.getSession().getAttribute("authUsername");
        if (username == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String estado = Optional.ofNullable(req.getParameter("estado")).orElse("Todos");
        String sort   = Optional.ofNullable(req.getParameter("sort")).orElse("reciente");

        int pageNum = 1;
        try { if (req.getParameter("page") != null) pageNum = Integer.parseInt(req.getParameter("page")); } catch (Exception ignored) {}
        int pageSize = 10;
        try { if (req.getParameter("pageSize") != null) pageSize = Integer.parseInt(req.getParameter("pageSize")); } catch (Exception ignored) {}
        if (pageNum < 1) pageNum = 1;
        if (pageSize <= 0) pageSize = 10;

        int offset = (pageNum - 1) * pageSize;

        int total = pedidoDAO.contarPorEstado(estado);
        List<Pedido> pedidos = pedidoDAO.listarPaginado(offset, pageSize, estado, sort);

        req.setAttribute("pedidos", pedidos);
        req.setAttribute("estado", estado);
        req.setAttribute("sort", sort);
        req.setAttribute("total", total);

        req.getRequestDispatcher("/WEB-INF/pages/admin/pedidos.jsp").forward(req, resp);
    }
}
