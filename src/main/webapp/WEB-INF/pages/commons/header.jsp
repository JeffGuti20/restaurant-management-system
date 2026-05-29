<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Categoria" %>
<%@ page import="dao.CategoriaDAO" %>
<%@ page import="model.CarritoItem" %>
<%@ page import="model.Pedido" %>
<%@ page import="dao.PedidoDAO" %>
<%
    String appContextPath   = request.getContextPath();
    String currentRole      = (String) session.getAttribute("authRole");
    String currentUsername  = (String) session.getAttribute("authUsername");
    Integer userId          = (Integer) session.getAttribute("authUserId");
    boolean isGuestUser     = (currentRole == null) || "INVITADO".equals(currentRole);

    CategoriaDAO categoriaDAO = new CategoriaDAO();
    List<Categoria> categorias = categoriaDAO.listarCategorias();

    // === CAMBIO: ahora tomamos cat como ID numérico ===
    String selectedCategoryParam = request.getParameter("cat");
    int selectedCategoryId = 0;
    try { selectedCategoryId = Integer.parseInt(selectedCategoryParam); } catch(Exception ignored){}

    String searchQuery = request.getParameter("q") != null ? request.getParameter("q") : "";

    List<CarritoItem> cart = (List<CarritoItem>) session.getAttribute("cart");
    int cartCount = (cart != null) ? cart.size() : 0;

    PedidoDAO pedidoDAO = new PedidoDAO();
    List<Pedido> pedidos = (userId != null) ? pedidoDAO.obtenerPedidosPorUsuario(userId) : null;
%>

<header class="bc-header">
  <!-- Logo -->
  <div class="bc-header__left">
    <a href="<%=appContextPath%>/user/menu" class="brand-link">
      <img src="<%=appContextPath%>/resources/img/logo.jpeg" alt="Logo" class="brand-logo">
      <span class="brand-name">BestCook</span>
    </a>
  </div>

  <!-- Categorías y búsqueda -->
  <div class="bc-header__center">
    <nav class="chipbar">
      <a class="chip <%= selectedCategoryId==0 ? "active" : "" %>"
         href="<%=appContextPath%>/user/menu">Todos</a>
      <% for(Categoria cat : categorias) { %>
        <a class="chip <%= cat.getId()==selectedCategoryId ? "active" : "" %>"
           href="<%=appContextPath%>/user/menu?cat=<%=cat.getId()%>"><%=cat.getNombre()%></a>
      <% } %>
    </nav>
    <div class="search-panel">
      <form class="search" method="get" action="<%=appContextPath%>/user/menu">
        <!-- CAMBIO: mantenemos el cat (ID) en el buscador -->
        <input type="hidden" name="cat" value="<%=selectedCategoryId%>">
        <input class="search-input" type="text" name="q" placeholder="Buscar…" value="<%=searchQuery%>">
        <button class="search-btn" type="submit">🔍</button>
        <% if (searchQuery != null && !searchQuery.trim().isEmpty()) { %>
          <button type="button" class="reset-btn"
                  onclick="window.location.href='<%=appContextPath%>/user/menu<%= selectedCategoryId==0 ? "" : ("?cat=" + selectedCategoryId) %>'">✕</button>
        <% } %>
      </form>
    </div>
  </div>

  <!-- Usuario, carrito y pedidos -->
  <div class="bc-header__right">
    <!-- Botón Carrito -->
    <button id="btn-cart" class="cart-btn">🛒 <span id="cart-count"><%=cartCount%></span></button>

    <!-- Botón Pedidos -->
    <% if (!isGuestUser) { %>
      <button id="btn-pedidos" class="cart-btn">📦 Pedidos</button>
    <% } %>

    <% if (isGuestUser) { %>
      <a class="login-btn" href="<%=appContextPath%>/login?next=/user/menu">Iniciar sesión</a>
    <% } else { %>
      <div class="userbox">
        <span class="avatar"><%= (currentUsername!=null && !currentUsername.isEmpty()) ? currentUsername.substring(0,1).toUpperCase() : "U" %></span>
        <form method="post" action="<%=appContextPath%>/logout" class="logout-form">
          <button class="logout-btn" type="submit">Salir</button>
        </form>
      </div>
    <% } %>
  </div>
</header>

<!-- Modal Carrito -->
<!-- Modal Carrito -->
<div id="cart-modal" class="modal">
  <div class="modal-content">
    <div class="modal-header">
      <h3 class="modal-title">Tu carrito 🛒</h3>
      <button id="btn-close-cart" class="btn btn-ghost">Cerrar</button>
    </div>

    <div class="modal-body">
      <% if(cart != null && !cart.isEmpty()) {
           double total = 0; %>
        <ul class="cart-list">
          <% for(CarritoItem item : cart) {
               total += item.getSubtotal(); %>
            <li class="cart-item">
              <div class="name"><%=item.getNombre()%></div>
              <div class="qty">x<%=item.getCantidad()%></div>
              <div class="price"><%=String.format("%.2f",item.getSubtotal())%> ₡</div>
              <form method="post" action="<%=appContextPath%>/user/cart/remove" style="grid-column: 1 / -1; text-align:right;">
                <input type="hidden" name="id" value="<%=item.getId()%>">
                <button type="submit" class="btn btn-danger">Quitar</button>
              </form>
            </li>
          <% } %>
        </ul>
        <div class="cart-total">Total: <%=String.format("%.2f", total)%> ₡</div>
      <% } else { %>
        <p>Tu carrito está vacío.</p>
      <% } %>
    </div>

    <div class="modal-footer" style="justify-content:flex-end;">
      <form method="post" action="<%=appContextPath%>/user/cart/clear">
        <button type="submit" class="btn btn-danger">Vaciar carrito</button>
      </form>
      <form method="post" action="<%=appContextPath%>/user/cart/checkout">
        <button type="submit" class="btn btn-primary">Finalizar compra</button>
      </form>
    </div>
  </div>
</div>


<!-- Modal Pedidos -->
<% if (!isGuestUser) { %>
<div id="pedidos-modal" class="modal">
  <div class="modal-content" style="max-height:400px; overflow-y:auto;">
    <h2>Mis pedidos 📦</h2>
    <% if(pedidos != null && !pedidos.isEmpty()) { %>
      <ul class="cart-list">
        <% for(Pedido p : pedidos) { %>
          <li>
            <span>Pedido #<%=p.getIdPedido()%> - <%=p.getEstado()%></span>
            <span><%=p.getTotal()%> ₡</span>
          </li>
        <% } %>
      </ul>
    <% } else { %>
      <p>No tienes pedidos aún.</p>
    <% } %>
    <button id="btn-close-pedidos">Cerrar</button>
  </div>
</div>
<% } %>

<script>
  // Función genérica para abrir y cerrar modal
  function setupModal(openBtnId, modalId, closeBtnId){
      const modal = document.getElementById(modalId);
      document.getElementById(openBtnId).onclick = () => modal.style.display="block";
      document.getElementById(closeBtnId).onclick = () => modal.style.display="none";
      window.addEventListener("click", (e) => { if(e.target==modal) modal.style.display="none"; });
  }

  // Configurar modales
  setupModal("btn-cart", "cart-modal", "btn-close-cart");
  <% if (!isGuestUser) { %>
  setupModal("btn-pedidos", "pedidos-modal", "btn-close-pedidos");
  <% } %>
</script>
