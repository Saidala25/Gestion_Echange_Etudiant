package com.example.web;

import com.example.model.Utilisateur;
import com.example.util.SessionConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

final class WebUtil {
    private WebUtil() { }

    static Utilisateur utilisateur(HttpServletRequest request) {
        Object value = request.getSession(false) == null ? null
                : request.getSession(false).getAttribute(SessionConstants.UTILISATEUR);
        return value instanceof Utilisateur u ? u : null;
    }

    static boolean role(HttpServletRequest request, String attendu) {
        return request.getSession(false) != null
                && attendu.equals(request.getSession(false).getAttribute(SessionConstants.ROLE));
    }

    static boolean proteger(HttpServletRequest request, HttpServletResponse response, String role)
            throws IOException {
        if (utilisateur(request) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (!role(request, role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }

    static void flash(HttpServletRequest request, String type, String message) {
        HttpSession session = request.getSession();
        session.setAttribute("flashType", type);
        session.setAttribute("flashMessage", message);
    }

    static void afficherFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return;
        Object type = session.getAttribute("flashType");
        Object message = session.getAttribute("flashMessage");
        if (type != null) request.setAttribute("flashType", type);
        if (message != null) request.setAttribute("flashMessage", message);
        session.removeAttribute("flashType");
        session.removeAttribute("flashMessage");
    }
}
