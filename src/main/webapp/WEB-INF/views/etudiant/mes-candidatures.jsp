<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.example.model.Candidature, com.example.model.Document, com.example.util.HtmlUtil, com.example.util.StatutConstants" %>
<% request.setAttribute("pageTitle", "Mes candidatures"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>

<div class="container">
    <h1>Mes candidatures</h1>

    <%
        List<Candidature> candidatures = (List<Candidature>) request.getAttribute("candidatures");
        if (candidatures == null || candidatures.isEmpty()) {
    %>
    <p>Vous n'avez pas encore postulé.
        <a href="<%= request.getContextPath() %>/etudiant/offres">Voir les offres</a></p>
    <% } else { %>
    <table class="table">
        <tr>
            <th>Offre</th>
            <th>Date</th>
            <th>Documents</th>
            <th>Statut</th>
        </tr>
        <% for (Candidature c : candidatures) {
            String badge = StatutConstants.ACCEPTEE.equals(c.getStatut()) ? "badge-acceptee"
                    : StatutConstants.REFUSEE.equals(c.getStatut()) ? "badge-refusee"
                    : "badge-attente";
        %>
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
            <td><span class="badge <%= badge %>"><%= HtmlUtil.escape(c.getStatut()) %></span></td>
        </tr>
        <% } %>
    </table>
    <% } %>
</div>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>