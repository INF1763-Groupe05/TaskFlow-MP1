
package taskflow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// Tests développés avec l'aide de l'intelligence artificielle.
class GestionnaireTachesResumeTest {

    private GestionnaireTaches gestionnaire;

    @BeforeEach
    void setUp() {
        gestionnaire = new GestionnaireTaches();
    }

    @Test
    @DisplayName("Une liste vide retourne zéro tâche")
    void listeVide() {
        assertEquals(0, gestionnaire.compterTachesAFaire());
        assertEquals(0, gestionnaire.compterTachesTerminees());
        assertEquals(0, gestionnaire.compterTachesEnRetard());
    }

    @Test
    @DisplayName("Compter les tâches à faire")
    void compterTachesAFaire() {
        gestionnaire.creerTache("Devoir 1");
        gestionnaire.creerTache("Devoir 2");
        gestionnaire.creerTache("Projet");

        assertEquals(3, gestionnaire.compterTachesAFaire());
    }

    @Test
    @DisplayName("Compter les tâches terminées")
    void compterTachesTerminees() {
        ModeleTache t1 = gestionnaire.creerTache("Devoir 1");
        ModeleTache t2 = gestionnaire.creerTache("Devoir 2");

        gestionnaire.marquerTacheTerminee(t1.getId());
        gestionnaire.marquerTacheTerminee(t2.getId());

        assertEquals(2, gestionnaire.compterTachesTerminees());
        assertEquals(0, gestionnaire.compterTachesAFaire());
    }

    @Test
    @DisplayName("Une échéance passée est considérée en retard")
    void echeanceHier() {
        gestionnaire.creerTache(
                "Devoir",
                ModeleTache.Priorite.NORMALE,
                LocalDate.now().minusDays(1));

        assertEquals(1, gestionnaire.compterTachesEnRetard());
    }

    @Test
    @DisplayName("Une échéance aujourd'hui n'est pas en retard")
    void echeanceAujourdHui() {
        gestionnaire.creerTache(
                "Devoir",
                ModeleTache.Priorite.NORMALE,
                LocalDate.now());

        assertEquals(0, gestionnaire.compterTachesEnRetard());
    }

    @Test
    @DisplayName("Une échéance demain n'est pas en retard")
    void echeanceDemain() {
        gestionnaire.creerTache(
                "Devoir",
                ModeleTache.Priorite.NORMALE,
                LocalDate.now().plusDays(1));

        assertEquals(0, gestionnaire.compterTachesEnRetard());
    }

    @Test
    @DisplayName("Une tâche terminée n'est jamais considérée en retard")
    void tacheTermineeEnRetard() {
        ModeleTache tache = gestionnaire.creerTache(
                "Devoir",
                ModeleTache.Priorite.NORMALE,
                LocalDate.now().minusDays(1));

        gestionnaire.marquerTacheTerminee(tache.getId());

        assertEquals(0, gestionnaire.compterTachesEnRetard());
    }
}
