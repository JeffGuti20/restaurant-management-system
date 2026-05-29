<%-- 
    Document   : register
    Created on : 19 sept 2025, 4:03:15 p. m.
    Author     : ingenieria.una
--%>

<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Registro · BestCook</title>
<link rel="stylesheet" href="<%=request.getContextPath()%>/resources/css/login.css">
</head>
<body>
<main class="login-wrapper">
<aside class="login-aside">
<header class="brand">
  <img src="<%=request.getContextPath()%>/resources/img/logo.jpeg" alt="Logo" class="logo">
  <h1 class="brand-name">BestCook</h1>
</header>

<% String regError = (String) request.getAttribute("registerError"); %>
<% if(regError != null){ %>
  <p class="error"><%= regError %></p>
<% } %>

<form method="post" action="<%=request.getContextPath()%>/register">
  <div class="field">
    <input name="nombre" type="text" placeholder="Nombre completo" required>
  </div>
  <div class="field">
    <input name="correo" type="email" placeholder="Correo electrónico" required>
  </div>
  <div class="field">
    <input name="password" type="password" placeholder="Contraseña" required>
  </div>
  <div class="field">
    <input name="direccion" type="text" placeholder="Dirección" required>
  </div>
  <button type="submit" class="btn-login">Registrarse</button>
</form>

<div class="links">
  <a href="<%=request.getContextPath()%>/login">Ya tengo cuenta</a>
</div>
</aside>
<section class="login-hero"></section>
</main>
</body>
</html>
