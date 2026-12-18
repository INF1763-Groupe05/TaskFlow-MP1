package taskflow;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GestionnaireTachesTest {

    private GestionnaireTaches gestionnaire;

    @BeforeEach
    void initialiser() {
        gestionnaire = new GestionnaireTaches();
    }

    @Test
    @DisplayName("Créer des tâches avec des identifiants uniques")
    void creerTaches() {

        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 20);

        // Act
        ModeleTache t1 = gestionnaire.creerTache("Projet");

        ModeleTache t2 = gestionnaire.creerTache(
            "Rapport",
            ModeleTache.Priorite.ELEVEE,
            date
        );

        // Assert
        assertAll(
            () -> assertEquals(1, t1.getId()),
            () -> assertEquals(2, t2.getId()),
            () -> assertEquals("Projet", t1.getTitre()),
            () -> assertEquals(
                ModeleTache.Priorite.NORMALE, t1.getPriorite()),
            () -> assertEquals(
                ModeleTache.Priorite.ELEVEE, t2.getPriorite()),
            () -> assertEquals(
                ModeleTache.Statut.A_FAIRE, t1.getStatut()),
            () -> assertNull(t1.getEcheance()),
            () -> assertEquals(date, t2.getEcheance()),
            () -> assertEquals(2, gestionnaire.getTaches().size())
        );
    }

    @Test
    @DisplayName("Modifier le statut, la priorité et l'échéance")
    void modifierTache() {

        // Arrange
        ModeleTache tache = gestionnaire.creerTache("Projet");
        int id = tache.getId();

        LocalDate datePassee = LocalDate.of(2020, 1, 15);
        LocalDate nouvelleDate = LocalDate.of(2026, 12, 20);

        // Act
        boolean statut = gestionnaire.marquerTacheTerminee(id);

        boolean priorite = gestionnaire.modifierPrioriteTache(
            id, ModeleTache.Priorite.ELEVEE);

        boolean echeance = gestionnaire.modifierEcheanceTache(
            id, datePassee);

        LocalDate dateEnregistree = tache.getEcheance();

        boolean remplacement = gestionnaire.modifierEcheanceTache(
            id, nouvelleDate);

        LocalDate dateRemplacee = tache.getEcheance();

        boolean suppression = gestionnaire.modifierEcheanceTache(
            id, null);

        // Assert
        assertAll(
            () -> assertTrue(statut),
            () -> assertTrue(priorite),
            () -> assertTrue(echeance),
            () -> assertTrue(remplacement),
            () -> assertTrue(suppression),
            () -> assertEquals(datePassee, dateEnregistree),
            () -> assertEquals(nouvelleDate, dateRemplacee),
            () -> assertEquals(
                ModeleTache.Statut.TERMINEE, tache.getStatut()),
            () -> assertEquals(
                ModeleTache.Priorite.ELEVEE, tache.getPriorite()),
            () -> assertNull(tache.getEcheance())
        );
    }

    @Test
    @DisplayName("Refuser les modifications d'une tâche inexistante")
    void modifierTacheInexistante() {

        // Arrange
        int id = 999;

        // Act
        boolean statut = gestionnaire.marquerTacheTerminee(id);

        boolean priorite = gestionnaire.modifierPrioriteTache(
            id, ModeleTache.Priorite.ELEVEE);

        boolean echeance = gestionnaire.modifierEcheanceTache(
            id, LocalDate.of(2026, 12, 20));

        // Assert
        assertAll(
            () -> assertFalse(statut),
            () -> assertFalse(priorite),
            () -> assertFalse(echeance)
        );
    }

    @Test
    @DisplayName("Refuser les données invalides sans altérer les tâches")
    void refuserDonneesInvalides() {

        // Arrange
        ModeleTache tache = gestionnaire.creerTache("Projet");

        ModeleTache doublon = new ModeleTache(
            tache.getId(),
            "Doublon",
            ModeleTache.Priorite.NORMALE
        );

        // Act et Assert
        assertAll(
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.creerTache(null)),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache(null)),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache(doublon)),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.modifierPrioriteTache(
                    tache.getId(), null)),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.marquerTacheTerminee(0)),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.remplacerTaches(null)),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.remplacerTaches(
                    List.of(tache, doublon)))
        );

        assertEquals(1, gestionnaire.getTaches().size());
        assertSame(tache, gestionnaire.getTaches().get(0));
    }

    @ParameterizedTest
    @CsvSource({
        "-1, false",
        "0, false",
        "1, true"
    })
    @DisplayName("Vérifier les valeurs limites des identifiants")
    void verifierLimitesIdentifiant(int id, boolean valide) {

        // Arrange
        ModeleTache tache = new ModeleTache(
            id, "Projet", ModeleTache.Priorite.NORMALE);

        // Act et Assert
        if (valide) {
            gestionnaire.ajouterTache(tache);

            assertAll(
                () -> assertEquals(
                    1, gestionnaire.getTaches().size()),
                () -> assertEquals(
                    id, gestionnaire.getTaches().get(0).getId())
            );
        } else {
            assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache(tache)
            );

            assertTrue(gestionnaire.getTaches().isEmpty());
        }
    }

    @ParameterizedTest
    @CsvSource({
        "'', false",
        "'A', true",
        "'AB', true",
        "'   ', false"
    })
    @DisplayName("Vérifier les valeurs limites du titre")
    void verifierLimitesTitre(String titre, boolean valide) {

        // Arrange
        ModeleTache tache = new ModeleTache(
            1, titre, ModeleTache.Priorite.NORMALE);

        // Act et Assert
        if (valide) {
            gestionnaire.ajouterTache(tache);

            assertAll(
                () -> assertEquals(
                    1, gestionnaire.getTaches().size()),
                () -> assertEquals(
                    titre,
                    gestionnaire.getTaches().get(0).getTitre())
            );
        } else {
            assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache(tache)
            );

            assertTrue(gestionnaire.getTaches().isEmpty());
        }
    }




    @ParameterizedTest
@CsvSource({
    "-1, false, 1",
    "0, false, 0",
    "1, false, 0",
    "-1, true, 0"
})
@DisplayName("Vérifier la détection des tâches en retard")
void verifierTachesEnRetard(
        int decalage, boolean terminee, long attendu) {

    // Arrange
    LocalDate echeance = LocalDate.now().plusDays(decalage);

    ModeleTache tache = gestionnaire.creerTache(
        "Préparer le rapport",
        ModeleTache.Priorite.NORMALE,
        echeance
    );

    if (terminee) {
        gestionnaire.marquerTacheTerminee(tache.getId());
    }

    // Act
    long resultat = gestionnaire.compterTachesEnRetard();

    // Assert
    assertEquals(attendu, resultat);
}

@Test
@DisplayName("Une tâche sans échéance ne doit pas être en retard")
void verifierTacheSansEcheance() {

    // Arrange
    gestionnaire.creerTache("Projet sans échéance");

    // Act
    long resultat = gestionnaire.compterTachesEnRetard();

    // Assert
    assertEquals(0L, resultat);
}

@Test
@DisplayName("Conserver les tâches lors du remplacement par la liste actuelle")
void remplacerParListeActuelle() {

    // Arrange
    ModeleTache t1 = gestionnaire.creerTache("Projet");
    ModeleTache t2 = gestionnaire.creerTache("Rapport");

    // Act
    gestionnaire.remplacerTaches(
        gestionnaire.getTaches()
    );

    // Assert
    assertEquals(
        List.of(t1, t2),
        gestionnaire.getTaches()
    );
}
}