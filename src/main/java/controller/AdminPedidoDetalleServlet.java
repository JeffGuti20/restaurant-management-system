package controller;

import dao.DetallePedidoDAO;
import dao.PedidoDAO;
import dao.ProductoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.DetallePedido;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/admin/pedidos/detalle")
public class AdminPedidoDetalleServlet extends HttpServlet {

    private final DetallePedidoDAO detalleDAO = new DetallePedidoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = (String) req.getSession().getAttribute("authUsername");
        if (username == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int idPedido = Integer.parseInt(req.getParameter("id"));

        try {
            List<DetallePedido> detalles = detalleDAO.obtenerDetallesPorPedido(idPedido);

            Map<Integer, String> nombres = new HashMap<>();
            for (DetallePedido d : detalles) {
                String nombre = productoDAO.obtenerNombrePorId(d.getIdProducto());
                if (nombre == null) nombre = "#" + d.getIdProducto();
                nombres.put(d.getIdProducto(), nombre);
            }

            req.setAttribute("idPedido", idPedido);
            req.setAttribute("detalles", detalles);
            req.setAttribute("nombres", nombres);
            req.getRequestDispatcher("/WEB-INF/pages/admin/pedidoDetalle.jsp").forward(req, resp);

        } catch (SQLException e) {
            throw new ServletException("Error obteniendo detalle de pedido", e);
        }
    }
}
