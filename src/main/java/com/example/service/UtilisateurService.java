package com.example.service;

import com.example.dao.UtilisateurDao;
import com.example.dao.UtilisateurDaoImpl;
import com.example.model.Etudiant;
import com.example.model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

/**
 * PROPRIÉTAIRE : Personne A.
 * Les signatures ci-dessous sont le CONTRAT : ne pas les changer sans prévenir l'autre.
 */
public class UtilisateurService {

    private UtilisateurDao dao = new UtilisateurDaoImpl();



    /**
     * Crée un compte étudiant : refuse un email déjà utilisé, hache le mot de passe (BCrypt).
     * @throws IllegalArgumentException si l'email existe déjà ou si un champ est vide
     */
    public Etudiant inscrire(Etudiant etudiant) {

        if (etudiant.getNom() == null || etudiant.getNom().trim().isEmpty()
                || etudiant.getEmail() == null || etudiant.getEmail().trim().isEmpty()
                || etudiant.getMotDePasse() == null || etudiant.getMotDePasse().trim().isEmpty()) {
            throw new IllegalArgumentException("Tous les champs sont obligatoires");
        }

        Utilisateur existant = dao.findByEmail(etudiant.getEmail());
        if (existant != null) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        String hash = BCrypt.hashpw(etudiant.getMotDePasse(), BCrypt.gensalt());
        etudiant.setMotDePasse(hash);

        return (Etudiant) dao.save(etudiant);
    }

    /**
     * Vérifie email + mot de passe.
     * @return l'utilisateur si les identifiants sont corrects et le compte actif, sinon null
     */
    public Utilisateur authentifier(String email, String motDePasse) {

        Utilisateur user = dao.findByEmail(email);

        if (user == null) { return null; }
        if (!BCrypt.checkpw(motDePasse, user.getMotDePasse())) { return null; }
        if (!user.isActif()) { return null; }
        return user ;
    }
}
