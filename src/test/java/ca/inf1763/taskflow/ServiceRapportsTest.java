package ca.inf1763.taskflow;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Tests unitaires de ServiceRapports (US-15)")
class ServiceRapportsTest {

    private ServiceRapports serviceRapports;

    @BeforeEach
    void initialiser() {
        serviceRapports = new ServiceRapports();
    }

    @Test
    @DisplayName("Calculer le résumé compte correctement chaque statut et les tâches en retard")
    void calculerResumeCompteStatutsEtRetards() {
        // Arrange
        LocalDate hier = LocalDate.now().minusDays(1);
        LocalDate demain = LocalDate.now().plusDays(1);
        List<Tache> taches = List.of(
            new Tache(1, "Tâche en retard à faire", Tache.Priorite.ELEVEE, hier, Tache.Statut.A_FAIRE),
            new Tache(2, "Tâche à temps à faire", Tache.Priorite.NORMALE, demain, Tache.Statut.A_FAIRE),
            new Tache(3, "Tâche en cours en retard", Tache.Priorite.ELEVEE, hier, Tache.Statut.EN_COURS),
            new Tache(4, "Tâche terminée passée", Tache.Priorite.BASSE, hier, Tache.Statut.TERMINEE),
            new Tache(5, "Tâche sans échéance", Tache.Priorite.NORMALE, null, Tache.Statut.A_FAIRE)
        );

        // Act
        ServiceRapports.ResumeTaches resume = serviceRapports.calculerResume(taches);

        // Assert
        assertAll(
            () -> assertEquals(3, resume.aFaire()),
            () -> assertEquals(1, resume.enCours()),
            () -> assertEquals(1, resume.terminees()),
            () -> assertEquals(2, resume.enRetard()),
            () -> assertEquals(5, resume.total())
        );
    }

    @Test
    @DisplayName("Calculer le résumé sur une liste vide retourne des compteurs à zéro")
    void calculerResumeListeVide() {
        // Arrange
        List<Tache> vide = Collections.emptyList();

        // Act
        ServiceRapports.ResumeTaches resume = serviceRapports.calculerResume(vide);

        // Assert
        assertAll(
            () -> assertEquals(0, resume.aFaire()),
            () -> assertEquals(0, resume.enCours()),
            () -> assertEquals(0, resume.terminees()),
            () -> assertEquals(0, resume.enRetard()),
            () -> assertEquals(0, resume.total())
        );
    }

    @Test
    @DisplayName("Masquer la clé conserve uniquement les 4 premiers caractères suivis de ****")
    void masquerCleConserveQuatrePremiersCaracteres() {
        // Arrange
        String cleLongue = "abcd1234567890";
        String cleCourte = "ab";

        // Act
        String resultatLongue = ServiceRapports.masquerCle(cleLongue);
        String resultatCourte = ServiceRapports.masquerCle(cleCourte);

        // Assert
        assertAll(
            () -> assertEquals("abcd****", resultatLongue),
            () -> assertFalse(resultatLongue.contains("1234567890")),
            () -> assertEquals("****", resultatCourte)
        );
    }

    @Test
    @DisplayName("Simuler l'envoi du rapport retourne le résumé, l'URL configurée et la clé masquée")
    void simulerEnvoiRapportSansExposerSecret() {
        // Arrange
        List<Tache> taches = List.of(
            new Tache(1, "Corriger incident", Tache.Priorite.ELEVEE, LocalDate.now().minusDays(2), Tache.Statut.EN_COURS)
        );
        String url = "https://rapports.taskflow.test/api/v1";
        String secret = "tfk_secret_non_expose_9999";

        // Act
        ServiceRapports.ResultatRapportSimule resultat = serviceRapports.simulerEnvoiRapport(taches, url, secret);

        // Assert
        assertAll(
            () -> assertEquals(url, resultat.urlService()),
            () -> assertEquals("tfk_****", resultat.cleMasquee()),
            () -> assertFalse(resultat.cleMasquee().contains("secret_non_expose")),
            () -> assertEquals(1, resultat.resume().enCours()),
            () -> assertEquals(1, resultat.resume().enRetard()),
            () -> assertEquals(1, resultat.resume().total())
        );
    }

    @Test
    @DisplayName("Refuser les paramètres nuls ou vides lors du calcul et de la simulation")
    void refuserParametresInvalides() {
        // Arrange
        List<Tache> vide = Collections.emptyList();

        // Act / Assert
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> serviceRapports.calculerResume(null)),
            () -> assertThrows(IllegalArgumentException.class, () -> ServiceRapports.masquerCle(null)),
            () -> assertThrows(IllegalArgumentException.class, () -> ServiceRapports.masquerCle("   ")),
            () -> assertThrows(IllegalArgumentException.class,
                () -> serviceRapports.simulerEnvoiRapport(vide, "", "abcd1234")),
            () -> assertThrows(IllegalArgumentException.class,
                () -> serviceRapports.simulerEnvoiRapport(vide, "https://exemple.test", ""))
        );
    }

    @Test
    @DisplayName("Résoudre la configuration respecte la priorité -D > variable d'environnement > défaut")
    void resoudreConfigurationRespectePriorite() {
        // Arrange
        Map<String, String> env = Map.of(
            ServiceRapports.ENV_URL, "https://env.rapports.local",
            ServiceRapports.ENV_CLE, "env_cle_1234"
        );
        Properties props = new Properties();
        props.setProperty(ServiceRapports.PROPRIETE_URL, "https://prop.rapports.local");
        props.setProperty(ServiceRapports.PROPRIETE_CLE, "prop_cle_5678");

        // Act / Assert
        assertAll(
            () -> assertEquals("https://prop.rapports.local", ServiceRapports.resoudreUrlRapports(env, props)),
            () -> assertEquals("https://env.rapports.local", ServiceRapports.resoudreUrlRapports(env, new Properties())),
            () -> assertEquals(ServiceRapports.URL_PAR_DEFAUT, ServiceRapports.resoudreUrlRapports(Map.of(), new Properties())),
            () -> assertEquals("prop_cle_5678", ServiceRapports.resoudreCleRapports(env, props)),
            () -> assertEquals("env_cle_1234", ServiceRapports.resoudreCleRapports(env, new Properties())),
            () -> assertNull(ServiceRapports.resoudreCleRapports(Map.of(), new Properties()))
        );
    }
}
