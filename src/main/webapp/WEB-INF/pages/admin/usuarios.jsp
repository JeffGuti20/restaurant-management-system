<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%
    String ctx = request.getContextPath();
    String username = (String) session.getAttribute("authUsername");
    if(username == null) {
        response.sendRedirect(ctx + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Gestión de Usuarios</title>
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
            <li><a href="<%=ctx%>/admin/usuarios"  style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px; background:#92221a;">Usuarios</a></li>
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
        <h2 class="mb-3">Gestión de Usuarios</h2>

        <!-- Barra de filtros + botón agregar -->
        <div class="d-flex align-items-center justify-content-between mb-3" style="flex-wrap:wrap; gap:10px;">
          <form method="get" action="<%=ctx%>/admin/usuarios" class="d-flex align-items-center gap-2" style="flex-wrap:wrap;">
            <input type="hidden" name="accion" value="listar">
            <!-- Buscador -->
            <input type="text" name="q" value="${q}" placeholder="Buscar por nombre o correo..." class="form-control" style="width:240px;">

            <!-- Filtro por Rol -->
            <select name="rolFiltro" class="form-select" style="width:200px;">
              <option value="0" ${rolFiltro eq 0 ? 'selected' : ''}>Todos los roles</option>
              <c:forEach var="r" items="${roles}">
                <option value="${r.idRol}" ${r.idRol eq rolFiltro ? 'selected' : ''}>${r.nombre}</option>
              </c:forEach>
            </select>

            <!-- Tamaño de página -->
            <select name="pageSize" class="form-select" style="width:120px;">
              <option value="7"  ${pageSize eq 7  ? 'selected' : ''}>7</option>
              <option value="10" ${pageSize eq 10 ? 'selected' : ''}>10</option>
              <option value="20" ${pageSize eq 20 ? 'selected' : ''}>20</option>
              <option value="50" ${pageSize eq 50 ? 'selected' : ''}>50</option>
            </select>

            <!-- Siempre reiniciar a la página 1 al filtrar -->
            <input type="hidden" name="page" value="1">

            <button type="submit" class="btn btn-primary">Filtrar</button>

            <!-- Botón limpiar filtros si hay q o rolFiltro -->
            <c:if test="${not empty q || (rolFiltro ne 0)}">
              <a class="btn btn-outline-secondary" href="<%=ctx%>/admin/usuarios?accion=listar">Limpiar</a>
            </c:if>
          </form>

          <a class="btn btn-success" data-bs-toggle="modal" data-bs-target="#modalAgregar">Agregar Usuario</a>
        </div>

        <a href="${pageContext.request.contextPath}/admin/adminDashboard" 
           class="btn btn-secondary mb-3 d-inline-flex align-items-center" 
           style="gap:8px; font-weight:500;">
           <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" 
                class="bi bi-arrow-left" viewBox="0 0 16 16">
             <path fill-rule="evenodd" 
                   d="M15 8a.5.5 0 0 1-.5.5H2.707l4.147 4.146a.5.5 0 0 1-.708.708l-5-5a.5.5 0 0 1 0-.708l5-5a.5.5 0 1 1 .708.708L2.707 7.5H14.5A.5.5 0 0 1 15 8z"/>
           </svg>
           Volver al Menú
        </a>

        <table class="table table-striped">
            <thead>
              <tr>
                <th>ID</th>
                <th>Nombre</th>
                <th>Correo</th>
                <th>Dirección</th>
                <th>Rol</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="u" items="${usuarios}">
                <tr>
                  <td>${u.idUsuario}</td>
                  <td>${u.nombre}</td>
                  <td>${u.correo}</td>
                  <td>${u.direccion}</td>
                  <td>${u.rol.nombre}</td>
                  <td>
                    <button class="btn btn-sm btn-warning"
                            data-bs-toggle="modal"
                            data-bs-target="#modalEditar"
                            data-id="${u.idUsuario}"
                            data-nombre="${u.nombre}"
                            data-correo="${u.correo}"
                            data-direccion="${u.direccion}"
                            data-rol="${u.rol.idRol}">
                      Editar
                    </button>
                    <a href="${pageContext.request.contextPath}/admin/usuarios?accion=eliminar&id=${u.idUsuario}"
                       class="btn btn-sm btn-danger"
                       onclick="return confirm('¿Seguro de eliminar este usuario?');">
                       Eliminar
                    </a>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty usuarios}">
                <tr><td colspan="6" class="text-center text-muted">No se encontraron usuarios</td></tr>
              </c:if>
            </tbody>
        </table>

        <div class="d-flex justify-content-between align-items-center">
            <div class="text-muted">Mostrando ${from}–${to} de ${total}</div>
            <nav aria-label="Paginación">
                <ul class="pagination mb-0">
                    <li class="page-item ${page le 1 ? 'disabled' : ''}">
                        <a class="page-link" href="${pageContext.request.contextPath}/admin/usuarios?accion=listar&page=${page-1}&pageSize=${pageSize}&q=${q}&rolFiltro=${rolFiltro}">‹</a>
                    </li>
                    <c:forEach var="i" begin="${start}" end="${end}">
                        <li class="page-item ${i == page ? 'active' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/admin/usuarios?accion=listar&page=${i}&pageSize=${pageSize}&q=${q}&rolFiltro=${rolFiltro}">${i}</a>
                        </li>
                    </c:forEach>
                    <li class="page-item ${page ge totalPages ? 'disabled' : ''}">
                        <a class="page-link" href="${pageContext.request.contextPath}/admin/usuarios?accion=listar&page=${page+1}&pageSize=${pageSize}&q=${q}&rolFiltro=${rolFiltro}">›</a>
                    </li>
                </ul>
            </nav>
        </div>

        <!-- Modal Agregar -->
        <div class="modal fade" id="modalAgregar" tabindex="-1" aria-hidden="true">
          <div class="modal-dialog">
            <div class="modal-content">
              <form action="${pageContext.request.contextPath}/admin/usuarios" method="post">
                <input type="hidden" name="accion" value="insertar">
                <div class="modal-header">
                  <h5 class="modal-title">Agregar Usuario</h5>
                  <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
                </div>
                <div class="modal-body">
                  <div class="mb-3">
                    <label>Nombre</label>
                    <input type="text" name="nombre" class="form-control" required>
                  </div>
                  <div class="mb-3">
                    <label>Correo</label>
                    <input type="email" name="correo" class="form-control" required>
                  </div>
                  <div class="mb-3">
                    <label>Contraseña</label>
                    <input type="password" name="contrasena" class="form-control" required>
                  </div>
                  <div class="mb-3">
                    <label>Dirección</label>
                    <input type="text" name="direccion" class="form-control" required>
                  </div>
                  <div class="mb-3">
                    <label>Rol</label>
                    <select name="rol" class="form-select" required>
                      <c:forEach var="r" items="${roles}">
                        <option value="${r.idRol}">${r.nombre}</option>
                      </c:forEach>
                    </select>
                  </div>
                  <c:if test="${not empty errorInsertar}">
                    <div class="alert alert-danger">${errorInsertar}</div>
                  </c:if>
                </div>
                <div class="modal-footer">
                  <button type="submit" class="btn btn-primary">Guardar</button>
                  <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                </div>
              </form>
            </div>
          </div>
        </div>

        <!-- Modal Editar -->
        <div class="modal fade" id="modalEditar" tabindex="-1" aria-hidden="true">
          <div class="modal-dialog">
            <div class="modal-content">
              <form action="${pageContext.request.contextPath}/admin/usuarios" method="post">
                <input type="hidden" name="accion" value="actualizar">
                <input type="hidden" name="idUsuario" id="edit-id">
                <div class="modal-header">
                  <h5 class="modal-title">Editar Usuario</h5>
                  <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
                </div>
                <div class="modal-body">
                  <div class="mb-3">
                    <label>Nombre</label>
                    <input type="text" name="nombre" id="edit-nombre" class="form-control" required>
                  </div>
                  <div class="mb-3">
                    <label>Correo</label>
                    <input type="email" name="correo" id="edit-correo" class="form-control" required>
                  </div>
                  <div class="mb-3">
                    <label>Contraseña</label>
                    <input type="password" name="contrasena" class="form-control" placeholder="Dejar vacío para no cambiar">
                  </div>
                  <div class="mb-3">
                    <label>Dirección</label>
                    <input type="text" name="direccion" id="edit-direccion" class="form-control" required>
                  </div>
                  <div class="mb-3">
                    <label>Rol</label>
                    <select name="rol" id="edit-rol" class="form-select" required>
                      <c:forEach var="r" items="${roles}">
                        <option value="${r.idRol}">${r.nombre}</option>
                      </c:forEach>
                    </select>
                  </div>
                  <c:if test="${not empty errorEditar}">
                    <div class="alert alert-danger">${errorEditar}</div>
                  </c:if>
                </div>
                <div class="modal-footer">
                  <button type="submit" class="btn btn-primary">Actualizar</button>
                  <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                </div>
              </form>
            </div>
          </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
document.addEventListener("DOMContentLoaded", function() {
    <c:if test="${not empty errorInsertar}">
        var modalAgregar = new bootstrap.Modal(document.getElementById('modalAgregar'));
        modalAgregar.show();
    </c:if>
    <c:if test="${not empty errorEditar}">
        var modalEditar = new bootstrap.Modal(document.getElementById('modalEditar'));
        modalEditar.show();
    </c:if>
    const modalEdit = document.getElementById('modalEditar');
    modalEdit.addEventListener('show.bs.modal', function(event) {
        let button = event.relatedTarget;
        document.getElementById('edit-id').value = button.getAttribute('data-id');
        document.getElementById('edit-nombre').value = button.getAttribute('data-nombre');
        document.getElementById('edit-correo').value = button.getAttribute('data-correo');
        document.getElementById('edit-direccion').value = button.getAttribute('data-direccion');
        document.getElementById('edit-rol').value = button.getAttribute('data-rol');
    });
});
</script>
</body>
</html>
