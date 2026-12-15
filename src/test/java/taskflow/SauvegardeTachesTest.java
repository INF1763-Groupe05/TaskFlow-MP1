package taskflow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SauvegardeTachesTest {

    @TempDir
    Path dossierTemporaire;

    private Path fichier;
    private SauvegardeTaches sauvegarde;
    private GestionnaireTaches gestionnaire;

    @BeforeEach
    void initialiser() {
        fichier = dossierTemporaire.resolve("taches.txt");
        sauvegarde = new SauvegardeTaches(fichier);
        gestionnaire = new GestionnaireTaches();
    }

    @Test
    @DisplayName("Sauvegarder et recharger les tâches sans perte")
    void sauvegarderEtRecharger() throws IOException {

        // Arrange
        ModeleTache t1 = gestionnaire.creerTache(
            "Réunion à Québec\tProjet\nRapport",
            ModeleTache.Priorite.ELEVEE,
            LocalDate.of(2026, 12, 20)
        );

        ModeleTache t2 = gestionnaire.creerTache(
            "Sauvegarde",
            ModeleTache.Priorite.BASSE,
            null
        );

        gestionnaire.marquerTacheTerminee(t2.getId());

        GestionnaireTaches recharge = new GestionnaireTaches();

        // Act
        sauvegarde.sauvegarder(gestionnaire);
        sauvegarde.charger(recharge);

        // Assert
        assertTrue(Files.exists(fichier));
        assertEquals(
            "TASKFLOW_V1", Files.readAllLines(fichier).get(0));

        assertEquals(2, recharge.getTaches().size());

        for (int i = 0; i < 2; i++) {

            ModeleTache originale = gestionnaire.getTaches().get(i);
            ModeleTache copie = recharge.getTaches().get(i);

            assertAll(
                () -> assertEquals(
                    originale.getId(), copie.getId()),
                () -> assertEquals(
                    originale.getTitre(), copie.getTitre()),
                () -> assertEquals(
                    originale.getPriorite(), copie.getPriorite()),
                () -> assertEquals(
                    originale.getEcheance(), copie.getEcheance()),
                () -> assertEquals(
                    originale.getStatut(), copie.getStatut())
            );
        }

        ModeleTache nouvelle = recharge.creerTache("Nouvelle tâche");

        assertEquals(3, nouvelle.getId());
    }

    @Test
    @DisplayName("Charger une liste vide si le fichier est absent ou vide de tâches")
    void chargerListeVide() throws IOException {

        // Arrange
        gestionnaire.creerTache("Ancienne tâche");

        // Act
        sauvegarde.charger(gestionnaire);

        // Assert
        assertTrue(gestionnaire.getTaches().isEmpty());

        // Sauvegarder puis recharger une liste vide
        sauvegarde.sauvegarder(gestionnaire);
        sauvegarde.charger(gestionnaire);

        assertAll(
            () -> assertTrue(Files.exists(fichier)),
            () -> assertTrue(gestionnaire.getTaches().isEmpty()),
            () -> assertEquals(
                1, Files.readAllLines(fichier).size())
        );
    }

    @Test
    @DisplayName("Refuser un fichier mal formé sans perdre les tâches")
    void refuserFichierInvalide() throws IOException {

        // Arrange
        ModeleTache tache = gestionnaire.creerTache("Projet");

        Files.writeString(fichier, "ENTETE_INVALIDE");

        // Act et Assert
        assertThrows(
            IOException.class,
            () -> sauvegarde.charger(gestionnaire)
        );

        Files.writeString(
            fichier, "TASKFLOW_V1\nligne-invalide\n");

        assertThrows(
            IOException.class,
            () -> sauvegarde.charger(gestionnaire)
        );

        assertAll(
            () -> assertEquals(1, gestionnaire.getTaches().size()),
            () -> assertSame(tache, gestionnaire.getTaches().get(0))
        );
    }

    @Test
    @DisplayName("Refuser les paramètres null de sauvegarde et chargement")
    void refuserParametresNull() {

        // Arrange
        GestionnaireTaches absent = null;

        // Act et Assert
        assertAll(
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> new SauvegardeTaches(null)),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> sauvegarde.sauvegarder(absent)),

            () -> assertThrows(
                IllegalArgumentException.class,
                () -> sauvegarde.charger(absent))
        );
    }

    @Test
    @DisplayName("Refuser une tâche invalide sans écraser la sauvegarde")
    void refuserTacheInvalide() throws IOException {

        // Arrange
        ModeleTache tache = gestionnaire.creerTache("Projet");

        sauvegarde.sauvegarder(gestionnaire);

        String contenuOriginal = Files.readString(fichier);

        tache.setTitre("");

        // Act
        assertThrows(
            IOException.class,
            () -> sauvegarde.sauvegarder(gestionnaire)
        );

        // Assert
        assertEquals(
            contenuOriginal,
            Files.readString(fichier)
        );
    }
}