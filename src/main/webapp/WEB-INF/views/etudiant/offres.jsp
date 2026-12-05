<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.example.model.Offre, com.example.util.HtmlUtil" %>
<% request.setAttribute("pageTitle", "Offres de mobilité"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>

<div class="container">
    <div class="page-title">
        <div><p class="page-eyebrow">Catalogue des opportunités</p><h1>Offres de mobilité</h1></div>
        <p class="page-summary">Explorez les programmes proposés par nos universités partenaires et trouvez la prochaine étape de votre parcours.</p>
    </div>

    <%
        List<Offre> offres = (List<Offre>) request.getAttribute("offres");
        if (offres == null || offres.isEmpty()) {
    %>
    <p>Aucune offre ouverte pour le moment.</p>
    <% } else { %>
    <div class="cards" aria-label="Liste des offres de mobilité">
        <% for (Offre o : offres) { %>
        <article class="card">
            <h3><%= HtmlUtil.escape(o.getTitre()) %></h3>
            <p><%= HtmlUtil.escape(o.getUniversite().getNom()) %></p>
            <p>
                <span class="badge badge-ouverte">OUVERTE</span>
                <% if (o.getDateLimite() != null) { %>
                Date limite : <%= o.getDateLimite() %>
                <% } %>
            </p>
            <a class="btn btn-solid btn-small"
               href="<%= request.getContextPath() %>/etudiant/offres/detail?id=<%= o.getId() %>">
                Voir le détail
            </a>
        </article>
        <% } %>
    </div>
    <% } %>
</div>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>
