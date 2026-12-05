<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.example.model.Offre, com.example.util.HtmlUtil" %>
<% request.setAttribute("pageTitle", "Détail de l'offre"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>

<%
    Offre offre = (Offre) request.getAttribute("offre");
%>

<div class="container">
    <h1><%= HtmlUtil.escape(offre.getTitre()) %></h1>

    <div class="form-card" style="max-width: 800px; margin: 0;">
        <p><strong>Université :</strong> <%= HtmlUtil.escape(offre.getUniversite().getNom()) %></p>
        <p><strong>Publiée le :</strong> <%= offre.getDatePublication() %></p>
        <% if (offre.getDateLimite() != null) { %>
        <p><strong>Date limite :</strong> <%= offre.getDateLimite() %></p>
        <% } %>
        <p>
            <strong>Statut :</strong>
            <span class="badge badge-ouverte"><%= offre.getStatut() %></span>
        </p>
        <br>
        <p><%= HtmlUtil.escape(offre.getDescription()) %></p>
        <br>
        <a class="btn btn-solid"
           href="<%= request.getContextPath() %>/etudiant/candidatures/nouvelle?offreId=<%= offre.getId() %>">
            Postuler
        </a>
        <a class="btn btn-small"
           href="<%= request.getContextPath() %>/etudiant/offres">Retour aux offres</a>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>