package com.example.web;

import com.example.dao.OffreDao;
import com.example.dao.OffreDaoImpl;
import com.example.model.Candidature;
import com.example.model.Offre;
import com.example.model.Responsable;
import com.example.model.UniversitePartenaire;
import com.example.model.Utilisateur;
import com.example.service.AdminService;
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
import java.util.List;

@WebServlet("/responsable/*")
public class OffreController extends HttpServlet {
    private final OffreService offreService = new OffreService();
    private final AdminService adminService = new AdminService();
    private final OffreDao offreDao = new OffreDaoImpl();
    private final CandidatureService candidatureService = new CandidatureService();

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!WebUtil.proteger(request, response, SessionConstants.ROLE_RESPONSABLE)) return;
        String path = request.getPathInfo();
        if (path == null || "/".equals(path) || "/dashboard".equals(path)) {
            afficherTableau(request, response);
        } else if ("/offres/nouvelle".equals(path) || "/offres/modifier".equals(path)) {
            preparerFormulaire(request, response, "/offres/modifier".equals(path));
        } else if ("/offres/candidatures".equals(path)) {
            afficherCandidatures(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!WebUtil.proteger(request, response, SessionConstants.ROLE_RESPONSABLE)) return;
        Responsable responsable = (Responsable) WebUtil.utilisateur(request);
        String path = request.getPathInfo();
        try {
            if ("/offres/enregistrer".equals(path)) {
                Offre offre = lireOffre(request, responsable);
                String id = request.getParameter("id");
                if (id == null || id.isBlank()) offreService.creer(offre);
                else { offre.setId(Long.valueOf(id)); verifierProprietaire(offre.getId(), responsable); offreService.modifier(offre); }
                WebUtil.flash(request, "success", "L'offre a été enregistrée.");
            } else if ("/offres/fermer".equals(path)) {
                Long id = Long.valueOf(request.getParameter("id"));
                verifierProprietaire(id, responsable);
                offreService.fermer(id);
                WebUtil.flash(request, "success", "L'offre a été fermée.");
            } else if ("/offres/valider".equals(path)) {
                offreService.valider(Long.valueOf(request.getParameter("id")), responsable.getId());
                WebUtil.flash(request, "success", "L'offre a été validée : elle est maintenant visible des étudiants.");
            } else if ("/offres/rejeter".equals(path)) {
                offreService.rejeter(Long.valueOf(request.getParameter("id")), responsable.getId());
                WebUtil.flash(request, "success", "L'offre a été rejetée.");
            } else if ("/candidatures/statut".equals(path)) {
                String statut = request.getParameter("statut");
                if (!StatutConstants.PRE_ACCEPTEE.equals(statut) && !StatutConstants.REFUSEE.equals(statut))
                    throw new IllegalArgumentException("Statut de candidature invalide.");
                Long candidatureId = Long.valueOf(request.getParameter("id"));
                Long offreId = Long.valueOf(request.getParameter("offreId"));
                verifierProprietaire(offreId, responsable);
                boolean candidatureDeCetteOffre = candidatureService.listerParOffre(offreId).stream()
                        .anyMatch(c -> candidatureId.equals(c.getId()));
                if (!candidatureDeCetteOffre)
                    throw new IllegalArgumentException("Cette candidature ne concerne pas votre offre.");
                candidatureService.changerStatut(candidatureId, statut, responsable.getId());
                WebUtil.flash(request, "success", StatutConstants.PRE_ACCEPTEE.equals(statut)
                        ? "Candidature retenue : elle est transmise à l'université partenaire pour la décision finale."
                        : "Candidature refusée.");
                response.sendRedirect(request.getContextPath() + "/responsable/offres/candidatures?id="
                        + offreId);
                return;
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND); return;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            WebUtil.flash(request, "error", e.getMessage());
        } catch (UnsupportedOperationException e) {
            WebUtil.flash(request, "error", "Le service candidature de la personne A doit être livré avant cette action.");
        } catch (RuntimeException e) {
            getServletContext().log("Erreur pendant le traitement d'une offre", e);
            WebUtil.flash(request, "error", "Une erreur est survenue. Vérifiez les informations saisies.");
        }
        response.sendRedirect(request.getContextPath() + "/responsable/dashboard");
    }

    private void afficherTableau(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Responsable responsable = (Responsable) WebUtil.utilisateur(request);
        request.setAttribute("offres", offreDao.findByResponsableId(responsable.getId()));
        request.setAttribute("offresEnValidation", offreService.listerEnValidation());
        WebUtil.afficherFlash(request);
        request.setAttribute("pageTitle", "Espace responsable");
        request.getRequestDispatcher("/WEB-INF/jsp/responsable/dashboard.jsp").forward(request, response);
    }

    private void preparerFormulaire(HttpServletRequest request, HttpServletResponse response, boolean edition)
            throws ServletException, IOException {
        Responsable responsable = (Responsable) WebUtil.utilisateur(request);
        Offre offre = null;
        if (edition) {
            try { offre = trouverOffreResponsable(request.getParameter("id"), responsable); }
            catch (IllegalArgumentException e) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
        }
        List<Utilisateur> universites = adminService.listerUniversites();
        request.setAttribute("offre", offre);
        request.setAttribute("universites", universites);
        WebUtil.afficherFlash(request);
        request.setAttribute("pageTitle", edition ? "Modifier une offre" : "Nouvelle offre");
        request.getRequestDispatcher("/WEB-INF/jsp/responsable/offre-form.jsp").forward(request, response);
    }

    private void afficherCandidatures(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Responsable responsable = (Responsable) WebUtil.utilisateur(request);
        try {
            Offre offre = trouverOffreResponsable(request.getParameter("id"), responsable);
            List<Candidature> candidatures = candidatureService.listerParOffre(offre.getId());
            request.setAttribute("offre", offre);
            request.setAttribute("candidatures", candidatures);
            WebUtil.afficherFlash(request);
            request.setAttribute("pageTitle", "Candidatures reçues");
            request.getRequestDispatcher("/WEB-INF/jsp/responsable/candidatures.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (UnsupportedOperationException e) {
            getServletContext().log("CandidatureService.listerParOffre doit être livré par la personne A.", e);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "La consultation des candidatures sera disponible après livraison du service correspondant.");
        }
    }

    private Offre lireOffre(HttpServletRequest request, Responsable responsable) {
        String titre = request.getParameter("titre");
        String description = request.getParameter("description");
        String date = request.getParameter("dateLimite");
        String universiteId = request.getParameter("universiteId");
        if (universiteId == null || universiteId.isBlank())
            throw new IllegalArgumentException("Sélectionnez une université partenaire.");
        Offre offre = new Offre();
        offre.setTitre(titre);
        offre.setDescription(description);
        offre.setDateLimite(date == null || date.isBlank() ? null : LocalDate.parse(date));
        offre.setResponsable(responsable);
        offre.setUniversite(new UniversitePartenaire());
        offre.getUniversite().setId(Long.valueOf(universiteId));
        return offre;
    }

    private Offre trouverOffreResponsable(String id, Responsable responsable) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Offre absente.");
        Offre offre = offreService.trouverParId(Long.valueOf(id));
        if (offre == null || offre.getResponsable() == null
                || !responsable.getId().equals(offre.getResponsable().getId()))
            throw new IllegalArgumentException("Offre introuvable.");
        return offre;
    }

    private void verifierProprietaire(Long id, Responsable responsable) {
        trouverOffreResponsable(String.valueOf(id), responsable);
    }
}
