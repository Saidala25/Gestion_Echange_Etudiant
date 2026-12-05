package com.example.web;

import com.example.model.Candidature;
import com.example.model.Offre;
import com.example.model.Utilisateur;
import com.example.service.CandidatureService;
import com.example.service.OffreService;
import com.example.util.SessionConstants;
import com.example.util.StatutConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Espace de l'université partenaire : proposer ses offres (elles attendent la validation d'un responsable)
 * et prendre la décision finale sur les candidatures retenues par un responsable.
 */
@WebServlet("/universite/*")
public class UniversiteController extends HttpServlet {

    private final OffreService offreService = new OffreService();
    private final CandidatureService candidatureService = new CandidatureService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!WebUtil.proteger(request, response, SessionConstants.ROLE_UNIVERSITE)) return;
        String path = request.getPathInfo();
        if (path == null || "/".equals(path) || "/dashboard".equals(path)) {
            afficherTableau(request, response);
        } else if ("/offres/nouvelle".equals(path) || "/offres/modifier".equals(path)) {
            afficherFormulaire(request, response, "/offres/modifier".equals(path));
        } else if ("/candidatures".equals(path)) {
            afficherCandidatures(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!WebUtil.proteger(request, response, SessionConstants.ROLE_UNIVERSITE)) return;
        Utilisateur universite = WebUtil.utilisateur(request);
        String path = request.getPathInfo();
        String retour = "/universite/dashboard";
        try {
            if ("/offres/enregistrer".equals(path)) {
                Offre offre = lireOffre(request);
                String id = request.getParameter("id");
                if (id == null || id.isBlank()) {
                    offreService.proposer(offre, universite.getId());
                    WebUtil.flash(request, "success",
                            "L'offre a été proposée. Elle sera visible des étudiants après validation par un responsable.");
                } else {
                    offre.setId(Long.valueOf(id));
                    offreService.modifierProposition(offre, universite.getId());
                    WebUtil.flash(request, "success",
                            "L'offre a été modifiée et renvoyée en validation.");
                }
            } else if ("/offres/fermer".equals(path)) {
                offreService.fermerParUniversite(Long.valueOf(request.getParameter("id")), universite.getId());
                WebUtil.flash(request, "success", "L'offre a été fermée.");
            } else if ("/candidatures/decision".equals(path)) {
                retour = "/universite/candidatures";
                String statut = request.getParameter("statut");
                candidatureService.decisionFinale(Long.valueOf(request.getParameter("id")), statut, universite.getId());
                WebUtil.flash(request, "success", StatutConstants.ACCEPTEE.equals(statut)
                        ? "Candidature acceptée : l'étudiant en est informé."
                        : "Candidature refusée : l'étudiant en est informé.");
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            WebUtil.flash(request, "error", e.getMessage());
        } catch (RuntimeException e) {
            getServletContext().log("Erreur pendant le traitement d'une offre d'université", e);
            WebUtil.flash(request, "error", "Une erreur est survenue. Vérifiez les informations saisies.");
        }
        response.sendRedirect(request.getContextPath() + retour);
    }

    private void afficherTableau(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Utilisateur universite = WebUtil.utilisateur(request);
        request.setAttribute("offres", offreService.listerParUniversite(universite.getId()));
        request.setAttribute("nbADecider", candidatureService
                .listerPourUniversite(universite.getId(), List.of(StatutConstants.PRE_ACCEPTEE)).size());
        WebUtil.afficherFlash(request);
        request.setAttribute("pageTitle", "Espace université");
        request.getRequestDispatcher("/WEB-INF/jsp/universite/dashboard.jsp").forward(request, response);
    }

    /** Candidatures retenues par un responsable (à décider), puis celles déjà acceptées par l'université. */
    private void afficherCandidatures(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Utilisateur universite = WebUtil.utilisateur(request);
        List<Candidature> aDecider = candidatureService
                .listerPourUniversite(universite.getId(), List.of(StatutConstants.PRE_ACCEPTEE));
        List<Candidature> acceptees = candidatureService
                .listerPourUniversite(universite.getId(), List.of(StatutConstants.ACCEPTEE));
        request.setAttribute("aDecider", aDecider);
        request.setAttribute("acceptees", acceptees);
        WebUtil.afficherFlash(request);
        request.setAttribute("pageTitle", "Candidatures retenues");
        request.getRequestDispatcher("/WEB-INF/jsp/universite/candidatures.jsp").forward(request, response);
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response, boolean edition)
            throws ServletException, IOException {
        Utilisateur universite = WebUtil.utilisateur(request);
        Offre offre = null;
        if (edition) {
            try {
                offre = trouverOffreUniversite(request.getParameter("id"), universite);
            } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (!StatutConstants.EN_VALIDATION.equals(offre.getStatut())
                    && !StatutConstants.REJETEE.equals(offre.getStatut())) {
                WebUtil.flash(request, "error", "Une offre déjà validée ne peut plus être modifiée.");
                response.sendRedirect(request.getContextPath() + "/universite/dashboard");
                return;
            }
        }
        request.setAttribute("offre", offre);
        WebUtil.afficherFlash(request);
        request.setAttribute("pageTitle", edition ? "Modifier une offre" : "Proposer une offre");
        request.getRequestDispatcher("/WEB-INF/jsp/universite/offre-form.jsp").forward(request, response);
    }

    private Offre lireOffre(HttpServletRequest request) {
        String date = request.getParameter("dateLimite");
        Offre offre = new Offre();
        offre.setTitre(request.getParameter("titre"));
        offre.setDescription(request.getParameter("description"));
        try {
            offre.setDateLimite(date == null || date.isBlank() ? null : LocalDate.parse(date));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La date limite est invalide.");
        }
        return offre;
    }

    /** L'offre demandée, à condition qu'elle appartienne bien à cette université. */
    private Offre trouverOffreUniversite(String id, Utilisateur universite) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Offre absente.");
        Offre offre = offreService.trouverParId(Long.valueOf(id));
        if (offre == null || offre.getUniversite() == null
                || !universite.getId().equals(offre.getUniversite().getId()))
            throw new IllegalArgumentException("Offre introuvable.");
        return offre;
    }
}
