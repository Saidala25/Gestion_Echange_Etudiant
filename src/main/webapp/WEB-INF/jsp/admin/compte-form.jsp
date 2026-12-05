<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.example.model.Utilisateur,com.example.util.HtmlUtil" %>
<% request.setAttribute("pageTitle", "Modifier un compte"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<%
    Utilisateur compteForm = (Utilisateur) request.getAttribute("compte");
%>
<div class="container narrow-container">
    <h1>Modifier un compte</h1>
    <p>Rôle : <strong><%= HtmlUtil.escape(compteForm.getRole()) %></strong></p>
    <form class="form-card form-card-wide" method="post" action="<%= request.getContextPath() %>/admin/comptes/modifier">
        <input type="hidden" name="id" value="<%= compteForm.getId() %>">
        <div class="form-group"><label for="nom">Nom</label><input id="nom" name="nom" autocomplete="name" maxlength="255" required value="<%= HtmlUtil.escape(compteForm.getNom()) %>"></div>
        <div class="form-group"><label for="email">Email</label><input id="email" name="email" type="email" autocomplete="email" maxlength="255" required value="<%= HtmlUtil.escape(compteForm.getEmail()) %>"></div>
        <div class="form-actions"><button class="btn btn-solid" type="submit">Enregistrer</button><a class="btn btn-secondary-light" href="<%= request.getContextPath() %>/admin/dashboard">Annuler</a></div>
    </form>
</div>
<%@ include file="/WEB-INF/jspf/footer.jsp" %>
