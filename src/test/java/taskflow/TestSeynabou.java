package taskflow;

public class TestSeynabou {

    public static void main(String[] args) {

        GestionnaireTaches gestionnaire =
                new GestionnaireTaches();

        ModeleTache tache1 = new ModeleTache(
                1,
                "Préparer le rapport",
                ModeleTache.Priorite.ELEVEE
        );

        ModeleTache tache2 = new ModeleTache(
                2,
                "Mettre à jour le guide utilisateur",
                ModeleTache.Priorite.NORMALE
        );

        gestionnaire.ajouterTache(tache1);
        gestionnaire.ajouterTache(tache2);

        AffichageTaches.afficherTaches(gestionnaire.getTaches());
    }
}
