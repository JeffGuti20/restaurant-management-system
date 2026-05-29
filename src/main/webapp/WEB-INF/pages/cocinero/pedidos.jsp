<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Pedido" %>
<%
    List<Pedido> pedidos = (List<Pedido>) request.getAttribute("pedidos");
    String ctx = request.getContextPath();
%>
<link rel="stylesheet" href="<%=ctx%>/resources/css/pedidos.css">

<h1>Pedidos Pendientes 🍳</h1>
<% if(pedidos != null && !pedidos.isEmpty()) { 
       for(Pedido p : pedidos) { %>
<div class="pedido-card">
    <div class="pedido-info">
        <span>ID: <%= p.getIdPedido() %></span>
        <span>Total: <%= p.getTotal() %> ₡</span>
        <span class="status-<%= p.getEstado().toLowerCase().replace(" ", "-") %>">
            Estado: <%= p.getEstado() %>
        </span>
        <span>Fecha: <%= p.getFecha() %></span>
    </div>
    <div class="pedido-actions">
        <% if(!"Entregado".equals(p.getEstado())) { %>
        <form method="post" action="<%= ctx %>/cocinero/pedidos/update">
            <input type="hidden" name="idPedido" value="<%= p.getIdPedido() %>">
            
            <select name="estado">
                <option value="Pendiente" <%= "Pendiente".equals(p.getEstado())?"selected":"" %>>Pendiente</option>
                <option value="Preparando" <%= "Preparando".equals(p.getEstado())?"selected":"" %>>Preparando</option>
                <option value="Listo para envío" <%= "Listo para envio".equals(p.getEstado())?"selected":"" %>>Listo para envío</option>
            </select>
            <button type="submit">Actualizar</button>
        </form>
        <% } %>
    </div>
</div>
<%   } 
   } else { %>
<p>No hay pedidos pendientes actualmente.</p>
<% } %>

<!-- 🔒 Botón Cerrar Sesión -->
<div class="actions-global">
    <form method="post" action="<%= ctx %>/logout">
        <button type="submit">Volver al Login</button>
    </form>
</div>
