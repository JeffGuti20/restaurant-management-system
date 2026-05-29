package controller;

import dao.EnvioDAO;
import dao.DetallePedidoDAO;
import dao.ProductoDAO;
import model.Envio;
import model.DetallePedido;
import model.Producto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@WebServlet("/repartidor/envios/*")
public class EnvioServlet extends HttpServlet {

    private final EnvioDAO envioDAO = new EnvioDAO();
    private final DetallePedidoDAO detalleDAO = new DetallePedidoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer idRepartidor = (Integer) session.getAttribute("authUserId");

        if (idRepartidor == null) {
            response.sendRedirect(request.getContextPath() + "/login");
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
                request.getRequestDispatcher("/WEB-INF/pages/repartidor/pedidoDetalle.jsp").forward(request, response);
                return;
            }

            List<Envio> envios = envioDAO.obtenerEnviosPorRepartidor(idRepartidor);
            request.setAttribute("envios", envios);
            request.getRequestDispatcher("/WEB-INF/pages/repartidor/envios.jsp").forward(request, response);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer idRepartidor = (Integer) session.getAttribute("authUserId");

        if (idRepartidor == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            String path = request.getPathInfo() == null ? "" : request.getPathInfo();

            if ("/finalizar".equals(path)) {
                int idEnvio = Integer.parseInt(request.getParameter("idEnvio"));
                envioDAO.finalizarEnvio(idEnvio, LocalDateTime.now());
                response.sendRedirect(request.getContextPath() + "/repartidor/envios");
                return;
            }

            if ("/update".equals(path)) {
                int idEnvio = Integer.parseInt(request.getParameter("idEnvio"));
                String nuevoEstado = request.getParameter("estado");
                envioDAO.actualizarEstado(idEnvio, nuevoEstado);
                response.sendRedirect(request.getContextPath() + "/repartidor/envios");
                return;
            }

            response.sendError(404);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
