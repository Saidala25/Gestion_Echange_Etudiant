package com.example.web;

import com.example.model.Responsable;
import com.example.model.UniversitePartenaire;
import com.example.service.AdminService;
import com.example.util.SessionConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/*")
public class AdminController extends HttpServlet {
    private final AdminService adminService = new AdminService();

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!WebUtil.proteger(request, response, SessionConstants.ROLE_ADMINISTRATEUR)) return;
        String path = request.getPathInfo();
        if (path == null || "/".equals(path) || "/dashboard".equals(path)) {
            request.setAttribute("utilisateurs", adminService.listerUtilisateurs());
            request.setAttribute("universites", adminService.listerUniversites());
            WebUtil.afficherFlash(request);
            request.setAttribute("pageTitle", "Administration");
            request.getRequestDispatcher("/WEB-INF/jsp/admin/dashboard.jsp").forward(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!WebUtil.proteger(request, response, SessionConstants.ROLE_ADMINISTRATEUR)) return;
        String path = request.getPathInfo();
        try {
            if ("/responsables/creer".equals(path)) {
                adminService.creerResponsable(new Responsable(request.getParameter("nom"),
                        request.getParameter("email"), request.getParameter("motDePasse")));
                WebUtil.flash(request, "success", "Le compte responsable a été créé.");
            } else if ("/universites/creer".equals(path)) {
                adminService.creerUniversite(new UniversitePartenaire(request.getParameter("nom"),
                        request.getParameter("email"), request.getParameter("motDePasse")));
                WebUtil.flash(request, "success", "L'université partenaire a été créée.");
            } else if ("/comptes/activation".equals(path)) {
                Long id = Long.valueOf(request.getParameter("id"));
                String valeurActif = request.getParameter("actif");
                if (!"true".equals(valeurActif) && !"false".equals(valeurActif))
                    throw new IllegalArgumentException("Valeur d'activation invalide.");
                boolean actif = Boolean.parseBoolean(valeurActif);
                if (!actif && WebUtil.utilisateur(request).getId().equals(id))
                    throw new IllegalArgumentException("Vous ne pouvez pas désactiver votre propre compte.");
                adminService.changerActivation(id, actif);
                WebUtil.flash(request, "success", actif ? "Le compte a été activé." : "Le compte a été désactivé.");
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND); return;
            }
        } catch (IllegalArgumentException e) {
            WebUtil.flash(request, "error", e.getMessage());
        } catch (RuntimeException e) {
            getServletContext().log("Erreur pendant une opération d'administration", e);
            WebUtil.flash(request, "error", "Une erreur est survenue. Vérifiez les informations saisies.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/dashboard");
    }
}
