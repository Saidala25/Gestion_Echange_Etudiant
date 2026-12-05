<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.example.model.Utilisateur,com.example.util.HtmlUtil" %>
<% request.setAttribute("pageTitle", "Administration"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<%
    List<Utilisateur> comptes = (List<Utilisateur>) request.getAttribute("utilisateurs");
    List<Utilisateur> universitesListe = (List<Utilisateur>) request.getAttribute("universites");
    Utilisateur moi = (Utilisateur) utilisateur;   // "utilisateur" est déclaré par header.jsp
%>
<div class="container">
    <div class="page-heading admin-page-heading">
        <div><p class="page-eyebrow">Pilotage de la plateforme</p><h1>Administration</h1><p>Gérez les comptes et les universités partenaires depuis votre espace de contrôle.</p></div>
    </div>
    <div class="admin-forms">
        <section class="form-card"><h2>Créer un responsable</h2>
            <form method="post" action="<%= request.getContextPath() %>/admin/responsables/creer">
                <div class="form-group"><label for="responsable-nom">Nom complet</label><input id="responsable-nom" name="nom" autocomplete="name" maxlength="255" required></div>
                <div class="form-group"><label for="responsable-email">Email</label><input id="responsable-email" name="email" type="email" autocomplete="email" maxlength="255" required></div>
                <div class="form-group"><label for="responsable-password">Mot de passe initial</label><input id="responsable-password" name="motDePasse" type="password" autocomplete="new-password" minlength="8" required></div>
                <button class="btn btn-solid" type="submit">Créer le compte</button>
            </form>
        </section>
        <section class="form-card"><h2>Ajouter une université partenaire</h2>
            <form method="post" action="<%= request.getContextPath() %>/admin/universites/creer">
                <div class="form-group"><label for="universite-nom">Nom de l'université</label><input id="universite-nom" name="nom" autocomplete="organization" maxlength="255" required></div>
                <div class="form-group"><label for="universite-email">Email de contact</label><input id="universite-email" name="email" type="email" autocomplete="email" maxlength="255" required></div>
                <div class="form-group"><label for="universite-password">Mot de passe initial</label><input id="universite-password" name="motDePasse" type="password" autocomplete="new-password" minlength="8" required></div>
                <button class="btn btn-solid" type="submit">Ajouter l'université</button>
            </form>
        </section>
    </div>

    <h2>Comptes utilisateurs</h2>
    <% if (comptes == null || comptes.isEmpty()) { %><div class="empty-state">Aucun compte à afficher.</div><% } else { %>
    <div class="table-wrap"><table class="table"><caption class="sr-only">Comptes utilisateurs</caption><thead><tr><th scope="col">Nom</th><th scope="col">Email</th><th scope="col">Rôle</th><th scope="col">État</th><th scope="col">Actions</th></tr></thead><tbody>
    <% for (Utilisateur compte : comptes) { %><tr>
        <td><%= HtmlUtil.escape(compte.getNom()) %></td><td><%= HtmlUtil.escape(compte.getEmail()) %></td>
        <td><%= HtmlUtil.escape(compte.getRole()) %></td>
        <td><span class="badge <%= compte.isActif() ? "badge-acceptee" : "badge-fermee" %>"><%= compte.isActif() ? "Actif" : "Désactivé" %></span></td>
        <td class="actions-cell"><form method="post" action="<%= request.getContextPath() %>/admin/comptes/activation" class="inline-form">
            <input type="hidden" name="id" value="<%= compte.getId() %>"><input type="hidden" name="actif" value="<%= !compte.isActif() %>">
            <button class="btn btn-small <%= compte.isActif() ? "btn-danger" : "btn-solid" %>" type="submit"><%= compte.isActif() ? "Désactiver" : "Activer" %></button>
        </form>
            <a class="btn btn-small btn-secondary-light" href="<%= request.getContextPath() %>/admin/comptes/modifier?id=<%= compte.getId() %>">Modifier</a>
            <% if (moi == null || !moi.getId().equals(compte.getId())) { %>
            <form method="post" action="<%= request.getContextPath() %>/admin/comptes/supprimer" class="inline-form" onsubmit="return confirm('Supprimer définitivement ce compte ?');">
                <input type="hidden" name="id" value="<%= compte.getId() %>">
                <button class="btn btn-small btn-danger" type="submit">Supprimer</button>
            </form>
            <% } %></td>
    </tr><% } %>
    </tbody></table></div><% } %>

    <h2 class="section-heading">Universités partenaires</h2>
    <% if (universitesListe == null || universitesListe.isEmpty()) { %><div class="empty-state">Aucune université partenaire enregistrée.</div><% } else { %>
    <div class="table-wrap"><table class="table"><caption class="sr-only">Universités partenaires</caption><thead><tr><th scope="col">Nom</th><th scope="col">Email</th><th scope="col">État</th></tr></thead><tbody>
    <% for (Utilisateur universite : universitesListe) { %><tr><td><%= HtmlUtil.escape(universite.getNom()) %></td><td><%= HtmlUtil.escape(universite.getEmail()) %></td><td><%= universite.isActif() ? "Active" : "Désactivée" %></td></tr><% } %>
    </tbody></table></div><% } %>
</div>
<%@ include file="/WEB-INF/jspf/footer.jsp" %>
