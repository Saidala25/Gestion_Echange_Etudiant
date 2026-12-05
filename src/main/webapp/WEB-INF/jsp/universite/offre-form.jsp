<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.example.model.Offre,com.example.util.HtmlUtil" %>
<% request.setAttribute("pageTitle", "Offre de mobilité"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<%
    Offre offreForm = (Offre) request.getAttribute("offre");
    boolean edition = offreForm != null;
%>
<div class="container narrow-container">
    <h1><%= edition ? "Modifier l'offre" : "Proposer une offre" %></h1>
    <p>L'offre sera visible des étudiants après validation par un responsable.</p>
    <form class="form-card form-card-wide" method="post" action="<%= request.getContextPath() %>/universite/offres/enregistrer">
        <% if (edition) { %><input type="hidden" name="id" value="<%= offreForm.getId() %>"><% } %>
        <div class="form-group"><label for="titre">Titre *</label><input id="titre" name="titre" maxlength="255" required value="<%= edition ? HtmlUtil.escape(offreForm.getTitre()) : "" %>"></div>
        <div class="form-group"><label for="description">Description</label><textarea id="description" name="description" rows="6" maxlength="2000"><%= edition ? HtmlUtil.escape(offreForm.getDescription()) : "" %></textarea></div>
        <div class="form-group"><label for="dateLimite">Date limite de candidature</label><input id="dateLimite" name="dateLimite" type="date" min="<%= java.time.LocalDate.now() %>" value="<%= edition && offreForm.getDateLimite() != null ? offreForm.getDateLimite() : "" %>"></div>
        <div class="form-actions"><button class="btn btn-solid" type="submit">Envoyer pour validation</button><a class="btn btn-secondary-light" href="<%= request.getContextPath() %>/universite/dashboard">Annuler</a></div>
    </form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jsp" %>
