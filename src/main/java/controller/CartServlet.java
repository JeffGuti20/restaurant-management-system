package controller;

import dao.ProductoDAO;
import dao.PedidoDAO;
import dao.DetallePedidoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.CarritoItem;
import model.Producto;
import model.Pedido;
import model.DetallePedido;

@WebServlet("/user/cart/*")
public class CartServlet extends HttpServlet {
    private ProductoDAO productoDAO = new ProductoDAO();
    private PedidoDAO pedidoDAO = new PedidoDAO();
    private DetallePedidoDAO detalleDAO = new DetallePedidoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();
        if (path == null) {
            response.sendRedirect(request.getContextPath() + "/user/menu");
            return;
        }

        HttpSession session = request.getSession();
        List<CarritoItem> cart = (List<CarritoItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }

        try {
            switch (path) {
                case "/add":
                    int productId = Integer.parseInt(request.getParameter("productId"));
                    Producto p = productoDAO.obtenerPorId(productId);
                    if (p != null) {
                        boolean exists = false;
                        for (CarritoItem item : cart) {
                            if (item.getId() == p.getId()) {
                                item.incrementarCantidad(1);
                                exists = true;
                                break;
                            }
                        }
                        if (!exists) {
                            cart.add(new CarritoItem(p.getId(), p.getNombre(), p.getPrecio(), 1));
                        }
                    }
                    break;

                case "/remove":
                    int removeId = Integer.parseInt(request.getParameter("id"));
                    cart.removeIf(item -> item.getId() == removeId);
                    break;

                case "/update":
                    int updateId = Integer.parseInt(request.getParameter("id"));
                    int cantidad = Integer.parseInt(request.getParameter("cantidad"));
                    for (CarritoItem item : cart) {
                        if (item.getId() == updateId) {
                            item.setCantidad(cantidad);
                            break;
                        }
                    }
                    break;

                case "/clear":
                    cart.clear();
                    break;

                case "/checkout":
                    if (cart != null && !cart.isEmpty()) {
                        // Crear pedido
                        Pedido pedido = new Pedido();
                        pedido.setIdUsuario((Integer) session.getAttribute("authUserId")); // asumir que guardas id_usuario en sesión
                        pedido.setTotal(cart.stream().mapToDouble(CarritoItem::getSubtotal).sum());
                        pedido.setEstado("Pendiente");

                        int idPedido = pedidoDAO.insertarPedido(pedido);

                        // Insertar detalles del pedido
                        for (CarritoItem item : cart) {
                            DetallePedido detalle = new DetallePedido();
                            detalle.setIdPedido(idPedido);
                            detalle.setIdProducto(item.getId());
                            detalle.setCantidad(item.getCantidad());
                            detalle.setSubtotal(item.getSubtotal());
                            detalleDAO.insertarDetalle(detalle);
                        }

                        // Vaciar carrito
                        cart.clear();
                        session.setAttribute("cart", cart);
                    }
                    response.sendRedirect(request.getContextPath() + "/user/menu");
                    return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.sendRedirect(request.getContextPath() + "/user/menu");
    }
}
