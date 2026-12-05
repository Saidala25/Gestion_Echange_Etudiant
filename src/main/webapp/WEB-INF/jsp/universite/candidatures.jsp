<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.example.model.Candidature,com.example.model.Document,com.example.util.CandidatureVue,com.example.util.HtmlUtil,com.example.util.StatutConstants" %>
<% request.setAttribute("pageTitle", "Candidatures retenues"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<%
    List<Candidature> aDecider = (List<Candidature>) request.getAttribute("aDecider");
    List<Candidature> acceptees = (List<Candidature>) request.getAttribute("acceptees");
%>
<div class="container">
    <p><a href="<%= request.getContextPath() %>/universite/dashboard">&larr; Retour à mes offres</a></p>
    <div class="page-title">
        <div><p class="page-eyebrow">Décision finale</p><h1>Candidatures retenues</h1></div>
        <p class="page-summary">Ces dossiers ont été présélectionnés par un responsable. Consultez-les et prenez votre décision finale.</p>
    </div>

    <h2>À décider</h2>
    <% if (aDecider == null || aDecider.isEmpty()) { %>
    <div class="empty-state">Aucune candidature en attente de votre décision.</div>
    <% } else { %>
    <div class="application-list">
        <% for (Candidature candidature : aDecider) { %>
        <article class="application-card">
            <div class="page-heading">
                <div>
                    <h2>Dossier #<%= candidature.getId() %> : <%= HtmlUtil.escape(candidature.getEtudiant().getNom()) %></h2>
                    <p>Offre : <strong><%= HtmlUtil.escape(candidature.getOffre().getTitre()) %></strong>
                        &middot; déposé le <%= HtmlUtil.escape(candidature.getDateCandidature()) %></p>
                    <p><small><%= HtmlUtil.escape(candidature.getEtudiant().getEmail()) %></small></p>
                </div>
                <span class="badge <%= CandidatureVue.badge(candidature.getStatut()) %>"><%= HtmlUtil.escape(CandidatureVue.libelle(candidature.getStatut())) %></span>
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
                </li>
                <% } %>
            </ul>
            <% } %>
            <div class="form-actions">
                <form method="post" action="<%= request.getContextPath() %>/universite/candidatures/decision">
                    <input type="hidden" name="id" value="<%= candidature.getId() %>">
                    <input type="hidden" name="statut" value="<%= StatutConstants.ACCEPTEE %>">
                    <button type="submit" class="btn btn-solid">Accepter</button>
                </form>
                <form method="post" action="<%= request.getContextPath() %>/universite/candidatures/decision"
                      onsubmit="return confirm('Refuser définitivement cette candidature ?');">
                    <input type="hidden" name="id" value="<%= candidature.getId() %>">
                    <input type="hidden" name="statut" value="<%= StatutConstants.REFUSEE %>">
                    <button type="submit" class="btn btn-danger">Refuser</button>
                </form>
            </div>
        </article>
        <% } %>
    </div>
    <% } %>

    <h2>Candidatures acceptées</h2>
    <% if (acceptees == null || acceptees.isEmpty()) { %>
    <div class="empty-state">Aucune candidature acceptée pour le moment.</div>
    <% } else { %>
    <div class="table-wrap"><table class="table"><caption class="sr-only">Candidatures acceptées</caption>
        <thead><tr><th>Étudiant</th><th>Offre</th><th>Déposée le</th><th>Statut</th></tr></thead>
        <tbody>
        <% for (Candidature candidature : acceptees) { %>
        <tr>
            <td><%= HtmlUtil.escape(candidature.getEtudiant().getNom()) %></td>
            <td><%= HtmlUtil.escape(candidature.getOffre().getTitre()) %></td>
            <td><%= HtmlUtil.escape(candidature.getDateCandidature()) %></td>
            <td><span class="badge <%= CandidatureVue.badge(candidature.getStatut()) %>"><%= HtmlUtil.escape(CandidatureVue.libelle(candidature.getStatut())) %></span></td>
        </tr>
        <% } %>
        </tbody>
    </table></div>
    <% } %>
</div>
<%@ include file="/WEB-INF/jspf/footer.jsp" %>
