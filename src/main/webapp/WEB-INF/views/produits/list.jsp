<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="Produits"/>
<c:set var="largeur" value="large"/>
<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="carte">
  <div class="entete-liste">
    <h1>Catalogue de produits</h1>
    <div class="boutons">
      <%-- TP 5 : lien vers le panier --%>
      <a class="btn secondaire" href="${ctx}/panier">Mon panier</a>
      <a class="btn" href="${ctx}/produits?action=new">+ Ajouter un produit</a>
    </div>
  </div>

  <%-- 1. Message flash : affiché une seule fois puis retiré de la session --%>
  <c:if test="${not empty sessionScope.flash}">
    <div class="alerte succes"><c:out value="${sessionScope.flash}"/></div>
    <c:remove var="flash" scope="session"/>
  </c:if>
  <%-- TP 4 : message d'erreur (stock insuffisant, produit déjà vendu...) --%>
  <c:if test="${not empty sessionScope.flashErreur}">
    <div class="alerte erreur"><c:out value="${sessionScope.flashErreur}"/></div>
    <c:remove var="flashErreur" scope="session"/>
  </c:if>

  <%-- Bonus : recherche par nom --%>
  <form method="get" action="${ctx}/produits" class="recherche">
    <input type="text" name="q" value="${fn:escapeXml(param.q)}" placeholder="Rechercher par nom…">
    <%-- TP 4 : tri --%>
    <select name="tri" style="padding:10px; border-radius:8px; border:1px solid #d1d5db;">
      <option value="nom" ${param.tri == 'nom' ? 'selected' : ''}>Nom</option>
      <option value="prix" ${param.tri == 'prix' ? 'selected' : ''}>Prix croissant</option>
      <option value="prix_desc" ${param.tri == 'prix_desc' ? 'selected' : ''}>Prix décroissant</option>
      <option value="stock" ${param.tri == 'stock' ? 'selected' : ''}>Stock</option>
    </select>
    <button type="submit" class="btn secondaire">Rechercher</button>
    <c:if test="${not empty param.q}">
      <a class="lien" href="${ctx}/produits">Effacer</a>
    </c:if>
  </form>

  <%-- 2. Liste vide --%>
  <c:choose>
    <c:when test="${empty produits}">
      <div class="alerte info">Aucun produit.</div>
    </c:when>
    <c:otherwise>
      <table class="tableau">
        <thead>
          <tr><th>Nom</th><th>Description</th><th class="droite">Prix</th>
              <th class="droite">Stock</th><th>Vendre / Panier</th><th class="droite">Actions</th></tr>
        </thead>
        <tbody>
        <%-- 3. Une ligne par produit --%>
        <c:forEach var="p" items="${produits}">
          <tr>
            <td><b><c:out value="${p.nom}"/></b></td>
            <td class="gris"><c:out value="${p.description}"/></td>
            <td class="droite">
              <fmt:formatNumber value="${p.prix}" minFractionDigits="2" maxFractionDigits="2"/> DH
            </td>
            <td class="droite ${p.stock == 0 ? 'rupture' : ''}">${p.stock}</td>
            <td>
              <%-- TP 4 : vente (POST /ventes) --%>
              <form method="post" action="${ctx}/ventes" style="display:flex; gap:6px; align-items:center;">
                <input type="hidden" name="produitId" value="${p.id}">
                <input type="number" name="quantite" value="1" min="1" style="width:60px; padding:5px;">
                <button type="submit" class="btn petit">Vendre</button>
                <%-- TP 5 : même quantité, envoyée au panier --%>
                <button type="submit" class="btn petit secondaire"
                        formaction="${ctx}/panier?action=ajouter">Au panier</button>
              </form>
            </td>
            <td class="droite actions">
              <a class="btn petit secondaire" href="${ctx}/produits?action=edit&amp;id=${p.id}">Éditer</a>
              <form method="post" action="${ctx}/produits?action=delete"
                    onsubmit="return confirm('Supprimer ce produit ?');">
                <input type="hidden" name="id" value="${p.id}">
                <button type="submit" class="btn petit danger">Supprimer</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
    </c:otherwise>
  </c:choose>

  <p style="margin-top:24px"><a class="lien" href="${ctx}/dashboard">&larr; Retour au tableau de bord</a></p>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
