<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    Object codeErreur = request.getAttribute("jakarta.servlet.error.status_code");
    String code = codeErreur == null ? "Erreur" : codeErreur.toString();
    String messageErreur = "Une erreur est survenue pendant le traitement de votre demande.";
    if ("403".equals(code)) messageErreur = "Vous n'avez pas les droits nécessaires pour accéder à cette page.";
    else if ("404".equals(code)) messageErreur = "La page demandée est introuvable.";
    else if ("503".equals(code)) messageErreur = "Cette fonctionnalité dépend d'un service qui n'est pas encore disponible.";
    request.setAttribute("pageTitle", "Erreur " + code);
%>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<div class="container error-page">
    <p class="error-code"><%= com.example.util.HtmlUtil.escape(code) %></p>
    <h1><%= com.example.util.HtmlUtil.escape(messageErreur) %></h1>
    <a class="btn btn-solid" href="<%= request.getContextPath() %>/index.jsp">Retour à l'accueil</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jsp" %>
