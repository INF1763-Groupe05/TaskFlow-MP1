
package taskflow;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

public class Configuration {

    private final Properties proprietes = new Properties();

    // Utilisé par l'application : récupère les vraies valeurs du système.
    public Configuration() throws IOException {
        this(System.getenv(), System.getProperties());
    }

    // Utilisé par les tests : reçoit les valeurs sans modifier le système.
    Configuration(
            Map<String, String> variablesEnvironnement,
            Properties parametresJVM
    ) throws IOException {

        String environnement =
                variablesEnvironnement.getOrDefault("APP_ENV", "dev");

        chargerConfiguration(
                environnement,
                variablesEnvironnement,
                parametresJVM
        );
    }

    // Conservé pour les tests existants qui précisent directement l'environnement.
    Configuration(String environnement) throws IOException {
        chargerConfiguration(
                environnement,
                Map.of(),
                new Properties()
        );
    }

    private void chargerConfiguration(
            String environnement,
            Map<String, String> variablesEnvironnement,
            Properties parametresJVM
    ) throws IOException {

        if (!environnement.equals("dev")
                && !environnement.equals("test")
                && !environnement.equals("prod")) {
            throw new IllegalArgumentException(
                    "APP_ENV inconnu : " + environnement);
        }

        // 1. Charger la configuration de base.
        charger("application.properties");

        // 2. Remplacer avec la configuration de l'environnement.
        charger("application-" + environnement + ".properties");

        // 3. Appliquer les variables d'environnement.
        appliquerVariable(variablesEnvironnement,
                "TASKFLOW_DONNEES", "taskflow.donnees");
        appliquerVariable(variablesEnvironnement,
                "TASKFLOW_EXPORTS", "taskflow.exports");
        appliquerVariable(variablesEnvironnement,
                "RAPPORTS_URL", "rapports.url");
        appliquerVariable(variablesEnvironnement,
                "RAPPORTS_CLE", "rapports.cle");

        // 4. Appliquer les paramètres JVM, prioritaires.
        appliquerParametreJVM(parametresJVM, "taskflow.donnees");
        appliquerParametreJVM(parametresJVM, "taskflow.exports");
        appliquerParametreJVM(parametresJVM, "rapports.url");
        appliquerParametreJVM(parametresJVM, "rapports.cle");

        // Vérifier les paramètres obligatoires.
        verifierObligatoire("rapports.url");
        verifierObligatoire("rapports.cle");
    }

    private void charger(String nomFichier) throws IOException {
        try (InputStream fichier = getClass()
                .getClassLoader()
                .getResourceAsStream("config/" + nomFichier)) {

            if (fichier == null) {
                throw new IOException(
                        "Fichier de configuration introuvable : " + nomFichier);
            }

            proprietes.load(fichier);
        }
    }

    private void appliquerVariable(
            Map<String, String> variables,
            String variable,
            String propriete
    ) {
        String valeur = variables.get(variable);

        if (valeur != null) {
            proprietes.setProperty(propriete, valeur);
        }
    }

    private void appliquerParametreJVM(
            Properties parametres,
            String propriete
    ) {
        String valeur = parametres.getProperty(propriete);

        if (valeur != null) {
            proprietes.setProperty(propriete, valeur);
        }
    }

static void verifierValeurObligatoire(
        String propriete,
        String valeur
) {
    if (valeur == null || valeur.isBlank()) {
        if ("rapports.cle".equals(propriete)) {
            throw new IllegalStateException(
                    "Secret obligatoire manquant : definir "
                    + "la variable RAPPORTS_CLE "
                    + "ou le parametre JVM rapports.cle.");
        }

        throw new IllegalStateException(
                "Paramètre obligatoire manquant : " + propriete);
    }
}

    private void verifierObligatoire(String propriete) {
        verifierValeurObligatoire(
                propriete,
                proprietes.getProperty(propriete)
        );
    }

    public String get(String propriete) {
        return proprietes.getProperty(propriete);
    }

    public String getCleMasquee() {
        String cle = get("rapports.cle");

        if (cle.length() <= 4) {
            return "****";
        }

        return cle.substring(0, 4) + "****";
    }
}
