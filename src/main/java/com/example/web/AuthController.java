package com.example.web;

import com.example.model.Administrateur;
import com.example.model.Responsable;
import com.example.model.Etudiant;
import com.example.service.UtilisateurService;
import com.example.model.Utilisateur;
import com.example.util.SessionConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;


@WebServlet({"/login", "/register", "/logout"})
public class AuthController extends HttpServlet {

    private UtilisateurService service = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if (path.equals("/login")) {
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        } else if (path.equals("/register")) {
            request.setAttribute("regleMotDePasse", UtilisateurService.REGLE_MOT_DE_PASSE);
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        } else if (path.equals("/logout")) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + "/index.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if (path.equals("/login")) {
            String email = request.getParameter("email");
            String motDePasse = request.getParameter("motDePasse");

            Utilisateur user = service.authentifier(email, motDePasse);

            if (user == null) {
                request.setAttribute("erreur", "Email ou mot de passe incorrect");
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            } else {
                HttpSession session = request.getSession();
                session.setAttribute(SessionConstants.UTILISATEUR, user);

                if (user instanceof Etudiant) {
                    session.setAttribute(SessionConstants.ROLE, SessionConstants.ROLE_ETUDIANT);
                } else if (user instanceof Responsable) {
                    session.setAttribute(SessionConstants.ROLE, SessionConstants.ROLE_RESPONSABLE);
                } else if (user instanceof Administrateur) {
                    session.setAttribute(SessionConstants.ROLE, SessionConstants.ROLE_ADMINISTRATEUR);
                }

                String role = (String) session.getAttribute(SessionConstants.ROLE);
                String cible;
                if (SessionConstants.ROLE_ETUDIANT.equals(role)) {
                    cible = "/etudiant/offres";
                } else if (SessionConstants.ROLE_RESPONSABLE.equals(role)) {
                    cible = "/responsable/dashboard";
                } else if (SessionConstants.ROLE_ADMINISTRATEUR.equals(role)) {
                    cible = "/admin/dashboard";
                } else {
                    cible = "/index.jsp";
                }
                response.sendRedirect(request.getContextPath() + cible);
            }
        // Logic de registre commence ici
        } else if (path.equals("/register")) {
            String nom = request.getParameter("nom");
            String email = request.getParameter("email");
            String motDePasse = request.getParameter("motDePasse");

            try {
                service.inscrire(new Etudiant(nom, email, motDePasse));
                response.sendRedirect(request.getContextPath() + "/login");
            } catch (IllegalArgumentException e) {
                request.setAttribute("erreur", e.getMessage());
                request.setAttribute("regleMotDePasse", UtilisateurService.REGLE_MOT_DE_PASSE);
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            }
        }
    }
}
