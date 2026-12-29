package com.example.studyplan;

import java.util.ArrayList;
import java.util.List;

/**
 * Cache local des tâches. Il est rempli par le backend Java
 * (GET /api/taches) et mis à jour après chaque appel à l'API.
 */
public class GestionTaches {

    public static ArrayList<Tache> listeTaches = new ArrayList<>();

    /** Remplace le cache par la liste reçue du serveur. */
    public static void remplacer(List<Tache> taches) {
        listeTaches.clear();
        listeTaches.addAll(taches);
    }
}
