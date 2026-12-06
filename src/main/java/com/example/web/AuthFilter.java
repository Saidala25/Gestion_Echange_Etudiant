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

@WebFilter({"/etudiant/*", "/responsable/*", "/admin/*", "/universite/*"})
public class AuthFilter implements Filter {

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

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute(SessionConstants.UTILISATEUR) == null) {
            response.sendRedirect(ctx + "/login");
            return;
        }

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

        String role = (String) session.getAttribute(SessionConstants.ROLE);
        if (roleRequis == null || !roleRequis.equals(role)) {
            response.sendRedirect(ctx + "/index.jsp");
            return;
        }

        chain.doFilter(request, response);
    }
}
