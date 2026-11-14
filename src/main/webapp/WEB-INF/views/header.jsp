<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="sombre" value="${cookie.theme.value == 'dark'}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>${titre} - TP 3</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body class="${sombre ? 'dark' : ''}">
<header>
  <span class="titre">TP 3 - Gestion de produits</span>
  <nav>
    <c:if test="${not empty sessionScope.user}">
      <a href="${ctx}/dashboard">Tableau de bord</a>
      <a href="${ctx}/produits">Produits</a>
      <a href="${ctx}/logout">Déconnexion</a>
    </c:if>
    <form method="post" action="${ctx}/theme" class="form-theme">
      <input type="hidden" name="valeur" value="${sombre ? 'light' : 'dark'}">
      <button type="submit" class="btn-theme">${sombre ? 'Thème clair' : 'Thème sombre'}</button>
    </form>
  </nav>
</header>
<main class="${largeur}">