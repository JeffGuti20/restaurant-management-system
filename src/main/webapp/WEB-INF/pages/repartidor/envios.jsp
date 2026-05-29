<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Envio" %>
<%
    List<Envio> envios = (List<Envio>) request.getAttribute("envios");
    String ctx = request.getContextPath();
%>
<link rel="stylesheet" href="<%=ctx%>/resources/css/envios.css">

<h1>Mis Envíos 🛵</h1>
<% if(envios != null && !envios.isEmpty()) { 
       for(Envio e : envios) { %>
<div class="envio-card">
    <div class="envio-info">
        <span>ID Envío: <%= e.getIdEnvio() %></span>
        <span>Pedido: <%= e.getIdPedido() %></span>
        <span>Dirección: <%= e.getDireccionEntrega() %></span>
        <span class="status-<%= e.getEstadoEnvio().toLowerCase().replace(" ","-") %>">
            Estado: <%= e.getEstadoEnvio() %>
        </span>
        <span>Fecha: <%= e.getFechaEntrega() != null ? e.getFechaEntrega() : "-" %></span>
    </div>
    <div class="envio-actions">
        <form method="post" action="<%= ctx %>/repartidor/envios/update">
            <input type="hidden" name="idEnvio" value="<%= e.getIdEnvio() %>">
            <select name="estado">
                <option value="Empacando" <%= "Empacando".equals(e.getEstadoEnvio())?"selected":"" %>>Empacando</option>
                <option value="En camino" <%= "En camino".equals(e.getEstadoEnvio())?"selected":"" %>>En camino</option>
            </select>
            <button type="submit">Actualizar</button>
        </form>
        <% if(!"Entregado".equals(e.getEstadoEnvio())) { %>
        <form method="post" action="<%= ctx %>/repartidor/envios/finalizar">
            <input type="hidden" name="idEnvio" value="<%= e.getIdEnvio() %>">
            <button type="submit">Marcar Entregado ✅</button>
        </form>
        <% } %>
    </div>
</div>
<%   } 
   } else { %>
<p>No tienes envíos asignados por el momento.</p>
<% } %>

<!-- 🔒 Botón Cerrar Sesión -->
<div class="actions-global">
    <form method="post" action="<%= ctx %>/logout">
        <button type="submit">Volver al Login</button>
    </form>
</div>
