package controller;

import dao.PedidoDAO;
import dao.DetallePedidoDAO;
import dao.EnvioDAO;
import model.Pedido;
import model.CarritoItem;
import model.DetallePedido;
import model.Envio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebServlet("/cocinero/pedidos/*")
public class PedidoServlet extends HttpServlet {

    private PedidoDAO pedidoDAO = new PedidoDAO();
    private DetallePedidoDAO detalleDAO = new DetallePedidoDAO();
    private EnvioDAO envioDAO = new EnvioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer idUsuario = (Integer) session.getAttribute("authUserId");

        if(idUsuario == null){
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();

        try {
            if (path == null || "/list".equals(path)) {
                // Cocinero ve pedidos Pendiente o Preparando
                List<Pedido> pedidos = pedidoDAO.obtenerPedidosPorEstados(
                        Arrays.asList("Pendiente", "Preparando")
                );

                request.setAttribute("pedidos", pedidos);
                request.getRequestDispatcher("/WEB-INF/pages/cocinero/pedidos.jsp")
                        .forward(request, response);

            } else {
                response.sendError(404, "Página no encontrada");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Error al obtener pedidos");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer idUsuario = (Integer) session.getAttribute("authUserId");

        if(idUsuario == null){
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();

        try {
            if("/add".equals(path)){
                List<CarritoItem> cart = (List<CarritoItem>) session.getAttribute("cart");
                if(cart != null && !cart.isEmpty()){
                    double total = cart.stream().mapToDouble(CarritoItem::getSubtotal).sum();

                    Pedido pedido = new Pedido();
                    pedido.setIdUsuario(idUsuario);
                    pedido.setTotal(total);
                    pedido.setEstado("Pendiente");
                    int idPedido = pedidoDAO.insertarPedido(pedido);

                    for(CarritoItem item : cart){
                        DetallePedido detalle = new DetallePedido();
                        detalle.setIdPedido(idPedido);
                        detalle.setIdProducto(item.getId());
                        detalle.setCantidad(item.getCantidad());
                        detalle.setSubtotal(item.getSubtotal());
                        detalleDAO.insertarDetalle(detalle);
                    }

                    cart.clear();
                    session.setAttribute("cart", cart);
                }
                response.sendRedirect(request.getContextPath() + "/user/menu");

            } else if("/update".equals(path)){
                int idPedido = Integer.parseInt(request.getParameter("idPedido"));
                String nuevoEstado = request.getParameter("estado");
                pedidoDAO.actualizarEstado(idPedido, nuevoEstado);

                // 🔹 Crear envío si el pedido está listo para envío
                if("Listo para envi­o".equals(nuevoEstado)){
                    try {
                        Pedido pedido = pedidoDAO.obtenerPedidoPorId(idPedido);
                        if(pedido == null){
                            System.err.println("No se encontró el pedido con ID: " + idPedido);
                        } else {
                            System.out.println("Pedido listo para envio: " + idPedido);

                            // Obtener dirección segura
                            String direccion = "Sin dirección";
                            if(pedido.getUsuario() != null && pedido.getUsuario().getDireccion() != null){
                                direccion = pedido.getUsuario().getDireccion();
                            } else {
                                System.err.println("Usuario o dirección del pedido es null para pedido ID: " + idPedido);
                            }

                            Envio envio = new Envio();
                            envio.setIdPedido(pedido.getIdPedido());
                            envio.setDireccionEntrega(direccion);
                            envio.setRepartidor(105); // repartidor fijo
                            envio.setEstadoEnvio("Empacando");

                            int idEnvio = envioDAO.insertarEnvio(envio);
                            if(idEnvio > 0){
                                System.out.println("Envío insertado correctamente con ID: " + idEnvio);
                            } else {
                                System.err.println("No se pudo insertar el envío para pedido ID: " + idPedido);
                            }
                        }
                    } catch(Exception e){
                        System.err.println("Error creando envío para pedido ID: " + idPedido);
                        e.printStackTrace();
                        throw new ServletException("No se pudo crear el envío", e);
                    }
                }

                response.sendRedirect(request.getContextPath() + "/cocinero/pedidos/list");

            } else {
                response.sendError(404, "Acción no encontrada");
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
