<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, java.util.Map" %>
<%@ page import="model.DetallePedido" %>
<%
  String ctx = request.getContextPath();
  String username = (String) session.getAttribute("authUsername");
  if(username == null){ response.sendRedirect(ctx + "/login"); return; }
  Integer idPedido = (Integer) request.getAttribute("idPedido");
  List<DetallePedido> detalles = (List<DetallePedido>) request.getAttribute("detalles");
  Map<Integer,String> nombres = (Map<Integer,String>) request.getAttribute("nombres");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
  <meta charset="UTF-8">
  <title>Pedido #<%= idPedido %></title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="<%=ctx%>/resources/css/usuarios.css" rel="stylesheet">
</head>
<body>
<div class="admin-container" style="display:flex; min-height:100vh;">
  <aside style="width:250px; background:#6f1a0b; color:#fff; padding:20px; display:flex; flex-direction:column;">
    <div style="margin-bottom:30px; display:flex; align-items:center; gap:10px;">
      <img src="<%=ctx%>/resources/img/logo.jpeg" style="width:50px; height:50px; border-radius:12px;">
      <span style="font-size:20px; font-weight:bold;">BestCook</span>
    </div>
    <nav style="flex:1;">
      <ul style="list-style:none; padding:0; margin:0;">
        <li><a href="<%=ctx%>/admin/productos" class="nav-link" style="color:#fff;">Productos</a></li>
        <li><a href="<%=ctx%>/admin/usuarios" class="nav-link" style="color:#fff;">Usuarios</a></li>
        <li><a href="<%=ctx%>/admin/pedidos" class="nav-link" style="color:#fff; background:#92221a; border-radius:6px; padding:8px 10px;">Pedidos</a></li>
        <li><a href="<%=ctx%>/admin/roles" class="nav-link" style="color:#fff;">Roles</a></li>
        <li><a href="<%=ctx%>/admin/aenvios" class="nav-link" style="color:#fff;">Envíos</a></li>
        <li><a href="<%=ctx%>/admin/categorias" class="nav-link" style="color:#fff;">Categorías</a></li>
      </ul>
    </nav>
    <a href="<%=ctx%>/logout" style="margin-top:auto; display:block; padding:12px; background:#e63946; text-align:center; border-radius:8px; color:#fff; text-decoration:none; font-weight:bold;">Cerrar sesión</a>
  </aside>

  <main class="admin-main" style="flex:1; background:#f9f9f9; padding:20px;">
    <div class="d-flex align-items-center justify-content-between mb-3">
      <h2 class="m-0">Detalle del Pedido #<%= idPedido %></h2>
      <a class="btn btn-secondary" href="<%= ctx %>/admin/pedidos">Volver</a>
    </div>

    <div class="card p-3" style="border-radius:12px; box-shadow:0 3px 10px rgba(0,0,0,0.06);">
      <div class="table-responsive">
        <table class="table table-striped align-middle">
          <thead class="table-dark">
            <tr>
              <th>Producto</th>
              <th>Cantidad</th>
              <th>Subtotal</th>
            </tr>
          </thead>
          <tbody>
          <%
            double total = 0.0;
            if (detalles != null) {
              for (DetallePedido d : detalles) {
                String nombre = nombres != null ? nombres.getOrDefault(d.getIdProducto(), "#" + d.getIdProducto()) : ("#" + d.getIdProducto());
                total += d.getSubtotal();
          %>
            <tr>
              <td><%= nombre %></td>
              <td><%= d.getCantidad() %></td>
              <td>₡<%= String.format("%.2f", d.getSubtotal()) %></td>
            </tr>
          <%
              }
            }
          %>
          </tbody>
          <tfoot>
            <tr>
              <td></td>
              <td class="fw-bold">Total</td>
              <td class="fw-bold">₡<%= String.format("%.2f", total) %></td>
            </tr>
          </tfoot>
        </table>
      </div>
    </div>
  </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
