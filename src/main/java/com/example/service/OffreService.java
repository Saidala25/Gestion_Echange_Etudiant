package com.example.service;

import com.example.dao.OffreDao;
import com.example.dao.OffreDaoImpl;
import com.example.dao.GenericDao;
import com.example.dao.GenericDaoImpl;
import com.example.model.Offre;
import com.example.model.Responsable;
import com.example.model.UniversitePartenaire;
import com.example.util.StatutConstants;
import java.time.LocalDate;
import java.util.List;

/** Règles métier de gestion des offres de mobilité. */
public class OffreService {
    private final OffreDao offreDao;
    private final GenericDao<Responsable> responsableDao;
    private final GenericDao<UniversitePartenaire> universiteDao;

    public OffreService() {
        this(new OffreDaoImpl(), new GenericDaoImpl<Responsable>(Responsable.class) {},
                new GenericDaoImpl<UniversitePartenaire>(UniversitePartenaire.class) {});
    }

    OffreService(OffreDao offreDao, GenericDao<Responsable> responsableDao,
                 GenericDao<UniversitePartenaire> universiteDao) {
        this.offreDao = offreDao;
        this.responsableDao = responsableDao;
        this.universiteDao = universiteDao;
    }

    /** Offres ouvertes et non expirées, les plus récentes d'abord. */
    public List<Offre> listerOuvertes() {
        LocalDate aujourdHui = LocalDate.now();
        return offreDao.findByStatut(StatutConstants.OUVERTE).stream()
                .filter(o -> o.getDateLimite() == null || !o.getDateLimite().isBefore(aujourdHui))
                .toList();
    }

    public Offre trouverParId(Long id) {
        return id == null ? null : offreDao.findById(id);
    }

    public Offre creer(Offre offre) {
        valider(offre);
        offre.setId(null);
        offre.setDatePublication(LocalDate.now());
        offre.setStatut(StatutConstants.OUVERTE);
        offre.setResponsable(chargerResponsable(offre.getResponsable()));
        offre.setUniversite(chargerUniversite(offre.getUniversite()));
        return offreDao.save(offre);
    }

    public Offre modifier(Offre offre) {
        valider(offre);
        if (offre.getId() == null) throw new IllegalArgumentException("L'identifiant de l'offre est obligatoire.");
        Offre existante = offreDao.findById(offre.getId());
        if (existante == null) throw new IllegalArgumentException("Cette offre n'existe pas.");
        existante.setTitre(offre.getTitre().trim());
        existante.setDescription(offre.getDescription());
        existante.setDateLimite(offre.getDateLimite());
        existante.setUniversite(chargerUniversite(offre.getUniversite()));
        return offreDao.update(existante);
    }

    public void fermer(Long id) {
        Offre offre = trouverParId(id);
        if (offre == null) throw new IllegalArgumentException("Cette offre n'existe pas.");
        offre.setStatut(StatutConstants.FERMEE);
        offreDao.update(offre);
    }

    private void valider(Offre offre) {
        if (offre == null || offre.getTitre() == null || offre.getTitre().isBlank())
            throw new IllegalArgumentException("Le titre de l'offre est obligatoire.");
        if (offre.getDateLimite() != null && offre.getDateLimite().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("La date limite ne peut pas être dans le passé.");
        if (offre.getResponsable() == null || offre.getResponsable().getId() == null)
            throw new IllegalArgumentException("Un responsable doit être associé à l'offre.");
        if (offre.getUniversite() == null || offre.getUniversite().getId() == null)
            throw new IllegalArgumentException("Une université partenaire doit être sélectionnée.");
    }

    private Responsable chargerResponsable(Responsable r) {
        Responsable resultat = r == null ? null : responsableDao.findById(r.getId());
        if (resultat == null) throw new IllegalArgumentException("Le responsable sélectionné est introuvable.");
        return resultat;
    }

    private UniversitePartenaire chargerUniversite(UniversitePartenaire u) {
        UniversitePartenaire resultat = u == null ? null : universiteDao.findById(u.getId());
        if (resultat == null) throw new IllegalArgumentException("L'université sélectionnée est introuvable.");
        return resultat;
    }
}
