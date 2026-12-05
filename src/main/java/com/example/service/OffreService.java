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

/**
 * Règles métier de gestion des offres de mobilité.
 *
 * Cycle de vie d'une offre proposée par une université :
 * EN_VALIDATION -> (responsable) OUVERTE ou REJETEE ; OUVERTE -> FERMEE.
 * Une offre créée directement par un responsable est OUVERTE tout de suite.
 */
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

    // ------------------------------------------------------------------ consultation

    /** Offres ouvertes (donc validées) et non expirées, les plus récentes d'abord. */
    public List<Offre> listerOuvertes() {
        LocalDate aujourdHui = LocalDate.now();
        return offreDao.findByStatut(StatutConstants.OUVERTE).stream()
                .filter(o -> o.getDateLimite() == null || !o.getDateLimite().isBefore(aujourdHui))
                .toList();
    }

    public Offre trouverParId(Long id) {
        return id == null ? null : offreDao.findById(id);
    }

    /** Offres proposées par une université (tous statuts), les plus récentes d'abord. */
    public List<Offre> listerParUniversite(Long universiteId) {
        return universiteId == null ? List.of() : offreDao.findByUniversiteId(universiteId);
    }

    /** Offres proposées par les universités et en attente de la décision d'un responsable. */
    public List<Offre> listerEnValidation() {
        return offreDao.findByStatut(StatutConstants.EN_VALIDATION);
    }

    // ------------------------------------------------------------------ côté responsable

    /** Un responsable crée une offre : elle est publiée immédiatement. */
    public Offre creer(Offre offre) {
        verifierTitreEtDate(offre);
        if (offre.getResponsable() == null || offre.getResponsable().getId() == null)
            throw new IllegalArgumentException("Un responsable doit être associé à l'offre.");
        if (offre.getUniversite() == null || offre.getUniversite().getId() == null)
            throw new IllegalArgumentException("Une université partenaire doit être sélectionnée.");
        offre.setId(null);
        offre.setDatePublication(LocalDate.now());
        offre.setStatut(StatutConstants.OUVERTE);
        offre.setResponsable(chargerResponsable(offre.getResponsable().getId()));
        offre.setUniversite(chargerUniversite(offre.getUniversite().getId()));
        return offreDao.save(offre);
    }

    public Offre modifier(Offre offre) {
        verifierTitreEtDate(offre);
        if (offre.getResponsable() == null || offre.getResponsable().getId() == null)
            throw new IllegalArgumentException("Un responsable doit être associé à l'offre.");
        if (offre.getUniversite() == null || offre.getUniversite().getId() == null)
            throw new IllegalArgumentException("Une université partenaire doit être sélectionnée.");
        if (offre.getId() == null) throw new IllegalArgumentException("L'identifiant de l'offre est obligatoire.");
        Offre existante = offreDao.findById(offre.getId());
        if (existante == null) throw new IllegalArgumentException("Cette offre n'existe pas.");
        existante.setTitre(offre.getTitre().trim());
        existante.setDescription(offre.getDescription());
        existante.setDateLimite(offre.getDateLimite());
        existante.setUniversite(chargerUniversite(offre.getUniversite().getId()));
        return offreDao.update(existante);
    }

    public void fermer(Long id) {
        Offre offre = trouverParId(id);
        if (offre == null) throw new IllegalArgumentException("Cette offre n'existe pas.");
        offre.setStatut(StatutConstants.FERMEE);
        offreDao.update(offre);
    }

    /** Le responsable valide une offre proposée : elle devient OUVERTE et visible des étudiants. */
    public Offre valider(Long offreId, Long responsableId) {
        return decider(offreId, responsableId, StatutConstants.OUVERTE);
    }

    /** Le responsable rejette une offre proposée : elle passe à REJETEE. */
    public Offre rejeter(Long offreId, Long responsableId) {
        return decider(offreId, responsableId, StatutConstants.REJETEE);
    }

    private Offre decider(Long offreId, Long responsableId, String nouveauStatut) {
        Offre offre = trouverParId(offreId);
        if (offre == null) throw new IllegalArgumentException("Cette offre n'existe pas.");
        if (!StatutConstants.EN_VALIDATION.equals(offre.getStatut()))
            throw new IllegalStateException("Cette offre n'est pas en attente de validation.");
        offre.setResponsable(chargerResponsable(responsableId));
        offre.setStatut(nouveauStatut);
        if (StatutConstants.OUVERTE.equals(nouveauStatut)) offre.setDatePublication(LocalDate.now());
        return offreDao.update(offre);
    }

    // ------------------------------------------------------------------ côté université

    /** Une université propose une offre : elle reste invisible des étudiants jusqu'à sa validation. */
    public Offre proposer(Offre offre, Long universiteId) {
        verifierTitreEtDate(offre);
        offre.setId(null);
        offre.setDatePublication(LocalDate.now());
        offre.setStatut(StatutConstants.EN_VALIDATION);
        offre.setResponsable(null);
        offre.setUniversite(chargerUniversite(universiteId));
        return offreDao.save(offre);
    }

    /** L'université corrige une offre en attente ou rejetée : elle repart en validation. */
    public Offre modifierProposition(Offre offre, Long universiteId) {
        verifierTitreEtDate(offre);
        Offre existante = offreDeLUniversite(offre.getId(), universiteId);
        if (!StatutConstants.EN_VALIDATION.equals(existante.getStatut())
                && !StatutConstants.REJETEE.equals(existante.getStatut()))
            throw new IllegalStateException("Une offre déjà validée ne peut plus être modifiée par l'université.");
        existante.setTitre(offre.getTitre().trim());
        existante.setDescription(offre.getDescription());
        existante.setDateLimite(offre.getDateLimite());
        existante.setStatut(StatutConstants.EN_VALIDATION);
        existante.setResponsable(null);
        return offreDao.update(existante);
    }

    /** L'université retire une de ses offres (ouverte ou en attente) : elle passe à FERMEE. */
    public void fermerParUniversite(Long offreId, Long universiteId) {
        Offre offre = offreDeLUniversite(offreId, universiteId);
        if (!StatutConstants.OUVERTE.equals(offre.getStatut())
                && !StatutConstants.EN_VALIDATION.equals(offre.getStatut()))
            throw new IllegalStateException("Seule une offre ouverte ou en attente peut être fermée.");
        offre.setStatut(StatutConstants.FERMEE);
        offreDao.update(offre);
    }

    // ------------------------------------------------------------------ outils internes

    private Offre offreDeLUniversite(Long offreId, Long universiteId) {
        Offre offre = trouverParId(offreId);
        if (offre == null || universiteId == null || offre.getUniversite() == null
                || !universiteId.equals(offre.getUniversite().getId()))
            throw new IllegalArgumentException("Offre introuvable.");
        return offre;
    }

    private void verifierTitreEtDate(Offre offre) {
        if (offre == null || offre.getTitre() == null || offre.getTitre().isBlank())
            throw new IllegalArgumentException("Le titre de l'offre est obligatoire.");
        if (offre.getDateLimite() != null && offre.getDateLimite().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("La date limite ne peut pas être dans le passé.");
    }

    private Responsable chargerResponsable(Long id) {
        Responsable resultat = id == null ? null : responsableDao.findById(id);
        if (resultat == null) throw new IllegalArgumentException("Le responsable sélectionné est introuvable.");
        return resultat;
    }

    private UniversitePartenaire chargerUniversite(Long id) {
        UniversitePartenaire resultat = id == null ? null : universiteDao.findById(id);
        if (resultat == null) throw new IllegalArgumentException("L'université sélectionnée est introuvable.");
        return resultat;
    }
}
