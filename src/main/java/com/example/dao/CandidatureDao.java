package com.example.dao;

import com.example.model.Candidature;
import java.util.Collection;
import java.util.List;

public interface CandidatureDao extends GenericDao<Candidature> {


    List<Candidature> findByEtudiantId(Long etudiantId);


    List<Candidature> findByOffreId(Long offreId);


    List<Candidature> findByUniversiteIdAndStatuts(Long universiteId, Collection<String> statuts);


    boolean existsByEtudiantAndOffre(Long etudiantId, Long offreId);
}
