<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Erreur base de données"/>
<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="carte">
  <h1>Base de données indisponible</h1>
  <p class="sous-titre">L'opération demandée n'a pas pu aboutir.</p>

  <div class="alerte erreur">
    <c:out value="${requestScope['jakarta.servlet.error.message']}"/>
  </div>

  <%-- Cause technique (aide à trouver le problème : MySQL arrêté, mot de passe, base absente...) --%>
  <c:set var="cause" value="${requestScope['jakarta.servlet.error.exception'].cause}"/>
  <c:if test="${not empty cause}">
    <p class="gris" style="font-size:13px; margin-bottom:16px">Détail : <c:out value="${cause.message}"/></p>
  </c:if>

  <div class="boutons">
    <a class="btn" href="${ctx}/produits">Réessayer</a>
  </div>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
