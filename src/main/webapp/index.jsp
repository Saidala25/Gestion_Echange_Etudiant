<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle", "Portail de Mobilité"); %>
<%@ include file="/WEB-INF/jspf/header.jsp" %>

    <section class="hero" aria-labelledby="hero-title">
        <div class="hero-layout">
        <div class="hero-content">
        <p class="hero-kicker">ENSA Agadir <span aria-hidden="true">·</span> Mobilité internationale</p>
        <h1 id="hero-title">Portail de Mobilité Étudiante</h1>

        <p>
            Découvrez les opportunités d'échange universitaire,
            consultez les offres de mobilité et déposez vos candidatures
            à travers une plateforme centralisée dédiée aux étudiants
            de l'ENSA Agadir.
        </p>

        <div class="hero-actions">
        <a href="<%= request.getContextPath() %>/login" class="btn btn-primary">
            Se connecter
        </a>

        <a href="#fonctionnalites" class="btn btn-secondary">
            Découvrir le portail
        </a>
        </div>
        </div>

        <aside class="journey-panel" aria-label="Les étapes de la mobilité">
            <div class="journey-panel-heading">
                <div><span class="panel-overline">Votre mobilité</span><h2>Un parcours clair</h2></div>
                <span class="journey-count">03 étapes</span>
            </div>
            <ol class="journey-list">
                <li><span class="journey-index">01</span><div><strong>Explorer</strong><p>Parcourez les offres des universités partenaires.</p></div></li>
                <li><span class="journey-index">02</span><div><strong>Préparer</strong><p>Déposez votre candidature et vos documents.</p></div></li>
                <li><span class="journey-index">03</span><div><strong>Suivre</strong><p>Consultez l’évolution de votre dossier.</p></div></li>
            </ol>
            <div class="journey-panel-footer"><span class="status-dot" aria-hidden="true"></span> Votre projet de mobilité commence ici</div>
        </aside>
        </div>
    </section>

    <section class="features" id="fonctionnalites" aria-labelledby="features-title">

        <p class="section-kicker">Un parcours simple et centralisé</p>
        <h2 id="features-title">Tout votre parcours de mobilité, au même endroit</h2>

        <div class="cards">

            <article class="card">
                <h3>Offres de mobilité</h3>
                <p>
                    Consultez les différentes opportunités
                    d'échange proposées par les universités partenaires.
                </p>
            </article>

            <article class="card">
                <h3>Candidatures en ligne</h3>
                <p>
                    Déposez vos candidatures et transmettez
                    les documents nécessaires directement sur la plateforme.
                </p>
            </article>

            <article class="card">
                <h3>Suivi des candidatures</h3>
                <p>
                    Consultez l'état de vos candidatures
                    et suivez leur évolution.
                </p>
            </article>

        </div>
    </section>

<%@ include file="/WEB-INF/jspf/footer.jsp" %>
