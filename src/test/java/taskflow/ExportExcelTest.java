package taskflow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExportExcelTest {

    @TempDir
    Path dossierTemporaire;

    @Test
    @DisplayName("Exporter les tâches et vérifier le contenu du classeur")
    void exporterTaches() throws IOException {

        // Arrange
        ExportExcel export = new ExportExcel();

        ModeleTache t1 = new ModeleTache(
            1,
            "Projet",
            ModeleTache.Priorite.ELEVEE,
            LocalDate.of(2026, 12, 20),
            ModeleTache.Statut.TERMINEE
        );

        ModeleTache t2 = new ModeleTache(
            2,
            "Rapport",
            ModeleTache.Priorite.BASSE
        );

        Path chemin = dossierTemporaire.resolve("export");
        Path fichier = dossierTemporaire.resolve("export.xlsx");

        // Act
        boolean resultat = export.exporter(
            List.of(t1, t2),
            chemin.toString()
        );

        // Assert
        assertTrue(resultat);
        assertTrue(Files.exists(fichier));

        try (Workbook classeur = new XSSFWorkbook(
                Files.newInputStream(fichier))) {

            Sheet feuille = classeur.getSheet("Taches");

            assertNotNull(feuille);
            assertEquals(3, feuille.getPhysicalNumberOfRows());

            Row entete = feuille.getRow(0);
            Row ligne1 = feuille.getRow(1);
            Row ligne2 = feuille.getRow(2);

            assertAll(
                () -> assertEquals(
                    "ID", entete.getCell(0).getStringCellValue()),
                () -> assertEquals(
                    "Titre", entete.getCell(1).getStringCellValue()),
                () -> assertEquals(
                    "Priorité", entete.getCell(2).getStringCellValue()),
                () -> assertEquals(
                    "Échéance", entete.getCell(3).getStringCellValue()),
                () -> assertEquals(
                    "Statut", entete.getCell(4).getStringCellValue()),

                () -> assertEquals(
                    1.0, ligne1.getCell(0).getNumericCellValue()),
                () -> assertEquals(
                    "Projet", ligne1.getCell(1).getStringCellValue()),
                () -> assertEquals(
                    "ELEVEE", ligne1.getCell(2).getStringCellValue()),
                () -> assertEquals(
                    "2026-12-20",
                    ligne1.getCell(3).getStringCellValue()),
                () -> assertEquals(
                    "TERMINEE", ligne1.getCell(4).getStringCellValue()),

                () -> assertEquals(
                    2.0, ligne2.getCell(0).getNumericCellValue()),
                () -> assertEquals(
                    "Rapport", ligne2.getCell(1).getStringCellValue()),
                () -> assertEquals(
                    "BASSE", ligne2.getCell(2).getStringCellValue()),
                () -> assertNull(ligne2.getCell(3)),
                () -> assertEquals(
                    "A_FAIRE", ligne2.getCell(4).getStringCellValue())
            );
        }
    }

    @Test
    @DisplayName("Refuser l'export d'une liste de tâches absente")
    void refuserExportInvalide() {

        // Arrange
        ExportExcel export = new ExportExcel();

        Path fichier = dossierTemporaire.resolve("invalide.xlsx");

        // Act
        boolean resultat = export.exporter(
            null, fichier.toString());

        // Assert
        assertAll(
            () -> assertFalse(resultat),
            () -> assertFalse(Files.exists(fichier))
        );
    }

    @Test
    @DisplayName("Exporter dans le dossier configure")
    void exporterDansDossierConfigure() throws IOException {

        Path dossierExports = dossierTemporaire
                .resolve("exports")
                .resolve("c3");

        ExportExcel export = new ExportExcel(dossierExports);

        ModeleTache tache = new ModeleTache(
                1,
                "Test C3",
                ModeleTache.Priorite.NORMALE
        );

        boolean resultat = export.exporter(
                List.of(tache),
                "rapport-c3"
        );

        Path fichier = dossierExports.resolve("rapport-c3.xlsx");

        assertTrue(resultat);
        assertTrue(Files.isRegularFile(fichier));

        try (Workbook classeur = new XSSFWorkbook(
                Files.newInputStream(fichier))) {

            Sheet feuille = classeur.getSheet("Taches");

            assertNotNull(feuille);
            assertEquals(2, feuille.getPhysicalNumberOfRows());
            assertEquals(
                    "Test C3",
                    feuille.getRow(1).getCell(1).getStringCellValue()
            );
        }
    }
}
