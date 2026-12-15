package taskflow;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModeleTacheTest {

    @Test
    @DisplayName("Vérifier les constructeurs complet et simplifié")
    void verifierConstructeurs() {

        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 20);

        // Act
        ModeleTache t1 = new ModeleTache(
            1,
            "Projet",
            ModeleTache.Priorite.ELEVEE,
            date,
            ModeleTache.Statut.TERMINEE
        );

        ModeleTache t2 = new ModeleTache(
            2,
            "Rapport",
            ModeleTache.Priorite.BASSE
        );

        // Assert
        assertAll(
            () -> assertEquals(1, t1.getId()),
            () -> assertEquals("Projet", t1.getTitre()),
            () -> assertEquals(
                ModeleTache.Priorite.ELEVEE, t1.getPriorite()),
            () -> assertEquals(date, t1.getEcheance()),
            () -> assertEquals(
                ModeleTache.Statut.TERMINEE, t1.getStatut()),

            () -> assertEquals(2, t2.getId()),
            () -> assertEquals("Rapport", t2.getTitre()),
            () -> assertEquals(
                ModeleTache.Priorite.BASSE, t2.getPriorite()),
            () -> assertNull(t2.getEcheance()),
            () -> assertEquals(
                ModeleTache.Statut.A_FAIRE, t2.getStatut())
        );
    }

    @Test
    @DisplayName("Modifier les propriétés d'une tâche")
    void modifierProprietes() {

        // Arrange
        ModeleTache tache = new ModeleTache(
            1, "Projet", ModeleTache.Priorite.NORMALE);

        LocalDate date = LocalDate.of(2026, 12, 25);

        // Act
        tache.setTitre("Nouveau projet");
        tache.setPriorite(ModeleTache.Priorite.ELEVEE);
        tache.setEcheance(date);
        tache.setStatut(ModeleTache.Statut.TERMINEE);

        // Assert
        assertAll(
            () -> assertEquals("Nouveau projet", tache.getTitre()),
            () -> assertEquals(
                ModeleTache.Priorite.ELEVEE, tache.getPriorite()),
            () -> assertEquals(date, tache.getEcheance()),
            () -> assertEquals(
                ModeleTache.Statut.TERMINEE, tache.getStatut())
        );
    }
}