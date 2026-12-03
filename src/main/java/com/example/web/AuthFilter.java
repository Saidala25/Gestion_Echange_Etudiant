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

/**
 * Gardien des zones protégées : /etudiant/*, /responsable/*, /admin/*.
 * Les autres adresses (/login, /register, /index.jsp, /css/...) ne passent pas par ici.
 */
@WebFilter({"/etudiant/*", "/responsable/*", "/admin/*"})
public class AuthFilter implements Filter {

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

        // 3. Quel rôle a l'utilisateur, et quelle zone demande-t-il ?
        String role = (String) session.getAttribute(SessionConstants.ROLE);
        // adresse complète demandée, sans le nom du projet (marche pour toutes les servlets)
        String path = request.getRequestURI().substring(request.getContextPath().length());

        String roleRequis = null;
        if (path.startsWith("/etudiant/")) {
            roleRequis = SessionConstants.ROLE_ETUDIANT;
        } else if (path.startsWith("/responsable/")) {
            roleRequis = SessionConstants.ROLE_RESPONSABLE;
        } else if (path.startsWith("/admin/")) {
            roleRequis = SessionConstants.ROLE_ADMINISTRATEUR;
        }

        // 4. Mauvais rôle pour cette zone : retour à l'accueil
        if (roleRequis == null || !roleRequis.equals(role)) {
            response.sendRedirect(ctx + "/index.jsp");
            return;
        }

        // 5. Tout est bon : on laisse passer la requête
        chain.doFilter(request, response);
    }
}