package com.example.util;

/** Libellés et styles d'affichage des statuts d'offre (utilisés par les pages JSP). */
public final class OffreVue {
    private OffreVue() { }

    /** Classe CSS du badge (voir style.css). */
    public static String badge(String statut) {
        if (StatutConstants.OUVERTE.equals(statut)) return "badge-ouverte";
        if (StatutConstants.EN_VALIDATION.equals(statut)) return "badge-attente";
        if (StatutConstants.REJETEE.equals(statut)) return "badge-refusee";
        return "badge-fermee";
    }

    /** Texte affiché à l'utilisateur. */
    public static String libelle(String statut) {
        if (StatutConstants.OUVERTE.equals(statut)) return "Publiée";
        if (StatutConstants.EN_VALIDATION.equals(statut)) return "En attente de validation";
        if (StatutConstants.REJETEE.equals(statut)) return "Rejetée";
        if (StatutConstants.FERMEE.equals(statut)) return "Fermée";
        return statut == null ? "" : statut;
    }
}
