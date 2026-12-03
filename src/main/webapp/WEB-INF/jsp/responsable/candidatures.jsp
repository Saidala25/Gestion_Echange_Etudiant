<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.example.model.Candidature,com.example.model.Document,com.example.model.Offre,com.example.util.HtmlUtil,com.example.util.StatutConstants" %>
<% request.setAttribute("pageTitle", "Candidatures reçues"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<%
    Offre offreCourante = (Offre) request.getAttribute("offre");
    List<Candidature> candidatures = (List<Candidature>) request.getAttribute("candidatures");
%>
<div class="container">
    <p><a href="<%= request.getContextPath() %>/responsable/dashboard">&larr; Retour aux offres</a></p>
    <h1>Candidatures : <%= HtmlUtil.escape(offreCourante.getTitre()) %></h1>
    <% if (candidatures == null || candidatures.isEmpty()) { %>
        <div class="empty-state">Aucune candidature reçue pour cette offre.</div>
    <% } else { %>
        <div class="application-list">
        <% for (Candidature candidature : candidatures) { %>
            <article class="application-card">
                <div class="page-heading">
                    <div><h2>Dossier #<%= candidature.getId() %></h2><p>Déposé le <%= HtmlUtil.escape(candidature.getDateCandidature()) %></p></div>
                    <span class="badge <%= StatutConstants.EN_ATTENTE.equals(candidature.getStatut()) ? "badge-attente" : StatutConstants.ACCEPTEE.equals(candidature.getStatut()) ? "badge-acceptee" : "badge-refusee" %>"><%= HtmlUtil.escape(candidature.getStatut()) %></span>
                </div>
                <h3>Documents joints</h3>
                <% List<Document> documents = candidature.getDocuments();
                   if (documents == null || documents.isEmpty()) { %>
                    <p>Aucun document joint.</p>
                <% } else { %>
                    <ul class="document-list">
                    <% for (Document document : documents) { %>
                        <li><strong><%= HtmlUtil.escape(document.getNomFichier()) %></strong>
                            <% if (document.getType() != null) { %><span>(<%= HtmlUtil.escape(document.getType()) %>)</span><% } %>
                            <% if (document.getUrl() != null) { %><small><%= HtmlUtil.escape(document.getUrl()) %></small><% } %>
                        </li>
                    <% } %>
                    </ul>
                <% } %>
                <% if (StatutConstants.EN_ATTENTE.equals(candidature.getStatut())) { %>
                    <div class="form-actions">
                        <form method="post" action="<%= request.getContextPath() %>/responsable/candidatures/statut">
                            <input type="hidden" name="id" value="<%= candidature.getId() %>"><input type="hidden" name="offreId" value="<%= offreCourante.getId() %>"><input type="hidden" name="statut" value="<%= StatutConstants.ACCEPTEE %>">
                            <button type="submit" class="btn btn-solid">Accepter</button>
                        </form>
                        <form method="post" action="<%= request.getContextPath() %>/responsable/candidatures/statut">
                            <input type="hidden" name="id" value="<%= candidature.getId() %>"><input type="hidden" name="offreId" value="<%= offreCourante.getId() %>"><input type="hidden" name="statut" value="<%= StatutConstants.REFUSEE %>">
                            <button type="submit" class="btn btn-danger">Refuser</button>
                        </form>
                    </div>
                <% } %>
            </article>
        <% } %>
        </div>
    <% } %>
</div>
<%@ include file="/WEB-INF/jspf/footer.jsp" %>
