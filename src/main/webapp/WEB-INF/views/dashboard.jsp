<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Tableau de bord"/>
<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="carte">
  <h1>Bienvenue <c:out value="${user}"/> !</h1>
  <p class="sous-titre">Que veux-tu faire aujourd'hui ?</p>

  <div class="stat">
    <span class="stat-nombre">${nbProduits}</span>
    <span class="stat-texte">produit(s) dans le catalogue</span>
  </div>

  <div class="boutons">
    <a class="btn" href="${ctx}/produits">Gérer les produits</a>
    <a class="btn secondaire" href="${ctx}/produits?action=new">Ajouter un produit</a>
    <a class="btn danger" href="${ctx}/logout">Se déconnecter</a>
  </div>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
