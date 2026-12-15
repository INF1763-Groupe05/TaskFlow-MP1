
package taskflow;

// Tests développés avec l'aide de l'intelligence artificielle.

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationB5Test {

    @Test
    @DisplayName("Utiliser dev comme environnement par défaut")
    void environnementParDefautEstDev() throws Exception {
        Configuration config = new Configuration(
                Map.of(),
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
                Map.of("APP_ENV", "test"),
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
                "TASKFLOW_DONNEES", "chemin-environnement.txt"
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
    @DisplayName("Refuser une configuration sans secret")
    void refuserConfigurationSansSecret() {

        Properties parametresJVM = new Properties();
        parametresJVM.setProperty("rapports.cle", "");

        assertThrows(
                IllegalStateException.class,
                () -> new Configuration(Map.of(), parametresJVM)
        );
    }
}
