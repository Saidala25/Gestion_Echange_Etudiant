package com.example.util;

public class StatutConstants {
    // Statuts pour Candidature
    public static final String EN_ATTENTE = "EN_ATTENTE"; // déposée par l'étudiant
    public static final String PRE_ACCEPTEE = "PRE_ACCEPTEE"; // retenue par le responsable, en attente de l'université
    public static final String ACCEPTEE = "ACCEPTEE"; // décision finale de l'université
    public static final String REFUSEE = "REFUSEE"; // refusée (par le responsable ou par l'université)

    // Statuts pour Offre
    public static final String EN_VALIDATION = "EN_VALIDATION"; // proposée par une université, pas encore publiée
    public static final String OUVERTE = "OUVERTE";             // validée par un responsable : visible des étudiants
    public static final String REJETEE = "REJETEE";             // refusée par un responsable
    public static final String FERMEE = "FERMEE";
}