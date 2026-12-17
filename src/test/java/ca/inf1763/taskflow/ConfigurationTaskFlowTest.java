package ca.inf1763.taskflow;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Tests unitaires de ConfigurationTaskFlow (multi-environnements et secrets)")
class ConfigurationTaskFlowTest {

    @Test
    @DisplayName("Utiliser l'environnement dev par défaut lorsque APP_ENV n'est pas défini")
    void utiliserEnvironnementDevParDefaut() {
        Map<String, String> env = Map.of("RAPPORTS_CLE", "cle-locale-dev-1234");
        Properties props = new Properties();

        ConfigurationTaskFlow config = ConfigurationTaskFlow.charger(env, props);

        assertAll(
            () -> assertEquals("dev", config.getEnvironnement()),
            () -> assertEquals("data/taches.csv", config.getCheminDonnees()),
            () -> assertEquals("data", config.getDossierExports()),
            () -> assertEquals("http://localhost:8080/dev/rapports", config.getRapportsUrl()),
            () -> assertEquals("cle-****", config.getRapportsCleMasquee())
        );
    }

    @ParameterizedTest(name = "APP_ENV={0} -> rapports.url={1}")
    @CsvSource({
        "dev, http://localhost:8080/dev/rapports",
        "test, http://test.rapports.taskflow.local/rapports",
        "prod, https://rapports.taskflow.ca/api/rapports"
    })
    @DisplayName("Charger le fichier d'environnement qui remplace la valeur de base")
    void fichierEnvironnementRemplaceBase(String nomEnv, String urlAttendue) {
        Map<String, String> env = Map.of(
            "APP_ENV", nomEnv,
            "RAPPORTS_CLE", "secret-valide-9999"
        );

        ConfigurationTaskFlow config = ConfigurationTaskFlow.charger(env, new Properties());

        assertAll(
            () -> assertEquals(nomEnv, config.getEnvironnement()),
            () -> assertEquals(urlAttendue, config.getRapportsUrl()),
            () -> assertEquals("data/taches.csv", config.getCheminDonnees()),
            () -> assertEquals("data", config.getDossierExports())
        );
    }

    @Test
    @DisplayName("Respecter strictement l'ordre de priorité : -D > variable d'environnement > fichier env > base")
    void respecterOrdrePrioriteStrict() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_ENV", "prod");
        env.put("TASKFLOW_DONNEES", "/env/taches.csv");
        env.put("TASKFLOW_EXPORTS", "/env/exports");
        env.put("RAPPORTS_URL", "https://env.example.org/rapports");
        env.put("RAPPORTS_CLE", "cle-depuis-env");

        Properties props = new Properties();
        props.setProperty("taskflow.donnees", "/sys/taches.csv");
        props.setProperty("rapports.url", "https://sys.example.org/rapports");
        props.setProperty("rapports.cle", "cle-depuis-sys");

        ConfigurationTaskFlow config = ConfigurationTaskFlow.charger(env, props);

        assertAll(
            () -> assertEquals("prod", config.getEnvironnement()),
            () -> assertEquals("/sys/taches.csv", config.getCheminDonnees()),
            () -> assertEquals("/env/exports", config.getDossierExports()),
            () -> assertEquals("https://sys.example.org/rapports", config.getRapportsUrl()),
            () -> assertEquals("cle-depuis-sys", config.getRapportsCle()),
            () -> assertTrue(config.getCheminExportExcelParDefaut().endsWith("taches.xlsx"))
        );
    }

    @Test
    @DisplayName("Refuser le démarrage si la clé secrète RAPPORTS_CLE est absente ou vide")
    void refuserSecretManquantOuVide() {
        IllegalStateException exAbsente = assertThrows(
            IllegalStateException.class,
            () -> ConfigurationTaskFlow.charger(Map.of("APP_ENV", "dev"), new Properties())
        );

        IllegalStateException exVide = assertThrows(
            IllegalStateException.class,
            () -> ConfigurationTaskFlow.charger(Map.of("APP_ENV", "dev", "RAPPORTS_CLE", "   "), new Properties())
        );

        assertAll(
            () -> assertTrue(exAbsente.getMessage().contains("RAPPORTS_CLE")),
            () -> assertTrue(exVide.getMessage().contains("RAPPORTS_CLE"))
        );
    }

    @Test
    @DisplayName("Refuser le démarrage si l'environnement APP_ENV est inconnu")
    void refuserEnvironnementInconnu() {
        Map<String, String> env = Map.of(
            "APP_ENV", "staging",
            "RAPPORTS_CLE", "secret-1234"
        );

        IllegalStateException ex = assertThrows(
            IllegalStateException.class,
            () -> ConfigurationTaskFlow.charger(env, new Properties())
        );

        assertAll(
            () -> assertTrue(ex.getMessage().contains("APP_ENV")),
            () -> assertTrue(ex.getMessage().contains("staging"))
        );
    }

    @Test
    @DisplayName("Permettre la surcharge de l'environnement via -Dapp.env et masquer la clé dans toString")
    void surchargerEnvironnementParProprieteSystemeEtMasquerSecret() {
        Map<String, String> env = Map.of(
            "APP_ENV", "dev",
            "RAPPORTS_CLE", "super-secret-confidentiel"
        );
        Properties props = new Properties();
        props.setProperty("app.env", "test");

        ConfigurationTaskFlow config = ConfigurationTaskFlow.charger(env, props);

        assertAll(
            () -> assertEquals("test", config.getEnvironnement()),
            () -> assertEquals("http://test.rapports.taskflow.local/rapports", config.getRapportsUrl()),
            () -> assertFalse(config.toString().contains("super-secret-confidentiel")),
            () -> assertTrue(config.toString().contains("supe****"))
        );
    }
}
