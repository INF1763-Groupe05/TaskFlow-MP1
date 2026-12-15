package taskflow;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AffichageTachesTest {

    private String capturerAffichage(List<ModeleTache> taches) {

        PrintStream sortieOriginale = System.out;

        ByteArrayOutputStream capture =
            new ByteArrayOutputStream();

        try (PrintStream sortie = new PrintStream(
                capture, true, StandardCharsets.UTF_8)) {

            System.setOut(sortie);
            AffichageTaches.afficherTaches(taches);

        } finally {
            System.setOut(sortieOriginale);
        }

        return capture.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Afficher correctement les informations des tâches")
    void afficherListeTaches() {

        // Arrange
        ModeleTache t1 = new ModeleTache(
            1,
            "Projet",
            ModeleTache.Priorite.ELEVEE,
            LocalDate.of(2026, 12, 20),
            ModeleTache.Statut.TERMINEE
        );

        ModeleTache t2 = new ModeleTache(
            2, "Rapport", ModeleTache.Priorite.NORMALE);

        ModeleTache t3 = new ModeleTache(
            3, "Sauvegarde", ModeleTache.Priorite.BASSE);

        // Act
        String affichage = capturerAffichage(
            List.of(t1, t2, t3));

        // Assert
        assertAll(
            () -> assertTrue(
                affichage.contains("LISTE DES TÂCHES")),
            () -> assertTrue(affichage.contains("ID : 1")),
            () -> assertTrue(affichage.contains("Titre : Projet")),
            () -> assertTrue(affichage.contains("Titre : Rapport")),
            () -> assertTrue(affichage.contains("Titre : Sauvegarde")),
            () -> assertTrue(affichage.contains("Priorité : Élevée")),
            () -> assertTrue(affichage.contains("Priorité : Normale")),
            () -> assertTrue(affichage.contains("Priorité : Basse")),
            () -> assertTrue(affichage.contains("Échéance : 2026-12-20")),
            () -> assertTrue(affichage.contains("Échéance : Aucune")),
            () -> assertTrue(affichage.contains("Statut : Terminée")),
            () -> assertTrue(affichage.contains("Statut : À faire"))
        );
    }

    @Test
    @DisplayName("Afficher un message lorsque la liste est vide")
    void afficherListeVide() {

        // Arrange
        List<ModeleTache> taches = List.of();

        // Act
        String affichage = capturerAffichage(taches);

        // Assert
        assertTrue(
            affichage.contains("Aucune tâche n'est présente.")
        );
    }
}