package ca.inf1763.taskflow;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class TacheTest {

    @Test
    @DisplayName("Vérifier les valeurs par défaut d'une tâche")
    void testerValeursParDefaut() {
        // Arrange
        Tache tache = new Tache(1, "Réviser le cours");

        // Act et Assert
        assertAll(
            () -> assertEquals(1, tache.getId()),
            () -> assertEquals("Réviser le cours", tache.getTitre()),
            () -> assertEquals(Tache.Priorite.NORMALE, tache.getPriorite()),
            () -> assertEquals(Tache.Statut.A_FAIRE, tache.getStatut()),
            () -> assertNull(tache.getEcheance())
        );
    }

    @ParameterizedTest
    @CsvSource({
        "-1, true",
        "0, false",
        "1, false"
    })
    @DisplayName("Vérifier les limites de la date d'échéance")
    void testerLimitesEcheance(int decalage, boolean attendu) {
        // Arrange
        LocalDate echeance = LocalDate.now().plusDays(decalage);

        Tache tache = new Tache(
            1, "Travail à remettre",
            Tache.Priorite.NORMALE, echeance
        );

        // Act
        boolean resultat = tache.estEnRetard();

        // Assert
        assertEquals(attendu, resultat);
    }

    @ParameterizedTest
    @CsvSource({
        "0, false",
        "1, true",
        "2, true"
    })
    @DisplayName("Vérifier les limites de longueur du titre")
    void testerLimitesTitre(int longueur, boolean valide) {
        // Arrange
        String titre = "a".repeat(longueur);

        // Act et Assert
        if (valide) {
            Tache tache = new Tache(1, titre);
            assertEquals(titre, tache.getTitre());
        } else {
            assertThrows(
                IllegalArgumentException.class,
                () -> new Tache(1, titre)
            );
        }
    }

    @Test
    @DisplayName("Une tâche terminée ne doit pas être en retard")
    void testerTacheTerminee() {
        // Arrange
        Tache tache = new Tache(
            1, "Projet terminé",
            Tache.Priorite.NORMALE,
            LocalDate.now().minusDays(1),
            Tache.Statut.TERMINEE
        );

        // Act
        boolean resultat = tache.estEnRetard();

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche sans échéance ne doit pas être en retard")
    void testerTacheSansEcheance() {
        // Arrange
        Tache tache = new Tache(1, "Lire un document");

        // Act
        boolean resultat = tache.estEnRetard();

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche en cours avec une échéance dépassée est en retard")
    void testerTacheEnCoursEnRetard() {
        // Arrange
        Tache tache = new Tache(
            1, "Terminer le projet",
            Tache.Priorite.ELEVEE,
            LocalDate.now().minusDays(1),
            Tache.Statut.EN_COURS
        );

        // Act
        boolean resultat = tache.estEnRetard();

        // Assert
        assertTrue(resultat);
    }

    @Test
    @DisplayName("Refuser les valeurs invalides")
    void testerValeursInvalides() {
        // Arrange
        Tache tache = new Tache(1, "Tâche valide");

        // Act et Assert
        assertAll(
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> new Tache(2, null)
            ),
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> new Tache(2, "   ")
            ),
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> tache.setTitre("")
            ),
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> tache.setPriorite(null)
            ),
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> tache.setStatut(null)
            )
        );
    }

    @Test
    @DisplayName("Retirer une échéance supprime le retard")
    void testerRetraitEcheance() {
        // Arrange
        Tache tache = new Tache(
            1, "Faire un exercice",
            Tache.Priorite.NORMALE,
            LocalDate.now().minusDays(1)
        );

        // Act
        tache.retirerEcheance();

        // Assert
        assertAll(
            () -> assertNull(tache.getEcheance()),
            () -> assertFalse(tache.estEnRetard())
        );
    }
}