<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="dao.ProductoDAO, dao.UsuarioDAO, dao.PedidoDAO, model.Producto, model.Usuario, model.Pedido, java.util.List" %>
<%
    String ctx = request.getContextPath();

    ProductoDAO productoDAO = new ProductoDAO();
    UsuarioDAO usuarioDAO = new UsuarioDAO();
    PedidoDAO pedidoDAO = new PedidoDAO();

    int totalProductos = productoDAO.listarTodos().size();
    int totalUsuarios = usuarioDAO.listarTodos().size();
    int totalPedidos = pedidoDAO.listarTodos().size();

    List<Pedido> pedidosRecientes = pedidoDAO.listarRecientes(5);

    String username = (String) session.getAttribute("authUsername");
    if(username == null){
        response.sendRedirect(ctx + "/login");
        return;
    }
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Dashboard Admin</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="<%=ctx%>/resources/css/usuarios.css" rel="stylesheet">
</head>
<body>

<div class="admin-container" style="display:flex; min-height:100vh;">

    <aside style="width:250px; background:#6f1a0b; color:#fff; padding:20px; box-sizing:border-box; display:flex; flex-direction:column;">
        <div style="margin-bottom:30px; display:flex; align-items:center; gap:10px;">
            <img src="<%=ctx%>/resources/img/logo.jpeg" style="width:50px; height:50px; border-radius:12px;">
            <span style="font-size:20px; font-weight:bold;">BestCook</span>
        </div>
        
        <nav style="flex:1;">
  <ul style="list-style:none; padding:0; margin:0;">
    <li><a href="<%=ctx%>/admin/productos" style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px; background:#92221a;">Productos</a></li>
    <li><a href="<%=ctx%>/admin/usuarios"  style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Usuarios</a></li>
    <li><a href="<%=ctx%>/admin/pedidos"   style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Pedidos</a></li>
    <!-- AQUÍ EL CAMBIO -->
    <li><a href="<%=ctx%>/admin/aenvios"   style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Envíos</a></li>
    <li><a href="<%=ctx%>/admin/categorias"style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Categorías</a></li>
  </ul>
</nav>


        <a href="<%=ctx%>/logout" style="margin-top:auto; display:block; padding:12px; background:#e63946; text-align:center; border-radius:8px; color:#fff; text-decoration:none; font-weight:bold;">
            Cerrar sesión
        </a>
    </aside>


    <main class="admin-main" style="flex:1; background:#f9f9f9; padding:20px;">
        <h2>Dashboard</h2>

        <div style="display:flex; flex-wrap:wrap; gap:20px; margin-top:20px;">
            <div class="card p-3" style="flex:1 1 200px; border-radius:12px; box-shadow:0 3px 10px rgba(0,0,0,0.1);">
                <h5>Productos</h5>
                <p>Total: <strong><%= totalProductos %></strong></p>
            </div>
            <div class="card p-3" style="flex:1 1 200px; border-radius:12px; box-shadow:0 3px 10px rgba(0,0,0,0.1);">
                <h5>Usuarios</h5>
                <p>Total: <strong><%= totalUsuarios %></strong></p>
            </div>
            <div class="card p-3" style="flex:1 1 200px; border-radius:12px; box-shadow:0 3px 10px rgba(0,0,0,0.1);">
                <h5>Pedidos</h5>
                <p>Total: <strong><%= totalPedidos %></strong></p>
            </div>
        </div>

        <div style="margin-top:40px;">
            <h3>Pedidos recientes</h3>
            <table class="table table-striped table-hover">
                <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Usuario</th>
                        <th>Total</th>
                        <th>Estado</th>
                        <th>Fecha</th>
                    </tr>
                </thead>
                <tbody>
                    <% for(Pedido p : pedidosRecientes) { %>
                        <tr>
                            <td><%= p.getIdPedido() %></td>
                            <td><%= p.getUsuario() != null ? p.getUsuario().getNombre() : p.getIdUsuario() %></td>
                            <td>$<%= p.getTotal() %></td>
                            <td><%= p.getEstado() %></td>
                            <td><%= p.getFecha() %></td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
