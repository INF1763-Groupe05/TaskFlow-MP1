
package taskflow;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Configuration {

    private final Properties proprietes = new Properties();

    public Configuration() throws IOException {
    this(System.getenv().getOrDefault("APP_ENV", "dev"));
}

        Configuration(String environnement) throws IOException {

        if (!environnement.equals("dev")
                && !environnement.equals("test")
                && !environnement.equals("prod")) {
            throw new IllegalArgumentException(
                    "APP_ENV inconnu : " + environnement);
        }

        // Charger la configuration de base.
        charger("application.properties");

        // Charger la configuration de l'environnement.
        charger("application-" + environnement + ".properties");

        // Appliquer les variables d'environnement.
        appliquerVariable("TASKFLOW_DONNEES", "taskflow.donnees");
        appliquerVariable("TASKFLOW_EXPORTS", "taskflow.exports");
        appliquerVariable("RAPPORTS_URL", "rapports.url");
        appliquerVariable("RAPPORTS_CLE", "rapports.cle");

        // Appliquer les paramètres de la JVM (-D).
        appliquerParametreJVM("taskflow.donnees");
        appliquerParametreJVM("taskflow.exports");
        appliquerParametreJVM("rapports.url");
        appliquerParametreJVM("rapports.cle");

        // Vérifier les paramètres obligatoires.
        verifierObligatoire("rapports.url");
        verifierObligatoire("rapports.cle");
    }

    private void charger(String nomFichier) throws IOException {
        try (InputStream fichier = getClass()
                .getClassLoader()
                .getResourceAsStream(nomFichier)) {

            if (fichier == null) {
                throw new IOException(
                        "Fichier de configuration introuvable : " + nomFichier);
            }

            proprietes.load(fichier);
        }
    }

    private void appliquerVariable(String variable, String propriete) {
        String valeur = System.getenv(variable);

        if (valeur != null) {
            proprietes.setProperty(propriete, valeur);
        }
    }

    private void appliquerParametreJVM(String propriete) {
        String valeur = System.getProperty(propriete);

        if (valeur != null) {
            proprietes.setProperty(propriete, valeur);
        }
    }

    static void verifierValeurObligatoire(String propriete, String valeur) {
        if (valeur == null || valeur.isBlank()) {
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
