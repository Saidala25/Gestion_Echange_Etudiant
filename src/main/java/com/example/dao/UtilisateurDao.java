package com.example.dao;

import com.example.model.Utilisateur;
import java.util.List;

public interface UtilisateurDao extends GenericDao<Utilisateur> {


    Utilisateur findByEmail(String email);


    List<Utilisateur> findByRole(String role);
}
