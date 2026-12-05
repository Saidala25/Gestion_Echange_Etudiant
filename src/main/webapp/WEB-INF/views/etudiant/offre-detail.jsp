<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.example.model.Offre, com.example.util.HtmlUtil" %>
<% request.setAttribute("pageTitle", "Détail de l'offre"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>

<%
    Offre offre = (Offre) request.getAttribute("offre");
%>

<div class="container">
    <h1><%= HtmlUtil.escape(offre.getTitre()) %></h1>

    <section class="form-card offer-detail-card" aria-label="D&#233;tails de l'offre">
        <div class="offer-meta">
        <p><strong>Université :</strong> <%= HtmlUtil.escape(offre.getUniversite().getNom()) %></p>
        <p><strong>Publiée le :</strong> <%= offre.getDatePublication() %></p>
        <% if (offre.getDateLimite() != null) { %>
        <p><strong>Date limite :</strong> <%= offre.getDateLimite() %></p>
        <% } %>
        <p>
            <strong>Statut :</strong>
            <span class="badge badge-ouverte"><%= offre.getStatut() %></span>
        </p>
        </div>
        <div class="offer-description"><%= HtmlUtil.escape(offre.getDescription()) %></div>
        <div class="form-actions">
        <a class="btn btn-solid"
           href="<%= request.getContextPath() %>/etudiant/candidatures/nouvelle?offreId=<%= offre.getId() %>">
            Postuler
        </a>
        <a class="btn btn-small"
           href="<%= request.getContextPath() %>/etudiant/offres">Retour aux offres</a>
        </div>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>
