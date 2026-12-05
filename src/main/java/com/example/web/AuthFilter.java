package com.example.web;

import com.example.util.SessionConstants;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

/**
 * Gardien des zones protégées. Chaque zone est réservée à un rôle.
 * Les autres adresses (/login, /register, /index.jsp, /css/...) ne passent pas par ici.
 */
@WebFilter({"/etudiant/*", "/responsable/*", "/admin/*", "/universite/*"})
public class AuthFilter implements Filter {

    /** Zone (début de l'adresse) -> rôle autorisé. Une nouvelle zone = une ligne de plus ici. */
    private static final Map<String, String> ZONES = Map.of(
            "/etudiant/", SessionConstants.ROLE_ETUDIANT,
            "/responsable/", SessionConstants.ROLE_RESPONSABLE,
            "/admin/", SessionConstants.ROLE_ADMINISTRATEUR,
            "/universite/", SessionConstants.ROLE_UNIVERSITE);

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String ctx = request.getContextPath();

        // 1. Lire la session SANS en créer une (false = ne pas créer)
        HttpSession session = request.getSession(false);

        // 2. Pas connecté : session absente, ou session sans utilisateur
        if (session == null || session.getAttribute(SessionConstants.UTILISATEUR) == null) {
            response.sendRedirect(ctx + "/login");
            return;
        }

        // 3. Adresse réellement demandée, sans le nom du projet.
        //    (getServletPath() ne convient pas : pour une servlet déclarée avec "/*" il omet la fin.)
        String path = request.getRequestURI().substring(ctx.length());
        if (!path.endsWith("/")) {
            path = path + "/";
        }

        String roleRequis = null;
        for (Map.Entry<String, String> zone : ZONES.entrySet()) {
            if (path.startsWith(zone.getKey())) {
                roleRequis = zone.getValue();
                break;
            }
        }

        // 4. Mauvais rôle pour cette zone : retour à l'accueil
        String role = (String) session.getAttribute(SessionConstants.ROLE);
        if (roleRequis == null || !roleRequis.equals(role)) {
            response.sendRedirect(ctx + "/index.jsp");
            return;
        }

        // 5. Tout est bon : on laisse passer la requête
        chain.doFilter(request, response);
    }
}
