<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.example.model.Offre,com.example.model.Utilisateur,com.example.util.HtmlUtil" %>
<% request.setAttribute("pageTitle", "Offre de mobilité"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<%
    Offre offreForm = (Offre) request.getAttribute("offre");
    List<Utilisateur> universitesForm = (List<Utilisateur>) request.getAttribute("universites");
    boolean edition = offreForm != null;
%>
<div class="container narrow-container">
    <h1><%= edition ? "Modifier l'offre" : "Créer une offre" %></h1>
    <% if (universitesForm == null || universitesForm.isEmpty()) { %>
        <div class="alert alert-error">Aucune université partenaire n'est enregistrée. Contactez l'administrateur avant de créer une offre.</div>
    <% } %>
    <form class="form-card form-card-wide" method="post" action="<%= request.getContextPath() %>/responsable/offres/enregistrer">
        <% if (edition) { %><input type="hidden" name="id" value="<%= offreForm.getId() %>"><% } %>
        <div class="form-group"><label for="titre">Titre *</label><input id="titre" name="titre" maxlength="255" required value="<%= edition ? HtmlUtil.escape(offreForm.getTitre()) : "" %>"></div>
        <div class="form-group"><label for="description">Description</label><textarea id="description" name="description" rows="6" maxlength="2000"><%= edition ? HtmlUtil.escape(offreForm.getDescription()) : "" %></textarea></div>
        <div class="form-group"><label for="universiteId">Université partenaire *</label>
            <select id="universiteId" name="universiteId" required>
                <option value="">Choisir une université</option>
                <% if (universitesForm != null) for (Utilisateur universite : universitesForm) {
                    Object selectedId = edition && offreForm.getUniversite() != null ? offreForm.getUniversite().getId() : null;
                %>
                    <option value="<%= universite.getId() %>" <%= selectedId != null && selectedId.equals(universite.getId()) ? "selected" : "" %>><%= HtmlUtil.escape(universite.getNom()) %></option>
                <% } %>
            </select>
        </div>
        <div class="form-group"><label for="dateLimite">Date limite de candidature</label><input id="dateLimite" name="dateLimite" type="date" min="<%= java.time.LocalDate.now() %>" value="<%= edition && offreForm.getDateLimite() != null ? offreForm.getDateLimite() : "" %>"></div>
        <div class="form-actions"><button class="btn btn-solid" type="submit" <%= universitesForm == null || universitesForm.isEmpty() ? "disabled" : "" %>>Enregistrer</button><a class="btn btn-secondary-light" href="<%= request.getContextPath() %>/responsable/dashboard">Annuler</a></div>
    </form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jsp" %>
