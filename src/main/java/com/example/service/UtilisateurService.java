package com.example.service;

import com.example.dao.UtilisateurDao;
import com.example.dao.UtilisateurDaoImpl;
import com.example.model.Etudiant;
import com.example.model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;


public class UtilisateurService {

    public static final String REGLE_MOT_DE_PASSE =
            "Le mot de passe doit contenir au moins 8 caractères, un chiffre et un symbole";

    private UtilisateurDao dao = new UtilisateurDaoImpl();



    public Etudiant inscrire(Etudiant etudiant) {

        if (etudiant.getNom() == null || etudiant.getNom().trim().isEmpty()  //trim() : eliminer les espaces
                || etudiant.getEmail() == null || etudiant.getEmail().trim().isEmpty()
                || etudiant.getMotDePasse() == null || etudiant.getMotDePasse().trim().isEmpty()) {
            throw new IllegalArgumentException("Tous les champs sont obligatoires");
        }

        String mdp = etudiant.getMotDePasse();
        if (mdp.length() < 8
                || !mdp.matches(".*[0-9].*")
                || !mdp.matches(".*[^A-Za-z0-9].*")) {
            throw new IllegalArgumentException(REGLE_MOT_DE_PASSE);
        }

        Utilisateur existant = dao.findByEmail(etudiant.getEmail()); // essaye de recupérer l'email de la BD s'il existe = existant different de null
        if (existant != null) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        String hash = BCrypt.hashpw(etudiant.getMotDePasse(), BCrypt.gensalt()); // faire le hash pour le mot de passe pour stocker le (orienté sécurité)
        etudiant.setMotDePasse(hash);

        return (Etudiant) dao.save(etudiant);
    }

    public Utilisateur authentifier(String email, String motDePasse) {

        Utilisateur user = dao.findByEmail(email);

        if (user == null) { return null; } //user existe ?
        if (!BCrypt.checkpw(motDePasse, user.getMotDePasse())) { return null; } //comparer le mot de passe si l'user exsite
        if (!user.isActif()) { return null; } // si le compte de user est désactivé
        return user ;
    }
}
