<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Producto" %>
<%@ page import="model.Categoria" %>
<%@ page import="dao.ProductoDAO" %>
<%@ page import="dao.CategoriaDAO" %>
<%
    String ctx = request.getContextPath();
    String role = (String) session.getAttribute("authRole");
    boolean isGuest = (role == null) || "INVITADO".equals(role);

    ProductoDAO productoDAO = new ProductoDAO();
    CategoriaDAO categoriaDAO = new CategoriaDAO();

    String selectedCategoryParam = request.getParameter("cat") != null ? request.getParameter("cat") : "";
    String searchQuery = request.getParameter("q") != null ? request.getParameter("q") : "";

    int filtroCategoria = 0;
    try { filtroCategoria = Integer.parseInt(selectedCategoryParam); } catch(Exception e) { filtroCategoria = 0; }

    int pageNum = 1;
    try { if (request.getParameter("page") != null) pageNum = Integer.parseInt(request.getParameter("page")); } catch(Exception ignored){}
    if (pageNum < 1) pageNum = 1;

    int pageSize = 7; // <-- PAGE SIZE DEFAULT = 7 EN MENÚ
    try { if (request.getParameter("pageSize") != null) pageSize = Integer.parseInt(request.getParameter("pageSize")); } catch(Exception ignored){}
    if (pageSize <= 0) pageSize = 7;

    int total = productoDAO.contarActivos(filtroCategoria, searchQuery);
    int totalPages = (int)Math.ceil(Math.max(1, total) * 1.0 / pageSize);
    if (pageNum > totalPages) pageNum = totalPages;
    int offset = (pageNum - 1) * pageSize;

    List<Producto> productos = productoDAO.listarActivosPaginado(filtroCategoria, searchQuery, offset, pageSize);
    List<Categoria> categorias = categoriaDAO.listarCategorias();

    String qCat = String.valueOf(filtroCategoria);
    String qQ   = searchQuery != null ? java.net.URLEncoder.encode(searchQuery, "UTF-8") : "";
%>

<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Menú · BestCook</title>
  <link rel="stylesheet" href="<%=ctx%>/resources/css/menu.css">
  <link rel="stylesheet" href="<%=ctx%>/resources/css/header.css">
  <link rel="stylesheet" href="<%=ctx%>/resources/css/header.css?v=5">
<link rel="stylesheet" href="<%=ctx%>/resources/css/menu.css?v=5">
<link rel="stylesheet" href="<%=ctx%>/resources/css/admin-skin.css?v=5">
<meta name="viewport" content="width=device-width, initial-scale=1">
</head>
<body>
  <jsp:include page="/WEB-INF/pages/commons/header.jsp" />

  <main class="menu-container">
    <% if (isGuest) { %>
      <div class="alert">
        Estás navegando como <strong>Invitado</strong>. Inicia sesión para agregar al carrito.
        <a href="<%=ctx%>/login" class="alert-link">Iniciar sesión</a>
      </div>
    <% } %>

    <section class="grid">
      <% for (Producto p : productos) { %>
        <article class="card">
          <div class="card-info">
            <h3 class="card-title"><%=p.getNombre()%></h3>
            <p class="card-desc"><%=p.getDescripcion()%></p>
            <div class="card-price">Precio: <strong><%=p.getPrecio()%>₡</strong></div>

            <% if (isGuest) { %>
              <a class="btn btn-add disabled" href="#" title="Inicia sesión para comprar">
                Agregar al carrito 🛒
              </a>
            <% } else { %>
              <form class="add-form" method="post" action="<%=ctx%>/user/cart/add">
                <input type="hidden" name="productId" value="<%=p.getId()%>">
                <button class="btn btn-add" type="submit">Agregar al carrito 🛒</button>
              </form>
            <% } %>
          </div>
          <div class="card-media">
            <% if(p.getImagen() != null){ %>
              <img src="data:image/jpeg;base64,<%=java.util.Base64.getEncoder().encodeToString(p.getImagen())%>" alt="<%=p.getNombre()%>">
            <% } else { %>
              <img src="<%=ctx%>/resources/img/no-image.png" alt="Sin imagen">
            <% } %>
          </div>
        </article>
      <% } %>
    </section>

    <%
      int from = total == 0 ? 0 : offset + 1;
      int to = Math.min(total, offset + productos.size());
      int maxBtns = 7;
      int start = Math.max(1, pageNum - 3);
      int end = Math.min(totalPages, start + maxBtns - 1);
      if (end - start + 1 < maxBtns) start = Math.max(1, end - maxBtns + 1);
      String base = ctx + "/user/menu?cat=" + qCat + "&q=" + qQ + "&pageSize=" + pageSize + "&page=";
    %>

    <div class="menu-pagination">
      <div class="menu-pagination__info">Mostrando <%=from%>–<%=to%> de <%=total%></div>
      <nav class="menu-pagination__nav">
        <ul class="menu-pagination__list">
          <li class="menu-pagination__item <%= pageNum<=1 ? "is-disabled" : "" %>">
            <a class="menu-pagination__link" href="<%= base + (pageNum-1) %>">‹</a>
          </li>
          <%
            for (int i = start; i <= end; i++) {
          %>
            <li class="menu-pagination__item <%= i==pageNum ? "is-active" : "" %>">
              <a class="menu-pagination__link" href="<%= base + i %>"><%= i %></a>
            </li>
          <%
            }
          %>
          <li class="menu-pagination__item <%= pageNum>=totalPages ? "is-disabled" : "" %>">
            <a class="menu-pagination__link" href="<%= base + (pageNum+1) %>">›</a>
          </li>
        </ul>
      </nav>
    </div>
  </main>
</body>
</html>
