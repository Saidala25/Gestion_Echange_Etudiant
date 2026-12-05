
package com.example.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import com.example.util.SessionConstants;

@Entity
@DiscriminatorValue("ADMINISTRATEUR")
public class Administrateur extends Utilisateur {

    public Administrateur() {
        super();
    }

    public Administrateur(String nom, String email, String motDePasse) {
        super(nom, email, motDePasse);
    }

    @Override
    public String getRole() {
        return SessionConstants.ROLE_ADMINISTRATEUR;
    }
}
