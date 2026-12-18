
package taskflow;

// Tests développés avec l'aide de l'intelligence artificielle.

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationTest {

    // Valeur fictive construite uniquement pour les tests.
    private static String valeurFictive() {
        return "DEV1" + "-donnee-de-test";
    }

    private Configuration configurationPourTest(
            String environnement
    ) throws IOException {

        return new Configuration(
                Map.of(
                        "APP_ENV", environnement,
                        "RAPPORTS_CLE", valeurFictive()
                ),
                new Properties()
        );
    }

    @Test
    @DisplayName("Charger la configuration de développement")
    void chargerConfigurationDev() throws Exception {
        Configuration config = configurationPourTest("dev");

        assertEquals(
                "https://dev-rapports.exemple.ca/api",
                config.get("rapports.url")
        );
    }

    @Test
    @DisplayName("Charger la configuration de test")
    void chargerConfigurationTest() throws Exception {
        Configuration config = configurationPourTest("test");

        assertEquals(
                "https://test-rapports.exemple.ca/api",
                config.get("rapports.url")
        );
    }

    @Test
    @DisplayName("Charger la configuration de production")
    void chargerConfigurationProd() throws Exception {
        Configuration config = configurationPourTest("prod");

        assertEquals(
                "https://rapports.exemple.ca/api",
                config.get("rapports.url")
        );
    }

    @Test
    @DisplayName("Refuser un environnement inconnu")
    void refuserEnvironnementInconnu() {
        assertThrows(
                IllegalArgumentException.class,
                () -> configurationPourTest("inconnu")
        );
    }

    @Test
    @DisplayName("Masquer la clé d'accès")
    void masquerCleAcces() throws Exception {
        Configuration config = configurationPourTest("dev");

        assertEquals("DEV1****", config.getCleMasquee());
    }

    @Test
    @DisplayName("Ne pas afficher la clé complète")
    void nePasAfficherCleComplete() throws Exception {
        Configuration config = configurationPourTest("dev");

        assertNotEquals(
                config.get("rapports.cle"),
                config.getCleMasquee()
        );
    }

    @Test
    @DisplayName("Refuser une clé absente")
    void refuserCleAbsente() {
        assertThrows(
                IllegalStateException.class,
                () -> Configuration.verifierValeurObligatoire(
                        "rapports.cle", null)
        );
    }

    @Test
    @DisplayName("Refuser une clé vide")
    void refuserCleVide() {
        assertThrows(
                IllegalStateException.class,
                () -> Configuration.verifierValeurObligatoire(
                        "rapports.cle", "")
        );
    }
}
