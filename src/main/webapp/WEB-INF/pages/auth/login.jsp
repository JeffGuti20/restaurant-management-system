<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Login · ProyectoBestCook</title>
  <link rel="stylesheet" href="<%=request.getContextPath()%>/resources/css/login.css">
</head>
<body>
  <main class="login-wrapper">
    <aside class="login-aside">
      <header class="brand">
        <img src="<%=request.getContextPath()%>/resources/img/logo.jpeg" alt="Logo" class="logo">
        <h1 class="brand-name">BestCook</h1>
      </header>

      <% String err = (String) request.getAttribute("loginError"); %>
      <% if (err != null) { %>
        <p class="error"><%= err %></p>
      <% } %>

      <form class="login-form" method="post" action="<%=request.getContextPath()%>/login">
        <div class="field">
          <label for="username" class="sr-only">Username</label>
          <input id="username" name="username" type="text"
                 value="<%= request.getAttribute("username")!=null?request.getAttribute("username"):"" %>"
                 placeholder="Username" autocomplete="username" required autofocus>
        </div>

        <div class="field">
          <label for="password" class="sr-only">Password</label>
          <input id="password" name="password" type="password"
                 placeholder="Password" autocomplete="current-password" required>
        </div>

        <button class="btn-login" type="submit">LOGIN</button>

        <!-- Acceder como invitado -->
        <div class="links" style="margin-top:10px">
          <a href="<%=request.getContextPath()%>/login?guest=1">Ingresar como invitado</a>
        </div>

        <div class="links">
          <a href="<%=request.getContextPath()%>/register">Registrarse</a>
        </div>
      </form>
    </aside>

    <section class="login-hero" aria-label="Chicken & fries"></section>
  </main>
</body>
</html>
