
package taskflow;

// Tests développés avec l'aide de l'intelligence artificielle.

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationB5Test {

    private static String valeurFictive() {
        return "B5-" + "donnee-de-test";
    }

    @Test
    @DisplayName("Utiliser dev comme environnement par défaut")
    void environnementParDefautEstDev() throws Exception {
        Configuration config = new Configuration(
                Map.of("RAPPORTS_CLE", valeurFictive()),
                new Properties()
        );

        assertEquals(
                "https://dev-rapports.exemple.ca/api",
                config.get("rapports.url")
        );
    }

    @Test
    @DisplayName("Les valeurs de l'environnement remplacent celles de base")
    void configurationEnvironnementRemplaceBase() throws Exception {
        Configuration config = new Configuration(
                Map.of(
                        "APP_ENV", "test",
                        "RAPPORTS_CLE", valeurFictive()
                ),
                new Properties()
        );

        assertEquals(
                "target/test-data/taches.txt",
                config.get("taskflow.donnees")
        );
    }

    @Test
    @DisplayName("Les paramètres JVM sont prioritaires sur les variables d'environnement")
    void prioriteDesParametresRespectee() throws Exception {

        Map<String, String> variables = Map.of(
                "APP_ENV", "dev",
                "TASKFLOW_DONNEES", "chemin-environnement.txt",
                "RAPPORTS_CLE", valeurFictive()
        );

        Properties parametresJVM = new Properties();
        parametresJVM.setProperty(
                "taskflow.donnees",
                "chemin-jvm.txt"
        );

        Configuration config = new Configuration(
                variables,
                parametresJVM
        );

        assertEquals(
                "chemin-jvm.txt",
                config.get("taskflow.donnees")
        );
    }

    @Test
    @DisplayName("Refuser une configuration avec un secret vide")
    void refuserConfigurationSansSecret() {

        Properties parametresJVM = new Properties();
        parametresJVM.setProperty("rapports.cle", "");

        assertThrows(
                IllegalStateException.class,
                () -> new Configuration(
                        Map.of("RAPPORTS_CLE", valeurFictive()),
                        parametresJVM
                )
        );
    }

    @Test
    @DisplayName("Refuser un démarrage sans secret dans chaque environnement")
    void refuserSecretReellementAbsent() {

        for (String environnement : new String[]{
                "dev", "test", "prod"
        }) {
            IllegalStateException erreur = assertThrows(
                    IllegalStateException.class,
                    () -> new Configuration(
                            Map.of("APP_ENV", environnement),
                            new Properties()
                    )
            );

            assertTrue(
                    erreur.getMessage().contains("RAPPORTS_CLE")
            );
        }
    }

    @Test
    @DisplayName("Accepter un secret fourni par une variable d'environnement")
    void accepterSecretEnvironnement() throws Exception {

        Configuration config = new Configuration(
                Map.of("RAPPORTS_CLE", valeurFictive()),
                new Properties()
        );

        assertEquals(
                valeurFictive(),
                config.get("rapports.cle")
        );
    }

    @Test
    @DisplayName("Accepter un secret fourni par un paramètre JVM")
    void accepterSecretJVM() throws Exception {

        Properties parametresJVM = new Properties();
        parametresJVM.setProperty(
                "rapports.cle",
                valeurFictive()
        );

        Configuration config = new Configuration(
                Map.of(),
                parametresJVM
        );

        assertEquals(
                valeurFictive(),
                config.get("rapports.cle")
        );
    }

    @Test
    @DisplayName("Le secret JVM est prioritaire sur le secret d'environnement")
    void prioriteSecretJVM() throws Exception {

        String valeurJVM = valeurFictive() + "-jvm";

        Properties parametresJVM = new Properties();
        parametresJVM.setProperty(
                "rapports.cle",
                valeurJVM
        );

        Configuration config = new Configuration(
                Map.of("RAPPORTS_CLE", valeurFictive()),
                parametresJVM
        );

        assertEquals(
                valeurJVM,
                config.get("rapports.cle")
        );
    }
}
