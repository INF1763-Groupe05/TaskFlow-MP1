
package taskflow;

// Tests développés avec l'aide de l'intelligence artificielle.

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationTest {

    @Test
    @DisplayName("Charger la configuration de développement")
    void chargerConfigurationDev() throws Exception {
        Configuration config = new Configuration("dev");

        assertEquals(
                "https://dev-rapports.exemple.ca/api",
                config.get("rapports.url")
        );
    }

    @Test
    @DisplayName("Charger la configuration de test")
    void chargerConfigurationTest() throws Exception {
        Configuration config = new Configuration("test");

        assertEquals(
                "https://test-rapports.exemple.ca/api",
                config.get("rapports.url")
        );
    }

    @Test
    @DisplayName("Charger la configuration de production")
    void chargerConfigurationProd() throws Exception {
        Configuration config = new Configuration("prod");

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
                () -> new Configuration("inconnu")
        );
    }

    @Test
    @DisplayName("Masquer la clé d'accès")
    void masquerCleAcces() throws Exception {
        Configuration config = new Configuration("dev");

        assertEquals("DEV1****", config.getCleMasquee());
    }

    @Test
    @DisplayName("Ne pas afficher la clé complète")
    void nePasAfficherCleComplete() throws Exception {
        Configuration config = new Configuration("dev");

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
