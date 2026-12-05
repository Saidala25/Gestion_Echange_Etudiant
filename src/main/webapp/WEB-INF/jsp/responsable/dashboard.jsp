<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.example.model.Offre,com.example.util.HtmlUtil,com.example.util.OffreVue,com.example.util.StatutConstants" %>
<% request.setAttribute("pageTitle", "Espace responsable"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<div class="container">
    <div class="page-heading">
        <div><h1>Espace responsable</h1><p>Validez les offres proposées par les universités, gérez vos offres et consultez les candidatures reçues.</p></div>
        <a class="btn btn-solid" href="<%= request.getContextPath() %>/responsable/offres/nouvelle">Créer une offre</a>
    </div>

    <h2>Offres à valider</h2>
    <%
        List<Offre> enValidation = (List<Offre>) request.getAttribute("offresEnValidation");
        if (enValidation == null || enValidation.isEmpty()) {
    %>
    <div class="empty-state">Aucune offre n'attend votre validation.</div>
    <% } else { %>
    <div class="table-wrap"><table class="table">
        <caption class="sr-only">Offres en attente de validation</caption><thead><tr><th scope="col">Offre</th><th scope="col">Université</th><th scope="col">Date limite</th><th scope="col">Actions</th></tr></thead>
        <tbody>
        <% for (Offre proposee : enValidation) { %>
        <tr>
            <td>
                <strong><%= HtmlUtil.escape(proposee.getTitre()) %></strong>
                <details><summary>Voir la description</summary><p><%= HtmlUtil.escape(proposee.getDescription()) %></p></details>
            </td>
            <td><%= proposee.getUniversite() == null ? "—" : HtmlUtil.escape(proposee.getUniversite().getNom()) %></td>
            <td><%= proposee.getDateLimite() == null ? "Non définie" : HtmlUtil.escape(proposee.getDateLimite()) %></td>
            <td class="actions-cell">
                <form method="post" action="<%= request.getContextPath() %>/responsable/offres/valider" class="inline-form">
                    <input type="hidden" name="id" value="<%= proposee.getId() %>">
                    <button class="btn btn-small btn-solid" type="submit">Valider</button>
                </form>
                <form method="post" action="<%= request.getContextPath() %>/responsable/offres/rejeter" class="inline-form" onsubmit="return confirm('Rejeter cette offre ?');">
                    <input type="hidden" name="id" value="<%= proposee.getId() %>">
                    <button class="btn btn-small btn-danger" type="submit">Rejeter</button>
                </form>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table></div>
    <% } %>

    <h2 class="section-heading">Mes offres</h2>
    <%
        List<Offre> offres = (List<Offre>) request.getAttribute("offres");
        if (offres == null || offres.isEmpty()) {
    %>
    <div class="empty-state">Aucune offre n'est encore enregistrée.</div>
    <% } else { %>
    <div class="table-wrap"><table class="table">
        <caption class="sr-only">Offres gérées par le responsable</caption><thead><tr><th scope="col">Titre</th><th scope="col">Université</th><th scope="col">Publication</th><th scope="col">Date limite</th><th scope="col">Statut</th><th scope="col">Actions</th></tr></thead>
        <tbody>
        <% for (Offre offre : offres) { %>
        <tr>
            <td><strong><%= HtmlUtil.escape(offre.getTitre()) %></strong></td>
            <td><%= offre.getUniversite() == null ? "—" : HtmlUtil.escape(offre.getUniversite().getNom()) %></td>
            <td><%= HtmlUtil.escape(offre.getDatePublication()) %></td>
            <td><%= offre.getDateLimite() == null ? "Non définie" : HtmlUtil.escape(offre.getDateLimite()) %></td>
            <td><span class="badge <%= OffreVue.badge(offre.getStatut()) %>"><%= HtmlUtil.escape(OffreVue.libelle(offre.getStatut())) %></span></td>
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
