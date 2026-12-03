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
            throw new IllegalStateException("Cette offre est fermée");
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

    public Candidature changerStatut(Long candidatureId, String statut, Long responsableId) {
        if (!StatutConstants.ACCEPTEE.equals(statut) && !StatutConstants.REFUSEE.equals(statut)) {
            throw new IllegalArgumentException("Statut invalide");
        }
        Candidature c = dao.findById(candidatureId);
        if (c == null) {
            throw new IllegalArgumentException("Candidature introuvable");
        }
        Utilisateur u = utilisateurDao.findById(responsableId);
        if (!(u instanceof Responsable)) {
            throw new IllegalArgumentException("Responsable introuvable");
        }
        c.setStatut(statut);
        c.setResponsableValidateur((Responsable) u);
        return dao.update(c);
    }
}