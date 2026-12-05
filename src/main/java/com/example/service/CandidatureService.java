package com.example.service;

import com.example.dao.CandidatureDao;
import com.example.dao.CandidatureDaoImpl;
import com.example.dao.OffreDao;
import com.example.dao.OffreDaoImpl;
import com.example.dao.UtilisateurDao;
import com.example.dao.UtilisateurDaoImpl;
import com.example.model.Candidature;
import com.example.model.Document;
import com.example.model.Etudiant;
import com.example.model.Offre;
import com.example.model.Responsable;
import com.example.model.Utilisateur;
import com.example.util.StatutConstants;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CandidatureService {

    private CandidatureDao dao = new CandidatureDaoImpl();
    private UtilisateurDao utilisateurDao = new UtilisateurDaoImpl();
    private OffreDao offreDao = new OffreDaoImpl();

    public Candidature deposer(Long etudiantId, Long offreId, List<Document> documents) {

        Utilisateur u = utilisateurDao.findById(etudiantId);
        if (!(u instanceof Etudiant)) {
            throw new IllegalArgumentException("Étudiant introuvable");
        }

        Offre offre = offreDao.findById(offreId);
        if (offre == null) {
            throw new IllegalArgumentException("Offre introuvable");
        }

        if (!StatutConstants.OUVERTE.equals(offre.getStatut())) {
            throw new IllegalStateException("Cette offre n'est pas ouverte aux candidatures");
        }
        if (offre.getDateLimite() != null && offre.getDateLimite().isBefore(LocalDate.now())) {
            throw new IllegalStateException("La date limite de cette offre est dépassée");
        }
        if (dao.existsByEtudiantAndOffre(etudiantId, offreId)) {
            throw new IllegalStateException("Vous avez déjà postulé à cette offre");
        }
        if (documents == null || documents.isEmpty()) {
            throw new IllegalArgumentException("Joignez au moins un document");
        }

        Candidature c = new Candidature(LocalDate.now(), StatutConstants.EN_ATTENTE);
        c.setEtudiant((Etudiant) u);
        c.setOffre(offre);
        for (Document d : documents) {
            d.setCandidature(c);
        }
        c.setDocuments(new ArrayList<>(documents));
        return dao.save(c);
    }

    public List<Candidature> listerParEtudiant(Long etudiantId) {
        return dao.findByEtudiantId(etudiantId);
    }

    public List<Candidature> listerParOffre(Long offreId) {
        return dao.findByOffreId(offreId);
    }

    /** Candidatures d'une université (via ses offres) qui ont l'un des statuts demandés. */
    public List<Candidature> listerPourUniversite(Long universiteId, List<String> statuts) {
        return universiteId == null ? List.of() : dao.findByUniversiteIdAndStatuts(universiteId, statuts);
    }

    /**
     * Étape 1 : le responsable étudie une candidature reçue (EN_ATTENTE).
     * Il la retient (PRE_ACCEPTEE, elle passe à l'université) ou la refuse (REFUSEE, définitif).
     */
    public Candidature changerStatut(Long candidatureId, String statut, Long responsableId) {
        if (!StatutConstants.PRE_ACCEPTEE.equals(statut) && !StatutConstants.REFUSEE.equals(statut)) {
            throw new IllegalArgumentException("Statut invalide");
        }
        Candidature c = dao.findById(candidatureId);
        if (c == null) {
            throw new IllegalArgumentException("Candidature introuvable");
        }
        if (!StatutConstants.EN_ATTENTE.equals(c.getStatut())) {
            throw new IllegalStateException("Cette candidature a déjà été traitée par un responsable.");
        }
        Utilisateur u = utilisateurDao.findById(responsableId);
        if (!(u instanceof Responsable)) {
            throw new IllegalArgumentException("Responsable introuvable");
        }
        c.setStatut(statut);
        c.setResponsableValidateur((Responsable) u);
        return dao.update(c);
    }

    /**
     * Étape 2 : l'université partenaire prend la décision finale sur une candidature
     * retenue par un responsable (PRE_ACCEPTEE) pour l'une de SES offres.
     */
    public Candidature decisionFinale(Long candidatureId, String statut, Long universiteId) {
        if (!StatutConstants.ACCEPTEE.equals(statut) && !StatutConstants.REFUSEE.equals(statut)) {
            throw new IllegalArgumentException("Statut invalide");
        }
        Candidature c = candidatureDeLUniversite(candidatureId, universiteId);
        if (!StatutConstants.PRE_ACCEPTEE.equals(c.getStatut())) {
            throw new IllegalStateException("Cette candidature n'est pas en attente de votre décision.");
        }
        c.setStatut(statut);
        return dao.update(c);
    }

    private Candidature candidatureDeLUniversite(Long candidatureId, Long universiteId) {
        Candidature c = candidatureId == null ? null : dao.findById(candidatureId);
        if (c == null || universiteId == null || c.getOffre() == null || c.getOffre().getUniversite() == null
                || !universiteId.equals(c.getOffre().getUniversite().getId())) {
            throw new IllegalArgumentException("Candidature introuvable.");
        }
        return c;
    }
}
