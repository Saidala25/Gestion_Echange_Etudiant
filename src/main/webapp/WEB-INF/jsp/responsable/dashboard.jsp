<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.example.model.Offre,com.example.util.HtmlUtil,com.example.util.StatutConstants" %>
<% request.setAttribute("pageTitle", "Espace responsable"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<div class="container">
    <div class="page-heading">
        <div><h1>Espace responsable</h1><p>Gérez vos offres de mobilité et consultez les candidatures reçues.</p></div>
        <a class="btn btn-solid" href="<%= request.getContextPath() %>/responsable/offres/nouvelle">Créer une offre</a>
    </div>
    <h2>Mes offres</h2>
    <%
        List<Offre> offres = (List<Offre>) request.getAttribute("offres");
        if (offres == null || offres.isEmpty()) {
    %>
        <div class="empty-state">Aucune offre n'est encore enregistrée.</div>
    <% } else { %>
        <div class="table-wrap"><table class="table">
            <thead><tr><th>Titre</th><th>Université</th><th>Publication</th><th>Date limite</th><th>Statut</th><th>Actions</th></tr></thead>
            <tbody>
            <% for (Offre offre : offres) { %>
                <tr>
                    <td><strong><%= HtmlUtil.escape(offre.getTitre()) %></strong></td>
                    <td><%= offre.getUniversite() == null ? "—" : HtmlUtil.escape(offre.getUniversite().getNom()) %></td>
                    <td><%= HtmlUtil.escape(offre.getDatePublication()) %></td>
                    <td><%= offre.getDateLimite() == null ? "Non définie" : HtmlUtil.escape(offre.getDateLimite()) %></td>
                    <td><span class="badge <%= StatutConstants.OUVERTE.equals(offre.getStatut()) ? "badge-ouverte" : "badge-fermee" %>"><%= HtmlUtil.escape(offre.getStatut()) %></span></td>
                    <td class="actions-cell">
                        <a class="btn btn-small btn-solid" href="<%= request.getContextPath() %>/responsable/offres/modifier?id=<%= offre.getId() %>">Modifier</a>
                        <a class="btn btn-small btn-secondary-light" href="<%= request.getContextPath() %>/responsable/offres/candidatures?id=<%= offre.getId() %>">Candidatures</a>
                        <% if (StatutConstants.OUVERTE.equals(offre.getStatut())) { %>
                            <form method="post" action="<%= request.getContextPath() %>/responsable/offres/fermer" class="inline-form" onsubmit="return confirm('Fermer cette offre ?');">
                                <input type="hidden" name="id" value="<%= offre.getId() %>">
                                <button class="btn btn-small btn-danger" type="submit">Fermer</button>
                            </form>
                        <% } %>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table></div>
    <% } %>
</div>
<%@ include file="/WEB-INF/jspf/footer.jsp" %>
