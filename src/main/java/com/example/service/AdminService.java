package com.example.service;

import com.example.dao.GenericDao;
import com.example.dao.GenericDaoImpl;
import com.example.dao.UtilisateurDao;
import com.example.dao.UtilisateurDaoImpl;
import com.example.model.Responsable;
import com.example.model.UniversitePartenaire;
import com.example.model.Utilisateur;
import com.example.util.SessionConstants;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

/** Gestion des comptes et des universités par l'administrateur. */
public class AdminService {
    private final UtilisateurDao utilisateurDao;
    private final GenericDao<UniversitePartenaire> universiteDao;

    public AdminService() {
        this(new UtilisateurDaoImpl(), new GenericDaoImpl<UniversitePartenaire>(UniversitePartenaire.class) {});
    }

    AdminService(UtilisateurDao utilisateurDao, GenericDao<UniversitePartenaire> universiteDao) {
        this.utilisateurDao = utilisateurDao;
        this.universiteDao = universiteDao;
    }

    public List<Utilisateur> listerUtilisateurs() {
        return utilisateurDao.findAll();
    }

    public Responsable creerResponsable(Responsable responsable) {
        if (responsable == null || vide(responsable.getNom()) || vide(responsable.getEmail())
                || vide(responsable.getMotDePasse()))
            throw new IllegalArgumentException("Le nom, l'email et le mot de passe sont obligatoires.");
        if (responsable.getMotDePasse().length() < 8)
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 8 caractères.");
        String email = responsable.getEmail().trim().toLowerCase();
        if (utilisateurDao.findByEmail(email) != null)
            throw new IllegalArgumentException("Cette adresse email est déjà utilisée.");
        responsable.setId(null);
        responsable.setNom(responsable.getNom().trim());
        responsable.setEmail(email);
        responsable.setMotDePasse(BCrypt.hashpw(responsable.getMotDePasse(), BCrypt.gensalt()));
        responsable.setActif(true);
        return (Responsable) utilisateurDao.save(responsable);
    }

    public void changerActivation(Long utilisateurId, boolean actif) {
        if (utilisateurId == null) throw new IllegalArgumentException("L'identifiant du compte est obligatoire.");
        Utilisateur utilisateur = utilisateurDao.findById(utilisateurId);
        if (utilisateur == null) throw new IllegalArgumentException("Ce compte n'existe pas.");
        utilisateur.setActif(actif);
        utilisateurDao.update(utilisateur);
    }

    public List<Utilisateur> listerUniversites() {
        return utilisateurDao.findByRole(SessionConstants.ROLE_UNIVERSITE);
    }

    public UniversitePartenaire creerUniversite(UniversitePartenaire universite) {
        if (universite == null || vide(universite.getNom()) || vide(universite.getEmail())
                || vide(universite.getMotDePasse()))
            throw new IllegalArgumentException("Le nom, l'email et le mot de passe sont obligatoires.");
        if (universite.getMotDePasse().length() < 8)
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 8 caractères.");
        String email = universite.getEmail().trim().toLowerCase();
        if (utilisateurDao.findByEmail(email) != null)
            throw new IllegalArgumentException("Cette adresse email est déjà utilisée.");
        universite.setId(null);
        universite.setNom(universite.getNom().trim());
        universite.setEmail(email);
        universite.setMotDePasse(BCrypt.hashpw(universite.getMotDePasse(), BCrypt.gensalt()));
        universite.setActif(true);
        return (UniversitePartenaire) utilisateurDao.save(universite);
    }

    private boolean vide(String valeur) { return valeur == null || valeur.isBlank(); }
}
