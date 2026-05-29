<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Categoria" %>
<%
    String ctx = request.getContextPath();
    String username = (String) session.getAttribute("authUsername");
    if(username == null){
        response.sendRedirect(ctx + "/login");
        return;
    }
    List<Categoria> categorias = (List<Categoria>) request.getAttribute("categorias");

    Integer totalAttr = (Integer) request.getAttribute("total");
    int total = totalAttr != null ? totalAttr : (categorias != null ? categorias.size() : 0);

    Integer pageAttr = (Integer) request.getAttribute("page");
    int pageNum = pageAttr != null ? pageAttr : 1;

    Integer pageSizeAttr = (Integer) request.getAttribute("pageSize");
    int pageSize = pageSizeAttr != null ? pageSizeAttr : 10;

    Integer totalPagesAttr = (Integer) request.getAttribute("totalPages");
    int totalPages = totalPagesAttr != null ? totalPagesAttr : 1;

    Integer fromAttr = (Integer) request.getAttribute("from");
    int from = fromAttr != null ? fromAttr : 0;

    Integer toAttr = (Integer) request.getAttribute("to");
    int to = toAttr != null ? toAttr : 0;

    Integer startAttr = (Integer) request.getAttribute("start");
    int start = startAttr != null ? startAttr : 1;

    Integer endAttr = (Integer) request.getAttribute("end");
    int end = endAttr != null ? endAttr : totalPages;
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Categorías</title>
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
    <li><a href="<%=ctx%>/admin/productos" style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;;">Productos</a></li>
    <li><a href="<%=ctx%>/admin/usuarios"  style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Usuarios</a></li>
    <li><a href="<%=ctx%>/admin/pedidos"   style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Pedidos</a></li>
   
    <li><a href="<%=ctx%>/admin/aenvios"   style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Envíos</a></li>
    <li><a href="<%=ctx%>/admin/categorias"style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;background:#92221a">Categorías</a></li>
  </ul>
</nav>


        <a href="<%=ctx%>/logout" style="margin-top:auto; display:block; padding:12px; background:#e63946; text-align:center; border-radius:8px; color:#fff; text-decoration:none; font-weight:bold;">
            Cerrar sesión
        </a>
    </aside>


    <main class="admin-main" style="flex:1; background:#f9f9f9; padding:20px;">
        <div class="d-flex align-items-center justify-content-between mb-3" style="flex-wrap:wrap; gap:10px;">
            <h2 class="m-0">Categorías</h2>
            <div class="d-flex align-items-center gap-2">
                <form method="get" action="<%=ctx%>/admin/categorias" class="d-flex align-items-center gap-2">
                    <select name="pageSize" class="form-select" style="width:120px;">
                        <option value="5"  <%= pageSize==5  ? "selected":"" %>>5</option>
                        <option value="10" <%= pageSize==10 ? "selected":"" %>>10</option>
                        <option value="20" <%= pageSize==20 ? "selected":"" %>>20</option>
                        <option value="50" <%= pageSize==50 ? "selected":"" %>>50</option>
                    </select>
                    <input type="hidden" name="page" value="1">
                    <button type="submit" class="btn btn-outline-secondary">Aplicar</button>
                </form>
                <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#modalAgregar">Agregar categoría</button>
            </div>
        </div>

        <div class="card p-3" style="border-radius:12px; box-shadow:0 3px 10px rgba(0,0,0,0.06);">
            <div class="table-responsive">
                <table class="table table-striped table-hover align-middle">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th style="width:220px;">Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%
                            if (categorias != null && !categorias.isEmpty()) {
                                for (Categoria c : categorias) {
                        %>
                            <tr>
                                <td><%= c.getId() %></td>
                                <td><%= c.getNombre() %></td>
                                <td>
                                    <button class="btn btn-warning btn-sm"
                                            data-bs-toggle="modal"
                                            data-bs-target="#modalEditar"
                                            data-id="<%= c.getId() %>"
                                            data-nombre="<%= c.getNombre() %>">
                                        Editar
                                    </button>
                                    <form method="post" action="<%=ctx%>/admin/categorias" class="d-inline" onsubmit="return confirm('¿Eliminar esta categoría?');">
                                        <input type="hidden" name="action" value="eliminar">
                                        <input type="hidden" name="id" value="<%= c.getId() %>">
                                        <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                    </form>
                                </td>
                            </tr>
                        <%
                                }
                            } else {
                        %>
                            <tr>
                                <td colspan="3" class="text-center text-muted">No hay categorías</td>
                            </tr>
                        <%
                            }
                        %>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="d-flex justify-content-between align-items-center mt-3">
            <div class="text-muted">Mostrando <%=from%>–<%=to%> de <%=total%></div>
            <nav aria-label="Paginación">
                <ul class="pagination mb-0">
                    <li class="page-item <%= pageNum<=1 ? "disabled":"" %>">
                        <a class="page-link" href="<%=ctx%>/admin/categorias?page=<%=pageNum-1%>&pageSize=<%=pageSize%>">‹</a>
                    </li>
                    <%
                        for(int i=start;i<=end;i++){
                    %>
                    <li class="page-item <%= i==pageNum ? "active":"" %>">
                        <a class="page-link" href="<%=ctx%>/admin/categorias?page=<%=i%>&pageSize=<%=pageSize%>"><%=i%></a>
                    </li>
                    <% } %>
                    <li class="page-item <%= pageNum>=totalPages ? "disabled":"" %>">
                        <a class="page-link" href="<%=ctx%>/admin/categorias?page=<%=pageNum+1%>&pageSize=<%=pageSize%>">›</a>
                    </li>
                </ul>
            </nav>
        </div>
    </main>
</div>

<div class="modal fade" id="modalAgregar" tabindex="-1" aria-hidden="true">
  <div class="modal-dialog">
    <div class="modal-content">
      <form action="<%=ctx%>/admin/categorias" method="post">
        <input type="hidden" name="action" value="agregar">
        <div class="modal-header">
          <h5 class="modal-title">Agregar categoría</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
        </div>
        <div class="modal-body">
          <div class="mb-3">
            <label>Nombre</label>
            <input type="text" name="nombre" class="form-control" required maxlength="80">
          </div>
        </div>
        <div class="modal-footer">
          <button type="submit" class="btn btn-primary">Guardar</button>
          <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
        </div>
      </form>
    </div>
  </div>
</div>

<div class="modal fade" id="modalEditar" tabindex="-1" aria-hidden="true">
  <div class="modal-dialog">
    <div class="modal-content">
      <form action="<%=ctx%>/admin/categorias" method="post">
        <input type="hidden" name="action" value="editar">
        <input type="hidden" name="id" id="edit-id">
        <div class="modal-header">
          <h5 class="modal-title">Editar categoría</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
        </div>
        <div class="modal-body">
          <div class="mb-3">
            <label>Nombre</label>
            <input type="text" name="nombre" id="edit-nombre" class="form-control" required maxlength="80">
          </div>
        </div>
        <div class="modal-footer">
          <button type="submit" class="btn btn-primary">Actualizar</button>
          <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
        </div>
      </form>
    </div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
document.addEventListener("DOMContentLoaded", function(){
  const modalEdit = document.getElementById('modalEditar');
  modalEdit.addEventListener('show.bs.modal', function(event) {
    const btn = event.relatedTarget;
    document.getElementById('edit-id').value = btn.getAttribute('data-id');
    document.getElementById('edit-nombre').value = btn.getAttribute('data-nombre');
  });
});
</script>
</body>
</html>
