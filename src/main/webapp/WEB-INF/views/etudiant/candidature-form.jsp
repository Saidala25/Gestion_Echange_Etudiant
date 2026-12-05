<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.example.model.Offre, com.example.util.HtmlUtil" %>
<% request.setAttribute("pageTitle", "Postuler"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>
<%
    Offre offre = (Offre) request.getAttribute("offre");
%>

<section class="form-card upload-card">
    <h1>Postuler : <%= HtmlUtil.escape(offre.getTitre()) %></h1>

    <form method="post" enctype="multipart/form-data"
          action="<%= request.getContextPath() %>/etudiant/candidatures/nouvelle?offreId=<%= offre.getId() %>">

        <div class="form-group">
            <label for="documents">Documents (CV, lettre de motivation, relevés...)</label>
            <input type="file" id="documents" name="documents" multiple required
                   aria-describedby="documents-help" accept=".pdf,.png,.jpg,.jpeg,.doc,.docx">
            <small id="documents-help">PDF, images ou Word. 5 Mo maximum par fichier.</small>
        </div>

        <button type="submit" class="btn btn-solid">Envoyer ma candidature</button>
        <a class="btn btn-small" href="<%= request.getContextPath() %>/etudiant/offres/detail?id=<%= offre.getId() %>">Annuler</a>
    </form>
</section>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>