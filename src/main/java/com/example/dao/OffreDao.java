package com.example.dao;

import com.example.model.Offre;
import java.util.List;

public interface OffreDao extends GenericDao<Offre> {

    List<Offre> findByStatut(String statut);


    List<Offre> searchByTitre(String motCle);


    List<Offre> findByResponsableId(Long responsableId);


    List<Offre> findByUniversiteId(Long universiteId);
}
