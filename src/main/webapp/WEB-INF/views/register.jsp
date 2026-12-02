<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle", "Inscription"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>

<div class="form-card">
    <h1>Créer un compte étudiant</h1>

    <% if (request.getAttribute("erreur") != null) { %>
    <div class="alert alert-error">${erreur}</div>
    <% } %>

    <form method="post" action="<%= request.getContextPath() %>/register">
        <div class="form-group">
            <label for="nom">Nom complet</label>
            <input type="text" id="nom" name="nom" required>
        </div>

        <div class="form-group">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" required>
        </div>

        <div class="form-group">
            <label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" required>
            <small>${regleMotDePasse}</small>
        </div>

        <button type="submit" class="btn btn-solid">S'inscrire</button>
    </form>

    <p>Déjà inscrit ?
        <a href="<%= request.getContextPath() %>/login">Se connecter</a>
    </p>
</div>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>