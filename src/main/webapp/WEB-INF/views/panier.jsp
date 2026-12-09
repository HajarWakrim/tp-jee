<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="Panier"/>
<c:set var="largeur" value="large"/>
<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="carte">
  <div class="entete-liste">
    <h1>Mon panier</h1>
    <a class="btn secondaire" href="${ctx}/produits">Continuer mes achats</a>
  </div>

  <%-- Messages flash --%>
  <c:if test="${not empty sessionScope.flash}">
    <div class="alerte succes"><c:out value="${sessionScope.flash}"/></div>
    <c:remove var="flash" scope="session"/>
  </c:if>
  <c:if test="${not empty sessionScope.flashErreur}">
    <div class="alerte erreur"><c:out value="${sessionScope.flashErreur}"/></div>
    <c:remove var="flashErreur" scope="session"/>
  </c:if>

  <c:choose>
    <c:when test="${empty lignes}">
      <div class="alerte info">Votre panier est vide.</div>
    </c:when>
    <c:otherwise>
      <table class="tableau">
        <thead>
          <tr><th>Produit</th><th class="droite">Prix unitaire</th><th class="droite">Quantité</th>
              <th class="droite">Sous-total</th><th class="droite">Action</th></tr>
        </thead>
        <tbody>
        <c:forEach var="l" items="${lignes}">
          <tr>
            <td><b><c:out value="${l.produit.nom}"/></b></td>
            <td class="droite"><fmt:formatNumber value="${l.produit.prix}" minFractionDigits="2" maxFractionDigits="2"/> DH</td>
            <td class="droite">${l.quantite}</td>
            <td class="droite"><fmt:formatNumber value="${l.sousTotal}" minFractionDigits="2" maxFractionDigits="2"/> DH</td>
            <td class="droite actions">
              <form method="post" action="${ctx}/panier">
                <input type="hidden" name="action" value="retirer">
                <input type="hidden" name="produitId" value="${l.produit.id}">
                <button type="submit" class="btn petit danger">Retirer</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        </tbody>
        <tfoot>
          <tr>
            <td colspan="3" class="droite"><b>Total</b></td>
            <td class="droite"><b><fmt:formatNumber value="${total}" minFractionDigits="2" maxFractionDigits="2"/> DH</b></td>
            <td></td>
          </tr>
        </tfoot>
      </table>

      <form method="post" action="${ctx}/panier" style="margin-top:24px; text-align:right">
        <input type="hidden" name="action" value="commander">
        <button type="submit" class="btn">Commander</button>
      </form>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
