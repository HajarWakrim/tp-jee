<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Connexion"/>
<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="carte">
  <h1>Connexion</h1>
  <p class="sous-titre">Connecte-toi pour gérer le catalogue.</p>

  <c:if test="${not empty erreur}">
    <div class="alerte erreur"><c:out value="${erreur}"/></div>
  </c:if>

  <form method="post" action="${ctx}/login">
    <label for="username">Nom d'utilisateur</label>
    <input type="text" id="username" name="username" value="${fn:escapeXml(login)}"
           placeholder="admin" required autofocus>

    <label for="password">Mot de passe</label>
    <input type="password" id="password" name="password" placeholder="••••••••" required>

    <button type="submit" class="btn plein">Se connecter</button>
  </form>
  <p class="indice">Compte de test : <b>admin</b> / <b>password</b></p>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
