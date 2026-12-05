package taskflow;

import java.util.List;

public class AffichageTaches {

    public static void afficherTaches(List<ModeleTache> taches) {
        if (taches.isEmpty()) {
            System.out.println("Aucune tâche n'est présente.");
            return;
        }

        System.out.println("===== LISTE DES TÂCHES =====");

        for (ModeleTache tache : taches) {
            System.out.println("ID : " + tache.getId());
            System.out.println("Titre : " + tache.getTitre());
            System.out.println("Priorité : " + afficherPriorite(tache.getPriorite()));
            System.out.println("Échéance : " + (tache.getEcheance() == null ? "Aucune" : tache.getEcheance()));
            System.out.println("Statut : " + afficherStatut(tache.getStatut()));
            System.out.println("----------------------------");
        }
    }

    private static String afficherPriorite(ModeleTache.Priorite priorite) {
        switch (priorite) {
            case BASSE: return "Basse";
            case NORMALE: return "Normale";
            case ELEVEE: return "Élevée";
            default: throw new IllegalStateException("Priorité inconnue.");
        }
    }

    private static String afficherStatut(ModeleTache.Statut statut) {
        switch (statut) {
            case A_FAIRE: return "À faire";
            case TERMINEE: return "Terminée";
            default: throw new IllegalStateException("Statut inconnu.");
        }
    }
}