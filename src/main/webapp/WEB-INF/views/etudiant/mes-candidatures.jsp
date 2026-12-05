<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.example.model.Candidature, com.example.model.Document, com.example.util.CandidatureVue, com.example.util.HtmlUtil" %>
<% request.setAttribute("pageTitle", "Mes candidatures"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>

<div class="container">
    <div class="page-title">
        <div><p class="page-eyebrow">Espace étudiant</p><h1>Mes candidatures</h1></div>
        <p class="page-summary">Retrouvez vos dossiers déposés et consultez leur statut depuis un seul espace.</p>
    </div>

    <%
        List<Candidature> candidatures = (List<Candidature>) request.getAttribute("candidatures");
        if (candidatures == null || candidatures.isEmpty()) {
    %>
    <p>Vous n'avez pas encore postulé.
        <a href="<%= request.getContextPath() %>/etudiant/offres">Voir les offres</a></p>
    <% } else { %>
    <div class="table-wrap">
    <table class="table">
        <caption class="sr-only">Suivi de mes candidatures</caption>
        <thead>
        <tr>
            <th>Offre</th>
            <th>Date</th>
            <th>Documents</th>
            <th>Statut</th>
        </tr>
        </thead>
        <tbody>
        <% for (Candidature c : candidatures) { %>
        <tr>
            <td><%= HtmlUtil.escape(c.getOffre().getTitre()) %></td>
            <td><%= c.getDateCandidature() %></td>
            <td>
                <% if (c.getDocuments() != null) {
                    for (Document d : c.getDocuments()) { %>
                <%= HtmlUtil.escape(d.getNomFichier()) %><br>
                <%     }
                } %>
            </td>
            <td><span class="badge <%= CandidatureVue.badge(c.getStatut()) %>"><%= HtmlUtil.escape(CandidatureVue.libelle(c.getStatut())) %></span></td>
        </tr>
        <% } %>
        </tbody>
    </table>
    </div>
    <% } %>
</div>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>
