<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle", "Inscription"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>

<div class="form-card auth-card">
    <p class="section-kicker">Rejoignez le portail</p>
    <h1>Créer un compte étudiant</h1>
    <p class="auth-intro">Créez votre espace pour découvrir les offres et suivre vos candidatures.</p>

    <% if (request.getAttribute("erreur") != null) { %>
    <div class="alert alert-error" role="alert">${erreur}</div>
    <% } %>

    <form method="post" action="<%= request.getContextPath() %>/register">
        <div class="form-group">
            <label for="nom">Nom complet</label>
            <input type="text" id="nom" name="nom" autocomplete="name" maxlength="255" required>
        </div>

        <div class="form-group">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" autocomplete="email" maxlength="255" required>
        </div>

        <div class="form-group">
            <label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" autocomplete="new-password" minlength="8" aria-describedby="regle-mot-de-passe" required>
            <small id="regle-mot-de-passe">${regleMotDePasse}</small>
        </div>

        <button type="submit" class="btn btn-solid">S'inscrire</button>
    </form>

    <p>Déjà inscrit ?
        <a href="<%= request.getContextPath() %>/login">Se connecter</a>
    </p>
</div>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>
