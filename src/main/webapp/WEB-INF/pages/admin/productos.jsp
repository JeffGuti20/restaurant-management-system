<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Producto" %>
<%@ page import="model.Categoria" %>
<%@ page import="dao.ProductoDAO" %>
<%
    String ctx = request.getContextPath();
    String username = (String) session.getAttribute("authUsername");
    if(username == null) {
        response.sendRedirect(ctx + "/login");
        return;
    }

    String filtroCategoriaStr = request.getParameter("categoriaFiltro");
    String busqueda = request.getParameter("busqueda");
    String pageStr = request.getParameter("page");
    String pageSizeStr = request.getParameter("pageSize");

    int filtroCategoria = 0;
    if(filtroCategoriaStr != null && !filtroCategoriaStr.isEmpty()) filtroCategoria = Integer.parseInt(filtroCategoriaStr);

    int pageNum = 1;
    if(pageStr != null && !pageStr.isEmpty()) pageNum = Integer.parseInt(pageStr);
    if(pageNum < 1) pageNum = 1;

    int pageSize = 7; // <-- PAGE SIZE DEFAULT = 7
    if(pageSizeStr != null && !pageSizeStr.isEmpty()) pageSize = Integer.parseInt(pageSizeStr);
    if(pageSize <= 0) pageSize = 7;

    ProductoDAO dao = new ProductoDAO();
    List<Categoria> categorias = dao.listarCategorias();

    int total = dao.contarActivos(filtroCategoria, busqueda);
    int totalPages = (int)Math.ceil(total * 1.0 / pageSize);
    if(totalPages == 0) totalPages = 1;
    if(pageNum > totalPages) pageNum = totalPages;

    int offset = (pageNum - 1) * pageSize;
    List<Producto> productos = dao.listarActivosPaginado(filtroCategoria, busqueda, offset, pageSize);

    String qBusq = busqueda != null ? java.net.URLEncoder.encode(busqueda, "UTF-8") : "";
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Gestión de Productos</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link rel="stylesheet" href="<%=ctx%>/resources/css/productos.css">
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
               
                <li><a href="<%=ctx%>/admin/aenvios"   style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Envíos</a></li>
                <li><a href="<%=ctx%>/admin/categorias"style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px;">Categorías</a></li>
            </ul>
        </nav>
        <a href="<%=ctx%>/logout" style="margin-top:auto; display:block; padding:12px; background:#e63946; text-align:center; border-radius:8px; color:#fff; text-decoration:none; font-weight:bold;">
            Cerrar sesión
        </a>
    </aside>

    <main class="admin-main" style="flex:1; background:#f9f9f9; padding:20px;">
        <h2>Gestión de Productos</h2>

        <a href="<%=ctx%>/admin/adminDashboard" 
           class="btn btn-secondary mb-3 d-inline-flex align-items-center" 
           style="gap:8px; font-weight:500;">
           <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" 
                class="bi bi-arrow-left" viewBox="0 0 16 16">
             <path fill-rule="evenodd" 
                   d="M15 8a.5.5 0 0 1-.5.5H2.707l4.147 4.146a.5.5 0 0 1-.708.708l-5-5a.5.5 0 0 1 0-.708l5-5a.5.5 0 1 1 .708.708L2.707 7.5H14.5A.5.5 0 0 1 15 8z"/>
           </svg>
           Volver al Menú
        </a>

        <div class="d-flex align-items-center justify-content-between mb-3" style="flex-wrap:wrap; gap:10px;">
            <form method="get" action="<%=ctx%>/admin/productos" class="d-flex align-items-center gap-2" style="flex-wrap:wrap;">
                <input type="text" name="busqueda" placeholder="Buscar producto..." value="<%= busqueda != null ? busqueda : "" %>" class="form-control" style="width:220px;">
                <select name="categoriaFiltro" class="form-select" style="width:200px;">
                    <option value="0">Todas las categorías</option>
                    <% for(Categoria c : categorias) { %>
                        <option value="<%=c.getId()%>" <%= (filtroCategoria == c.getId() ? "selected" : "") %>><%=c.getNombre()%></option>
                    <% } %>
                </select>
                <select name="pageSize" class="form-select" style="width:120px;">
                    <option value="7"  <%= pageSize==7  ? "selected":"" %>>7</option>
                    <option value="10" <%= pageSize==10 ? "selected":"" %>>10</option>
                    <option value="20" <%= pageSize==20 ? "selected":"" %>>20</option>
                    <option value="50" <%= pageSize==50 ? "selected":"" %>>50</option>
                </select>
                <input type="hidden" name="page" value="1">
                <button type="submit" class="btn btn-primary">Filtrar</button>
            </form>
            <button class="btn btn-success" id="btnAdd">Agregar Producto</button>
        </div>

        <table class="table table-striped">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Imagen</th>
                    <th>Nombre</th>
                    <th>Descripción</th>
                    <th>Precio</th>
                    <th>Categoría</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <% if(productos != null && !productos.isEmpty()) { 
                       for(Producto p : productos) { %>
                <tr>
                    <td><%=p.getId()%></td>
                    <td>
                        <% if(p.getImagen() != null) { %>
                            <img src="data:image/jpeg;base64,<%=java.util.Base64.getEncoder().encodeToString(p.getImagen())%>" style="max-width:60px; max-height:60px;"/>
                        <% } else { %>Sin imagen<% } %>
                    </td>
                    <td><%=p.getNombre()%></td>
                    <td><%=p.getDescripcion()%></td>
                    <td><%=p.getPrecio()%>₡</td>
                    <td>
                        <% for(Categoria c : categorias) {
                            if(c.getId() == p.getIdCategoria()) { out.print(c.getNombre()); break; }
                        } %>
                    </td>
                    <td><%= (p.getEstado() == 1) ? "Activo" : "Inactivo" %></td>
                    <td>
                        <button class="btn btn-warning btn-sm" onclick="abrirModal(<%=p.getId()%>)">Editar</button>
                        <form action="<%=ctx%>/admin/productos" method="post" class="inline-form">
                            <input type="hidden" name="action" value="estado">
                            <input type="hidden" name="id" value="<%=p.getId()%>">
                            <input type="hidden" name="estado" value="<%= (p.getEstado()==1?0:1) %>">
                            <button type="submit" class="btn <%= (p.getEstado()==1?"btn-desactivar":"btn-activar") %>">
                                <%= (p.getEstado()==1?"Desactivar":"Activar") %>
                            </button>
                        </form>
                        <form action="<%=ctx%>/admin/productos" method="post" class="inline-form" onsubmit="return confirm('¿Desea eliminar este producto?');">
                            <input type="hidden" name="action" value="eliminar">
                            <input type="hidden" name="id" value="<%=p.getId()%>">
                            <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                        </form>
                    </td>
                </tr>
                <% } } else { %>
                <tr><td colspan="8" class="text-center text-muted">No se encontraron productos</td></tr>
                <% } %>
            </tbody>
        </table>

        <div class="d-flex justify-content-between align-items-center">
            <div class="text-muted">
                Mostrando <%= (total==0?0:(offset+1)) %>–<%= Math.min(total, offset + (productos!=null?productos.size():0)) %> de <%= total %>
            </div>
            <nav aria-label="Paginación">
                <ul class="pagination mb-0">
                    <li class="page-item <%= pageNum<=1 ? "disabled":"" %>">
                        <a class="page-link" href="<%=ctx%>/admin/productos?busqueda=<%=qBusq%>&categoriaFiltro=<%=filtroCategoria%>&page=<%= (pageNum-1) %>&pageSize=<%=pageSize%>">‹</a>
                    </li>
                    <%
                       int maxBtns = 7;
                       int start = Math.max(1, pageNum - 3);
                       int end = Math.min(totalPages, start + maxBtns - 1);
                       if(end - start + 1 < maxBtns) start = Math.max(1, end - maxBtns + 1);
                       for(int i=start;i<=end;i++){
                    %>
                    <li class="page-item <%= i==pageNum ? "active":"" %>">
                        <a class="page-link" href="<%=ctx%>/admin/productos?busqueda=<%=qBusq%>&categoriaFiltro=<%=filtroCategoria%>&page=<%=i%>&pageSize=<%=pageSize%>"><%=i%></a>
                    </li>
                    <% } %>
                    <li class="page-item <%= pageNum>=totalPages ? "disabled":"" %>">
                        <a class="page-link" href="<%=ctx%>/admin/productos?busqueda=<%=qBusq%>&categoriaFiltro=<%=filtroCategoria%>&page=<%= (pageNum+1) %>&pageSize=<%=pageSize%>">›</a>
                    </li>
                </ul>
            </nav>
        </div>

        <div id="modal" class="modal">
            <div class="modal-content">
                <span class="close" onclick="cerrarModal()">&times;</span>
                <h2 id="modalTitle">Agregar Producto</h2>
                <form id="formProducto" method="post" action="<%=ctx%>/admin/productos" enctype="multipart/form-data">
                    <input type="hidden" name="action" id="action" value="agregar">
                    <input type="hidden" name="id" id="productoId">
                    <div class="form-group"><label>Nombre:</label><input type="text" name="nombre" id="nombre" required></div>
                    <div class="form-group"><label>Descripción:</label><textarea name="descripcion" id="descripcion" required></textarea></div>
                    <div class="form-group"><label>Precio:</label><input type="number" step="0.01" name="precio" id="precio" required></div>
                    <div class="form-group"><label>Categoría:</label>
                        <select name="categoria" id="categoria" required>
                            <% for(Categoria c : categorias) { %>
                                <option value="<%=c.getId()%>"><%=c.getNombre()%></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="form-group"><label>Estado:</label>
                        <select name="estado" id="estado"><option value="1">Activo</option><option value="0">Inactivo</option></select>
                    </div>
                    <div class="form-group"><label>Imagen:</label><input type="file" name="imagen" id="imagen" accept="image/*"><img id="imgPreview" class="current-img" style="display:none;"></div>
                    <button type="submit" class="btn btn-primary" id="btnSubmit">Guardar</button>
                </form>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
const productosJS = [
    <% if(productos != null && !productos.isEmpty()){ 
         for(int ix=0; ix<productos.size(); ix++){ Producto p = productos.get(ix); %>
        {id:<%=p.getId()%>, nombre:"<%=p.getNombre()%>", descripcion:"<%=p.getDescripcion()%>", precio:<%=p.getPrecio()%>, categoria:<%=p.getIdCategoria()%>, estado:<%=p.getEstado()%>}<%= (ix<productos.size()-1 ? "," : "") %>
    <% } } %>
];
function abrirModal(id){
  document.getElementById('modal').style.display='block';
  if(id){
    document.getElementById('modalTitle').innerText='Editar Producto';
    document.getElementById('action').value='editar';
    const prod=productosJS.find(p=>p.id==id);
    if(prod){
      document.getElementById('productoId').value=prod.id;
      document.getElementById('nombre').value=prod.nombre;
      document.getElementById('descripcion').value=prod.descripcion;
      document.getElementById('precio').value=prod.precio;
      document.getElementById('categoria').value=prod.categoria;
      document.getElementById('estado').value=prod.estado;
    }
    document.getElementById('imgPreview').style.display='none';
  }else{
    document.getElementById('modalTitle').innerText='Agregar Producto';
    document.getElementById('action').value='agregar';
    document.getElementById('formProducto').reset();
    document.getElementById('imgPreview').style.display='none';
  }
}
function cerrarModal(){document.getElementById('modal').style.display='none';}
document.getElementById('btnAdd').onclick=()=>abrirModal();
</script>
</body>
</html>
