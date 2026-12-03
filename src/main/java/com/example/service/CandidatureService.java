package com.example.service;

import com.example.dao.CandidatureDao;
import com.example.dao.CandidatureDaoImpl;
import com.example.dao.UtilisateurDao;
import com.example.dao.UtilisateurDaoImpl;
import com.example.model.Candidature;
import com.example.model.Document;
import com.example.model.Responsable;
import com.example.model.Utilisateur;
import com.example.util.StatutConstants;
import java.util.List;

/**
 * PROPRIÉTAIRE : Personne A.
 * Les signatures ci-dessous sont le CONTRAT : ne pas les changer sans prévenir l'autre.
 * B appelle listerParOffre et changerStatut depuis l'espace responsable.
 */
public class CandidatureService {

    private CandidatureDao dao = new CandidatureDaoImpl();
    private UtilisateurDao utilisateurDao = new UtilisateurDaoImpl();

    /**
     * Dépose une candidature (statut EN_ATTENTE, date = aujourd'hui) avec ses documents.
     * Règles : offre OUVERTE, date limite non dépassée, pas déjà postulé.
     * @throws IllegalStateException si une règle n'est pas respectée
     */
    public Candidature deposer(Long etudiantId, Long offreId, List<Document> documents) {
        throw new UnsupportedOperationException("À implémenter par A");
    }

    /** Candidatures d'un étudiant, avec leurs documents. */
    public List<Candidature> listerParEtudiant(Long etudiantId) {
        throw new UnsupportedOperationException("À implémenter par A");
    }

    /** Candidatures reçues pour une offre, avec leurs documents. */
    public List<Candidature> listerParOffre(Long offreId) {
        return dao.findByOffreId(offreId);
    }

    /**
     * Change le statut (StatutConstants.ACCEPTEE ou REFUSEE) et enregistre le responsable validateur.
     */
    public Candidature changerStatut(Long candidatureId, String statut, Long responsableId) {

        // 1. statut autorisé ?
        if (!StatutConstants.ACCEPTEE.equals(statut) && !StatutConstants.REFUSEE.equals(statut)) {
            throw new IllegalArgumentException("Statut invalide");
        }

        // 2. la candidature existe-t-elle ?
        Candidature c = dao.findById(candidatureId);
        if (c == null) {
            throw new IllegalArgumentException("Candidature introuvable");
        }

        // 3. le responsable existe-t-il, et en est-ce bien un ?
        Utilisateur u = utilisateurDao.findById(responsableId);
        if (!(u instanceof Responsable)) {
            throw new IllegalArgumentException("Responsable introuvable");
        }

        // 4 et 5. écrire et enregistrer
        c.setStatut(statut);
        c.setResponsableValidateur((Responsable) u);
        return dao.update(c);
    }
}