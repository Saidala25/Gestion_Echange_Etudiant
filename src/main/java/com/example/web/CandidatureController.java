package com.example.web;

import com.example.model.Document;
import com.example.model.Offre;
import com.example.model.Utilisateur;
import com.example.service.CandidatureService;
import com.example.service.OffreService;
import com.example.util.SessionConstants;
import com.example.util.StatutConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@WebServlet({"/etudiant/candidatures", "/etudiant/candidatures/nouvelle"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 15 * 1024 * 1024)
public class CandidatureController extends HttpServlet {

    // Dossier de stockage des fichiers : hors du projet, donc jamais envoyé sur GitHub
    private static final Path DOSSIER_UPLOADS =
            Paths.get(System.getProperty("user.home"), "gestion-echange-uploads");
    private static final Set<String> EXTENSIONS = Set.of("pdf", "png", "jpg", "jpeg", "doc", "docx");

    private CandidatureService candidatureService = new CandidatureService();
    private OffreService offreService = new OffreService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String ctx = request.getContextPath();
        Utilisateur etudiant = (Utilisateur) request.getSession().getAttribute(SessionConstants.UTILISATEUR);

        if (path.equals("/etudiant/candidatures")) {
            request.setAttribute("candidatures", candidatureService.listerParEtudiant(etudiant.getId()));
            WebUtil.afficherFlash(request);
            request.getRequestDispatcher("/WEB-INF/views/etudiant/mes-candidatures.jsp")
                    .forward(request, response);

        } else if (path.equals("/etudiant/candidatures/nouvelle")) {
            Offre offre = chargerOffre(request);
            if (offre == null || !StatutConstants.OUVERTE.equals(offre.getStatut())) {
                WebUtil.flash(request, "error", "Cette offre n'est pas ouverte aux candidatures.");
                response.sendRedirect(ctx + "/etudiant/offres");
                return;
            }
            request.setAttribute("offre", offre);
            WebUtil.afficherFlash(request);
            request.getRequestDispatcher("/WEB-INF/views/etudiant/candidature-form.jsp")
                    .forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String ctx = request.getContextPath();
        Utilisateur etudiant = (Utilisateur) request.getSession().getAttribute(SessionConstants.UTILISATEUR);

        Offre offre = chargerOffre(request);
        if (offre == null) {
            response.sendRedirect(ctx + "/etudiant/offres");
            return;
        }
        String retour = ctx + "/etudiant/candidatures/nouvelle?offreId=" + offre.getId();

        List<Path> fichiers = new ArrayList<>();   // pour les effacer si la candidature est refusée
        try {
            List<Document> documents = enregistrerFichiers(request, fichiers);
            candidatureService.deposer(etudiant.getId(), offre.getId(), documents);
            WebUtil.flash(request, "success", "Votre candidature a été enregistrée.");
            response.sendRedirect(ctx + "/etudiant/candidatures");

        } catch (IllegalArgumentException | IllegalStateException e) {
            supprimer(fichiers);
            WebUtil.flash(request, "error", e.getMessage());
            response.sendRedirect(retour);

        } catch (IOException | ServletException e) {
            supprimer(fichiers);
            WebUtil.flash(request, "error", "Erreur pendant l'envoi des fichiers.");
            response.sendRedirect(retour);
        }
    }

    /** Lit ?offreId=... et renvoie l'offre, ou null si absente ou invalide. */
    private Offre chargerOffre(HttpServletRequest request) {
        try {
            return offreService.trouverParId(Long.valueOf(request.getParameter("offreId")));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Enregistre chaque fichier du champ "documents" sur le disque et renvoie les Document à sauvegarder. */
    private List<Document> enregistrerFichiers(HttpServletRequest request, List<Path> fichiers)
            throws IOException, ServletException {

        Collection<Part> parts;
        try {
            parts = request.getParts();
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException("Fichier trop volumineux (5 Mo maximum par fichier, 15 Mo au total).");
        }

        Files.createDirectories(DOSSIER_UPLOADS);
        List<Document> documents = new ArrayList<>();

        for (Part part : parts) {
            if (!part.getName().equals("documents") || part.getSize() == 0) {
                continue;
            }
            String nomOriginal = Paths.get(part.getSubmittedFileName()).getFileName().toString();
            String ext = extension(nomOriginal);
            if (!EXTENSIONS.contains(ext)) {
                throw new IllegalArgumentException(
                        "Type de fichier non autorisé : " + nomOriginal + " (PDF, images ou Word seulement).");
            }

            // Nom aléatoire : jamais le nom envoyé par l'utilisateur
            Path destination = DOSSIER_UPLOADS.resolve(UUID.randomUUID() + "." + ext);
            try (InputStream in = part.getInputStream()) {
                Files.copy(in, destination);
            }
            fichiers.add(destination);
            documents.add(new Document(nomOriginal, destination.toString(), ext));
        }
        return documents;
    }

    private String extension(String nom) {
        int i = nom.lastIndexOf('.');
        return i < 0 ? "" : nom.substring(i + 1).toLowerCase();
    }

    private void supprimer(List<Path> fichiers) {
        for (Path p : fichiers) {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
            }
        }
    }
}