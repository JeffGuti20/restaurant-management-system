package controller;

import dao.EnvioDAO;
import dao.DetallePedidoDAO;
import dao.ProductoDAO;
import model.EnvioListado;
import model.DetallePedido;
import model.Producto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.*;

@WebServlet("/admin/aenvios/*")
public class AEnvioServlet extends HttpServlet {

    private final EnvioDAO envioDAO = new EnvioDAO();
    private final DetallePedidoDAO detalleDAO = new DetallePedidoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String ctx = request.getContextPath();
        String username = (String) request.getSession().getAttribute("authUsername");
        if (username == null) {
            response.sendRedirect(ctx + "/login");
            return;
        }

        try {
            String path = request.getPathInfo() == null ? "" : request.getPathInfo();
            String accion = request.getParameter("accion");

            if ("/detalle".equals(path) || "verPedido".equalsIgnoreCase(accion)) {
                int idPedido = Integer.parseInt(request.getParameter("idPedido"));
                List<DetallePedido> detalles = detalleDAO.obtenerDetallesPorPedido(idPedido);
                Map<Integer, String> nombres = new HashMap<>();
                for (DetallePedido d : detalles) {
                    Producto p = productoDAO.obtenerPorId(d.getIdProducto());
                    nombres.put(d.getIdProducto(), p != null ? p.getNombre() : ("#" + d.getIdProducto()));
                }
                request.setAttribute("idPedido", idPedido);
                request.setAttribute("detalles", detalles);
                request.setAttribute("nombres", nombres);
                request.getRequestDispatcher("/WEB-INF/pages/admin/AEnviosDetalle.jsp").forward(request, response);
                return;
            }

            String sort = Optional.ofNullable(request.getParameter("sort")).orElse("reciente");
            int page = 1;
            try { if (request.getParameter("page") != null) page = Integer.parseInt(request.getParameter("page")); } catch (Exception ignored) {}
            int pageSize = 10;
            try { if (request.getParameter("pageSize") != null) pageSize = Integer.parseInt(request.getParameter("pageSize")); } catch (Exception ignored) {}
            if (page < 1) page = 1;
            if (pageSize <= 0) pageSize = 10;

            int total = envioDAO.contarEnvios();
            int totalPages = (int)Math.ceil(Math.max(1, total) * 1.0 / pageSize);
            if (page > totalPages) page = totalPages;
            int offset = (page - 1) * pageSize;

            List<EnvioListado> envios = envioDAO.listarEnviosPaginado(sort, pageSize, offset);

            int from = total == 0 ? 0 : offset + 1;
            int to = Math.min(total, offset + envios.size());

            int maxBtns = 7;
            int start = Math.max(1, page - 3);
            int end = Math.min(totalPages, start + maxBtns - 1);
            if (end - start + 1 < maxBtns) start = Math.max(1, end - maxBtns + 1);

            request.setAttribute("sort", sort);
            request.setAttribute("envios", envios);
            request.setAttribute("total", total);
            request.setAttribute("page", page);
            request.setAttribute("pageSize", pageSize);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("from", from);
            request.setAttribute("to", to);
            request.setAttribute("start", start);
            request.setAttribute("end", end);
            request.getRequestDispatcher("/WEB-INF/pages/admin/AEnvios.jsp").forward(request, response);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
