<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="${empty produit.id ? 'Nouveau produit' : 'Modifier le produit'}"/>
<%@ include file="/WEB-INF/views/header.jsp" %>

<%-- Valeur affichée : ce que l'utilisateur vient de saisir (après une erreur), sinon la valeur du produit --%>
<c:set var="valPrix" value="${not empty param.prix ? param.prix : produit.prix}"/>
<c:set var="valStock" value="${param.stock != null ? param.stock : produit.stock}"/>

<div class="carte">
  <h1>${titre}</h1>
  <p class="sous-titre">Les champs marqués d'une * sont obligatoires.</p>

  <c:if test="${not empty erreurs}">
    <div class="alerte erreur">Le formulaire contient des erreurs, corrige-les ci-dessous.</div>
  </c:if>

  <form method="post" action="${ctx}/produits" novalidate>
    <%-- id caché seulement en modification --%>
    <c:if test="${not empty produit.id}">
      <input type="hidden" name="id" value="${produit.id}">
    </c:if>

    <label for="nom">Nom *</label>
    <input type="text" id="nom" name="nom" value="${fn:escapeXml(produit.nom)}"
           class="${not empty erreurs.nom ? 'invalide' : ''}">
    <c:if test="${not empty erreurs.nom}"><p class="erreur-champ">${erreurs.nom}</p></c:if>

    <label for="description">Description</label>
    <textarea id="description" name="description" rows="3"
              class="${not empty erreurs.description ? 'invalide' : ''}"><c:out value="${produit.description}"/></textarea>
    <c:if test="${not empty erreurs.description}"><p class="erreur-champ">${erreurs.description}</p></c:if>

    <div class="deux-colonnes">
      <div>
        <label for="prix">Prix (DH) *</label>
        <input type="text" id="prix" name="prix" value="${fn:escapeXml(valPrix)}" placeholder="99.90"
               class="${not empty erreurs.prix ? 'invalide' : ''}">
        <c:if test="${not empty erreurs.prix}"><p class="erreur-champ">${erreurs.prix}</p></c:if>
      </div>
      <div>
        <label for="stock">Stock</label>
        <input type="text" id="stock" name="stock" value="${fn:escapeXml(valStock)}" placeholder="0"
               class="${not empty erreurs.stock ? 'invalide' : ''}">
        <c:if test="${not empty erreurs.stock}"><p class="erreur-champ">${erreurs.stock}</p></c:if>
      </div>
    </div>

    <div class="boutons">
      <button type="submit" class="btn">Enregistrer</button>
      <a class="btn secondaire" href="${ctx}/produits">Annuler</a>
    </div>
  </form>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
