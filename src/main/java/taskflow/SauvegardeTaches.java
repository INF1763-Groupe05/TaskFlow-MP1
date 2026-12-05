
package taskflow;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/*
 * L'intelligence artificielle a été utilisée
 * dans la conception et à l'implémentation
 * des méthodes de SauvegardeTaches.
 */

public class SauvegardeTaches {

    private static final String ENTETE = "TASKFLOW_V1";
    private static final String ECHEANCE_ABSENTE = "-";
    private final Path chemin;

    public SauvegardeTaches(Path chemin) {
        if (chemin == null) {
            throw new IllegalArgumentException("Le chemin du fichier est obligatoire.");
        }
        this.chemin = chemin;
    }

    /* Logger pour enregistrer les événements et les erreurs de sauvegarde. */
    private static final Logger LOG =
        LoggerFactory.getLogger(SauvegardeTaches.class);

    /* Écriture explicite : n'annonce le succès que si l'appel retourne normalement. */
    public void sauvegarder(GestionnaireTaches gestionnaire) throws IOException {
        if (gestionnaire == null) {
            throw new IllegalArgumentException("Le gestionnaire est obligatoire.");
        }

        Path destination = chemin.toAbsolutePath();
        Path temporaire = preparerFichierTemporaire(destination.getParent());

        try {
            ecrireTaches(temporaire, gestionnaire);
            deplacerFichier(temporaire, destination);

            LOG.info("Sauvegarde des tâches terminée");

        } catch (IOException e) {
            LOG.error("Échec de la sauvegarde des tâches", e);
            throw e;

        } finally {
            Files.deleteIfExists(temporaire);
        }
    }

    private Path preparerFichierTemporaire(Path dossier) throws IOException {
        try {
            Files.createDirectories(dossier);
            return Files.createTempFile(dossier, "taskflow-", ".tmp");
        } catch (IOException e) {
            LOG.error("Impossible de préparer le fichier de sauvegarde", e);
            throw e;
        }
    }

    private void ecrireTaches(
            Path temporaire,
            GestionnaireTaches gestionnaire) throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                temporaire, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            writer.write(ENTETE);
            writer.newLine();

            for (ModeleTache tache : gestionnaire.getTaches()) {
                writer.write(serialiserTache(tache));
                writer.newLine();
            }
        }
    }

    private String serialiserTache(ModeleTache tache) throws IOException {

        if (tache == null || tache.getId() <= 0
                || tache.getTitre() == null
                || tache.getTitre().trim().isEmpty()
                || tache.getPriorite() == null
                || tache.getStatut() == null) {

            throw new IOException("Impossible de sauvegarder une tâche invalide.");
        }

        String titreEncode = Base64.getEncoder().encodeToString(
                tache.getTitre().getBytes(StandardCharsets.UTF_8));

        String date = tache.getEcheance() == null
                ? ECHEANCE_ABSENTE : tache.getEcheance().toString();

        return tache.getId() + "\t" + titreEncode + "\t"
                + tache.getPriorite().name() + "\t" + date + "\t"
                + tache.getStatut().name();
    }

    private void deplacerFichier(
            Path temporaire, Path destination) throws IOException {

        try {
            Files.move(temporaire, destination,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);

        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temporaire, destination,
                    StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /*
     * Chargement automatique à invoquer au démarrage.
     * Fichier absent : liste vide. Fichier invalide : IOException, état mémoire intact.
     */
    public void charger(GestionnaireTaches gestionnaire) throws IOException {
        if (gestionnaire == null) {
            throw new IllegalArgumentException("Le gestionnaire est obligatoire.");
        }

        if (!Files.exists(chemin)) {
            gestionnaire.remplacerTaches(new ArrayList<>());
            return;
        }

        List<ModeleTache> chargees = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(chemin, StandardCharsets.UTF_8)) {
            String entete = reader.readLine();

            if (!ENTETE.equals(entete)) {
                throw new IOException("Fichier mal formé : en-tête TASKFLOW_V1 absent.");
            }

            String ligne;
            int numeroLigne = 1;

            while ((ligne = reader.readLine()) != null) {
                numeroLigne++;

                try {
                    chargees.add(lireTache(ligne));
                } catch (IllegalArgumentException | CharacterCodingException ex) {
                    throw new IOException("Fichier mal formé à la ligne " + numeroLigne
                            + " : " + ex.getMessage(), ex);
                }
            }
        }

        try {
            gestionnaire.remplacerTaches(chargees);
        } catch (IllegalArgumentException ex) {
            throw new IOException("Fichier de tâches invalide : " + ex.getMessage(), ex);
        }
    }

    private static ModeleTache lireTache(String ligne) throws CharacterCodingException {
        String[] champs = ligne.split("\t", -1);

        if (champs.length != 5) {
            throw new IllegalArgumentException("cinq champs attendus.");
        }

        int id = Integer.parseInt(champs[0]);

        byte[] titreBinaire = Base64.getDecoder().decode(champs[1]);

        String titre = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(titreBinaire)).toString();

        ModeleTache.Priorite priorite = ModeleTache.Priorite.valueOf(champs[2]);

        LocalDate echeance;

        try {
            echeance = ECHEANCE_ABSENTE.equals(champs[3])
                    ? null : LocalDate.parse(champs[3]);

        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("échéance incorrecte : " + champs[3], ex);
        }

        ModeleTache.Statut statut = ModeleTache.Statut.valueOf(champs[4]);

        return new ModeleTache(id, titre, priorite, echeance, statut);
    }
}
