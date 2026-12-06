<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="Ventes"/>
<c:set var="largeur" value="large"/>
<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="carte">
  <div class="entete-liste">
    <h1>Historique des ventes</h1>
    <a class="btn secondaire" href="${ctx}/produits">Catalogue</a>
  </div>

  <c:choose>
    <c:when test="${empty ventes}">
      <div class="alerte info">Aucune vente pour le moment.</div>
    </c:when>
    <c:otherwise>
      <c:set var="totalGeneral" value="${0}"/>
      <table class="tableau">
        <thead>
          <tr><th>Date</th><th>Produit</th><th class="droite">Quantité</th>
              <th class="droite">Prix unitaire</th><th class="droite">Total</th></tr>
        </thead>
        <tbody>
        <c:forEach var="v" items="${ventes}">
          <tr>
            <td><fmt:formatDate value="${v.dateVente}" pattern="dd/MM/yyyy HH:mm"/></td>
            <td><b><c:out value="${v.nomProduit}"/></b></td>
            <td class="droite">${v.quantite}</td>
            <td class="droite"><fmt:formatNumber value="${v.prixUnitaire}" minFractionDigits="2" maxFractionDigits="2"/> DH</td>
            <td class="droite"><fmt:formatNumber value="${v.total}" minFractionDigits="2" maxFractionDigits="2"/> DH</td>
          </tr>
          <c:set var="totalGeneral" value="${totalGeneral + v.total}"/>
        </c:forEach>
        </tbody>
        <tfoot>
          <tr><td colspan="4" class="droite"><b>Chiffre d'affaires</b></td>
              <td class="droite"><b><fmt:formatNumber value="${totalGeneral}" minFractionDigits="2" maxFractionDigits="2"/> DH</b></td></tr>
        </tfoot>
      </table>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
