package com.example.web;

import com.example.model.Etudiant;
import com.example.model.Utilisateur;
import com.example.service.UtilisateurService;
import com.example.util.SessionConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

@WebServlet({"/login", "/register", "/logout"})
public class AuthController extends HttpServlet {

    /** Page d'arrivée après connexion, selon le rôle. Un nouveau rôle = une ligne de plus ici. */
    private static final Map<String, String> ACCUEIL_PAR_ROLE = Map.of(
            SessionConstants.ROLE_ETUDIANT, "/etudiant/offres",
            SessionConstants.ROLE_RESPONSABLE, "/responsable/dashboard",
            SessionConstants.ROLE_ADMINISTRATEUR, "/admin/dashboard",
            SessionConstants.ROLE_UNIVERSITE, "/universite/dashboard");

    private UtilisateurService service = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if (path.equals("/login")) {
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        } else if (path.equals("/register")) {
            afficherInscription(request, response);
        } else if (path.equals("/logout")) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/index.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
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

                // Chaque type d'utilisateur connaît son rôle : plus de chaîne de instanceof
                String role = user.getRole();
                session.setAttribute(SessionConstants.ROLE, role);

                String cible = ACCUEIL_PAR_ROLE.getOrDefault(role, "/index.jsp");
                response.sendRedirect(request.getContextPath() + cible);
            }

        } else if (path.equals("/register")) {
            String nom = request.getParameter("nom");
            String email = request.getParameter("email");
            String motDePasse = request.getParameter("motDePasse");

            try {
                service.inscrire(new Etudiant(nom, email, motDePasse));
                response.sendRedirect(request.getContextPath() + "/login");
            } catch (IllegalArgumentException e) {
                request.setAttribute("erreur", e.getMessage());
                afficherInscription(request, response);
            }
        }
    }

    /** Affiche le formulaire d'inscription avec la règle du mot de passe (une seule source : le service). */
    private void afficherInscription(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("regleMotDePasse", UtilisateurService.REGLE_MOT_DE_PASSE);
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }
}
