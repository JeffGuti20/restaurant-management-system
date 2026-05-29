<%@ page contentType="text/html; charset=UTF-8" %>
<%
    String ctx = request.getContextPath();
    String username = (String) session.getAttribute("authUsername");
    if(username == null) {
        // Si no hay sesión activa, redirige al login
        response.sendRedirect(ctx + "/login");
        return;
    }
%>

<div class="admin-container" style="display:flex; min-height:100vh;">

    <!-- Sidebar -->
    <aside style="width:250px; background:#6f1a0b; color:#fff; padding:20px; box-sizing:border-box; display:flex; flex-direction:column;">
        <div style="margin-bottom:30px; display:flex; align-items:center; gap:10px;">
            <img src="<%=ctx%>/resources/img/logo.jpeg" style="width:50px; height:50px; border-radius:12px;">
            <span style="font-size:20px; font-weight:bold;">BestCook</span>
        </div>
        
        <nav style="flex:1;">
            <ul style="list-style:none; padding:0; margin:0;">
                <li>
                    <a href="<%=ctx%>/admin/productos" 
                       style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px; transition:0.3s;">
                       Productos
                    </a>
                </li>
                <li>
                    <a href="<%=ctx%>/admin/usuarios" 
                       style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px; transition:0.3s;">
                       Usuarios
                    </a>
                </li>
                
                <li>
                    <a href="<%=ctx%>/admin/roles" 
                       style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px; transition:0.3s;">
                       Roles
                    </a>
                </li>
                <li>
                    <a href="<%=ctx%>/admin/envios" 
                       style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px; transition:0.3s;">
                       Envíos
                    </a>
                </li>
                <li>
                    <a href="<%=ctx%>/admin/categorias" 
                       style="color:#fff; text-decoration:none; display:block; margin:10px 0; padding:8px 10px; border-radius:6px; transition:0.3s;">
                       Categorías
                    </a>
                </li>
            </ul>
        </nav>

        <a href="<%=ctx%>/logout" style="margin-top:auto; display:block; padding:12px; background:#e63946; text-align:center; border-radius:8px; color:#fff; text-decoration:none; font-weight:bold;">
            Cerrar sesión 
        </a>
    </aside>

    <!-- Main content -->
    <main class="admin-main" style="flex:1; background:#f9f9f9; padding:20px;">
        <%-- Aquí irá el contenido de la página, ej: adminDashboard.jsp --%>
