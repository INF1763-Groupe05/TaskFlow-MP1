
package taskflow;

import java.io.IOException;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExportExcel {

    private static final Logger LOG =
            LoggerFactory.getLogger(ExportExcel.class);

    private static final String NOM_FICHIER_DEFAUT = "taches.xlsx";

    private final Path dossierExports;

    public ExportExcel() {
        this(Paths.get("."));
    }

    public ExportExcel(Path dossierExports) {
        this.dossierExports = dossierExports;
    }

    /**
     * Exporte les tâches dans un fichier Excel.
     * Retourne true si l'export réussit, false sinon.
     */
    public boolean exporter(List<ModeleTache> taches, String nomFichier) {

        String nom = (nomFichier == null || nomFichier.isBlank())
                ? NOM_FICHIER_DEFAUT
                : nomFichier.trim();

        // Ajouter l'extension .xlsx si elle est absente.
        if (!nom.toLowerCase().endsWith(".xlsx")) {
            nom += ".xlsx";
        }

        try {

            Path cheminFichier = dossierExports.resolve(nom)
                    .toAbsolutePath().normalize();

            if (taches == null) {
                throw new IllegalArgumentException(
                        "La liste des tâches est absente.");
            }

            // Créer le classeur Excel.
            try (Workbook classeur = new XSSFWorkbook()) {

                Sheet feuille = classeur.createSheet("Taches");

                // Créer la ligne d'en-tête.
                Row entete = feuille.createRow(0);

                entete.createCell(0).setCellValue("ID");
                entete.createCell(1).setCellValue("Titre");
                entete.createCell(2).setCellValue("Priorité");
                entete.createCell(3).setCellValue("Échéance");
                entete.createCell(4).setCellValue("Statut");

                // Si la liste est vide, le fichier contient seulement les en-têtes.
                int numeroLigne = 1;

                for (ModeleTache tache : taches) {

                    Row ligne = feuille.createRow(numeroLigne++);

                    ligne.createCell(0).setCellValue(tache.getId());
                    ligne.createCell(1).setCellValue(tache.getTitre());
                    ligne.createCell(2).setCellValue(
                            tache.getPriorite().toString());

                    // Une échéance absente produit une cellule vide.
                    if (tache.getEcheance() != null) {
                        ligne.createCell(3).setCellValue(
                                tache.getEcheance().toString());
                    }

                    ligne.createCell(4).setCellValue(
                            tache.getStatut().toString());
                }

                // Ajuster la largeur des colonnes.
                for (int i = 0; i < 5; i++) {
                    feuille.autoSizeColumn(i);
                }

                // Créer le dossier des exports si nécessaire.
                Files.createDirectories(cheminFichier.getParent());

                // Enregistrer le fichier.
                try (FileOutputStream fichier =
                        new FileOutputStream(cheminFichier.toFile())) {

                    classeur.write(fichier);
                }
            }

            String cheminComplet = cheminFichier.toString();

            LOG.info("Export Excel réussi : {}", cheminComplet);
            
            System.out.println("Fichier Excel créé ici : " + cheminComplet);
            
            return true;

        } catch (IOException | RuntimeException e) {

            LOG.error("Échec de l'export Excel : {}", nom, e);

            System.out.println(
                    "Erreur : impossible de créer le fichier Excel : "
                    + e.getMessage());

            return false;
        }
    }
}
