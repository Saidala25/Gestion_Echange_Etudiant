package com.example.web;

import com.example.model.Offre;
import com.example.service.OffreService;
import com.example.util.StatutConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Consultation des offres par l'étudiant : seules les offres validées (OUVERTE) sont visibles. */
@WebServlet({"/etudiant/offres", "/etudiant/offres/detail"})
public class EtudiantOffreController extends HttpServlet {

    private OffreService offreService = new OffreService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String ctx = request.getContextPath();

        if (path.equals("/etudiant/offres")) {
            request.setAttribute("offres", offreService.listerOuvertes());
            WebUtil.afficherFlash(request);
            request.getRequestDispatcher("/WEB-INF/views/etudiant/offres.jsp")
                    .forward(request, response);

        } else if (path.equals("/etudiant/offres/detail")) {
            Long id;
            try {
                id = Long.valueOf(request.getParameter("id"));
            } catch (NumberFormatException e) {
                response.sendRedirect(ctx + "/etudiant/offres");
                return;
            }

            Offre offre = offreService.trouverParId(id);
            if (offre == null || !StatutConstants.OUVERTE.equals(offre.getStatut())) {
                WebUtil.flash(request, "error", "Cette offre n'est pas disponible.");
                response.sendRedirect(ctx + "/etudiant/offres");
                return;
            }

            request.setAttribute("offre", offre);
            request.getRequestDispatcher("/WEB-INF/views/etudiant/offre-detail.jsp")
                    .forward(request, response);
        }
    }
}
