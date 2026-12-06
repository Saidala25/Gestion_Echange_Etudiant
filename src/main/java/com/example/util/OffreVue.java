package com.example.util;

public final class OffreVue {
    private OffreVue() { }

    public static String badge(String statut) {
        if (StatutConstants.OUVERTE.equals(statut)) return "badge-ouverte";
        if (StatutConstants.EN_VALIDATION.equals(statut)) return "badge-attente";
        if (StatutConstants.REJETEE.equals(statut)) return "badge-refusee";
        return "badge-fermee";
    }

    public static String libelle(String statut) {
        if (StatutConstants.OUVERTE.equals(statut)) return "Publiée";
        if (StatutConstants.EN_VALIDATION.equals(statut)) return "En attente de validation";
        if (StatutConstants.REJETEE.equals(statut)) return "Rejetée";
        if (StatutConstants.FERMEE.equals(statut)) return "Fermée";
        return statut == null ? "" : statut;
    }
}
