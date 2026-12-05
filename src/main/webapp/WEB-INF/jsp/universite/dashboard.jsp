<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.example.model.Offre,com.example.util.HtmlUtil,com.example.util.OffreVue,com.example.util.StatutConstants" %>
<% request.setAttribute("pageTitle", "Espace université"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<div class="container">
    <div class="page-heading">
        <div><h1>Espace université</h1><p>Proposez vos offres de mobilité. Elles sont publiées après validation par un responsable.</p></div>
        <a class="btn btn-solid" href="<%= request.getContextPath() %>/universite/offres/nouvelle">Proposer une offre</a>
    </div>
    <%
        Integer nbADecider = (Integer) request.getAttribute("nbADecider");
        int aDecider = nbADecider == null ? 0 : nbADecider;
    %>
    <div class="empty-state">
        <strong>Candidatures retenues par un responsable : <%= aDecider %></strong> à décider.
        <a class="btn btn-small btn-solid" href="<%= request.getContextPath() %>/universite/candidatures">Voir les candidatures</a>
    </div>
    <h2>Mes offres</h2>
    <%
        List<Offre> offres = (List<Offre>) request.getAttribute("offres");
        if (offres == null || offres.isEmpty()) {
    %>
    <div class="empty-state">Vous n'avez pas encore proposé d'offre.</div>
    <% } else { %>
    <div class="table-wrap"><table class="table">
        <caption class="sr-only">Offres proposées par cette université</caption><thead><tr><th scope="col">Titre</th><th scope="col">Proposée le</th><th scope="col">Date limite</th><th scope="col">Statut</th><th scope="col">Actions</th></tr></thead>
        <tbody>
        <% for (Offre offre : offres) {
            boolean modifiable = StatutConstants.EN_VALIDATION.equals(offre.getStatut())
                    || StatutConstants.REJETEE.equals(offre.getStatut());
            boolean fermable = StatutConstants.OUVERTE.equals(offre.getStatut())
                    || StatutConstants.EN_VALIDATION.equals(offre.getStatut());
        %>
        <tr>
            <td><strong><%= HtmlUtil.escape(offre.getTitre()) %></strong></td>
            <td><%= HtmlUtil.escape(offre.getDatePublication()) %></td>
            <td><%= offre.getDateLimite() == null ? "Non définie" : HtmlUtil.escape(offre.getDateLimite()) %></td>
            <td><span class="badge <%= OffreVue.badge(offre.getStatut()) %>"><%= HtmlUtil.escape(OffreVue.libelle(offre.getStatut())) %></span></td>
            <td class="actions-cell">
                <% if (modifiable) { %>
                <a class="btn btn-small btn-solid" href="<%= request.getContextPath() %>/universite/offres/modifier?id=<%= offre.getId() %>">Modifier</a>
                <% } %>
                <% if (fermable) { %>
                <form method="post" action="<%= request.getContextPath() %>/universite/offres/fermer" class="inline-form" onsubmit="return confirm('Fermer cette offre ?');">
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
