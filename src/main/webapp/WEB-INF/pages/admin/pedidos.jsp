<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Pedido" %>
<%
    String ctx = request.getContextPath();
    String username = (String) session.getAttribute("authUsername");
    if(username == null){
        response.sendRedirect(ctx + "/login");
        return;
    }
    List<Pedido> pedidos = (List<Pedido>) request.getAttribute("pedidos");
    String estado = (String) request.getAttribute("estado");
    String sort = (String) request.getAttribute("sort");

    String pageStr = request.getParameter("page");
    String pageSizeStr = request.getParameter("pageSize");
    int pageNum = 1;
    if(pageStr != null && !pageStr.isEmpty()) pageNum = Integer.parseInt(pageStr);
    int pageSize = 10;
    if(pageSizeStr != null && !pageSizeStr.isEmpty()) pageSize = Integer.parseInt(pageSizeStr);

    Integer totalAttr = (Integer) request.getAttribute("total");
    int total = totalAttr != null ? totalAttr : (pedidos != null ? pedidos.size() : 0);
    int totalPages = (int)Math.ceil((total == 0 ? 1 : total) * 1.0 / pageSize);
    if(totalPages == 0) totalPages = 1;
    if(pageNum > totalPages) pageNum = totalPages;

    String qEstado = estado != null ? java.net.URLEncoder.encode(estado, "UTF-8") : "";
    String qSort = sort != null ? java.net.URLEncoder.encode(sort, "UTF-8") : "";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Pedidos</title>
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
                <li><a href="<%=ctx%>/admin/productos" style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Productos</a></li>
                <li><a href="<%=ctx%>/admin/usuarios"  style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Usuarios</a></li>
                <li><a href="<%=ctx%>/admin/pedidos"   style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px; background:#92221a;">Pedidos</a></li>
                
                <li><a href="<%=ctx%>/admin/aenvios"   style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Envíos</a></li>
                <li><a href="<%=ctx%>/admin/categorias"style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Categorías</a></li>
            </ul>
        </nav>
        <a href="<%=ctx%>/logout" style="margin-top:auto; display:block; padding:12px; background:#e63946; text-align:center; border-radius:8px; color:#fff; text-decoration:none; font-weight:bold;">Cerrar sesión</a>
    </aside>

    <main class="admin-main" style="flex:1; background:#f9f9f9; padding:20px;">
        <div class="d-flex align-items-center justify-content-between mb-3">
            <h2 class="m-0">Pedidos</h2>
            <form method="get" action="<%=ctx%>/admin/pedidos" class="d-flex align-items-center gap-2">
                <label class="fw-semibold">Estado</label>
                <select name="estado" class="form-select" style="width:220px;">
                    <option value="Todos"      <%= "Todos".equals(estado) ? "selected" : "" %>>Todos</option>
                    <option value="Pendiente"  <%= "Pendiente".equals(estado) ? "selected" : "" %>>Pendiente</option>
                    <option value="Preparando" <%= "Preparando".equals(estado) ? "selected" : "" %>>Preparando</option>
                    <option value="Listo para envío" <%= "Listo para envio".equals(estado) ? "selected" : "" %>>Listo para envío</option>
                    <option value="Entregado"  <%= "Entregado".equals(estado) ? "selected" : "" %>>Entregado</option>
                    <option value="Cancelado"  <%= "Cancelado".equals(estado) ? "selected" : "" %>>Cancelado</option>
                </select>
                <label class="fw-semibold">Ordenar por</label>
                <select name="sort" class="form-select" style="width:240px;" onchange="this.form.submit()">
                    <option value="reciente" <%= "reciente".equals(sort) ? "selected" : "" %>>Más reciente</option>
                    <option value="antiguo"  <%= "antiguo".equals(sort)  ? "selected" : "" %>>Más antiguo</option>
                    <option value="cliente"  <%= "cliente".equals(sort)  ? "selected" : "" %>>Nombre del cliente (A–Z)</option>
                    <option value="total"    <%= "total".equals(sort)    ? "selected" : "" %>>Total (mayor a menor)</option>
                </select>
                <select name="pageSize" class="form-select" style="width:120px;">
                    <option value="5"  <%= pageSize==5  ? "selected":"" %>>5</option>
                    <option value="10" <%= pageSize==10 ? "selected":"" %>>10</option>
                    <option value="20" <%= pageSize==20 ? "selected":"" %>>20</option>
                    <option value="50" <%= pageSize==50 ? "selected":"" %>>50</option>
                </select>
                <input type="hidden" name="page" value="1">
                <button type="submit" class="btn btn-primary">Aplicar</button>
            </form>
        </div>

        <div class="card p-3" style="border-radius:12px; box-shadow:0 3px 10px rgba(0,0,0,0.06);">
            <div class="table-responsive">
                <table class="table table-striped table-hover align-middle">
                    <thead class="table-dark">
                        <tr>
                            <th>ID Pedido</th>
                            <th>Cliente</th>
                            <th>Total</th>
                            <th>Estado</th>
                            <th>Fecha</th>
                            <th style="width:120px;">Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%
                            if (pedidos != null && !pedidos.isEmpty()) {
                                for (Pedido p : pedidos) {
                                    String cliente = (p.getUsuario()!=null && p.getUsuario().getNombre()!=null)
                                                     ? p.getUsuario().getNombre()
                                                     : String.valueOf(p.getIdUsuario());
                        %>
                            <tr>
                                <td>#<%= p.getIdPedido() %></td>
                                <td><%= cliente %></td>
                                <td>₡<%= String.format("%.2f", p.getTotal()) %></td>
                                <td><span class="badge bg-secondary"><%= p.getEstado() %></span></td>
                                <td><%= p.getFecha() %></td>
                                <td>
                                    <form method="get" action="<%= ctx %>/admin/pedidos/detalle" class="d-inline">
                                        <input type="hidden" name="id" value="<%= p.getIdPedido() %>">
                                        <button type="submit" class="btn btn-sm btn-outline-primary">Ver</button>
                                    </form>
                                </td>
                            </tr>
                        <%
                                }
                            } else {
                        %>
                            <tr>
                                <td colspan="6" class="text-center text-muted">No hay pedidos</td>
                            </tr>
                        <%
                            }
                        %>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="d-flex justify-content-between align-items-center mt-3">
            <div class="text-muted">Mostrando página <%=pageNum%> de <%=totalPages%> (<%=total%> en total)</div>
            <nav aria-label="Paginación">
                <ul class="pagination mb-0">
                    <li class="page-item <%= pageNum<=1 ? "disabled":"" %>">
                        <a class="page-link" href="<%=ctx%>/admin/pedidos?estado=<%=qEstado%>&sort=<%=qSort%>&page=<%=pageNum-1%>&pageSize=<%=pageSize%>">‹</a>
                    </li>
                    <%
                        int maxBtns = 7;
                        int start = Math.max(1, pageNum - 3);
                        int end = Math.min(totalPages, start + maxBtns - 1);
                        if(end - start + 1 < maxBtns) start = Math.max(1, end - maxBtns + 1);
                        for(int i=start;i<=end;i++){
                    %>
                    <li class="page-item <%= i==pageNum ? "active":"" %>">
                        <a class="page-link" href="<%=ctx%>/admin/pedidos?estado=<%=qEstado%>&sort=<%=qSort%>&page=<%=i%>&pageSize=<%=pageSize%>"><%=i%></a>
                    </li>
                    <% } %>
                    <li class="page-item <%= pageNum>=totalPages ? "disabled":"" %>">
                        <a class="page-link" href="<%=ctx%>/admin/pedidos?estado=<%=qEstado%>&sort=<%=qSort%>&page=<%=pageNum+1%>&pageSize=<%=pageSize%>">›</a>
                    </li>
                </ul>
            </nav>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
