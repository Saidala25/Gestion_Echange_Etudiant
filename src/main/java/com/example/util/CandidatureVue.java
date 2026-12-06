package com.example.util;


public final class CandidatureVue {
    private CandidatureVue() { }


    public static String badge(String statut) {
        if (StatutConstants.ACCEPTEE.equals(statut)) return "badge-acceptee";
        if (StatutConstants.REFUSEE.equals(statut)) return "badge-refusee";
        if (StatutConstants.PRE_ACCEPTEE.equals(statut)) return "badge-retenue";
        return "badge-attente";
    }


    public static String libelle(String statut) {
        if (StatutConstants.EN_ATTENTE.equals(statut)) return "En attente du responsable";
        if (StatutConstants.PRE_ACCEPTEE.equals(statut)) return "Retenue, en attente de l'université";
        if (StatutConstants.ACCEPTEE.equals(statut)) return "Acceptée";
        if (StatutConstants.REFUSEE.equals(statut)) return "Refusée";
        return statut == null ? "" : statut;
    }
}
