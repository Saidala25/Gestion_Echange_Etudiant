<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle", "Connexion"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>

<div class="form-card">
    <h1>Connexion</h1>

    <% if (request.getAttribute("erreur") != null) { %>
    <div class="alert alert-error">${erreur}</div>
    <% } %>

    <form method="post" action="<%= request.getContextPath() %>/login">
        <div class="form-group">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" required>
        </div>

        <div class="form-group">
            <label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" required>
        </div>

        <button type="submit" class="btn btn-solid">Se connecter</button>
    </form>

    <p>Pas encore de compte ?
        <a href="<%= request.getContextPath() %>/register">Créer un compte</a>
    </p>
</div>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>