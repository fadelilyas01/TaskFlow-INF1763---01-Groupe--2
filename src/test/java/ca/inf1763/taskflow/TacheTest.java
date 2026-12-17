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

    @Test
    @DisplayName("Refuser un identifiant nul ou négatif")
    void testerIdentifiantInvalide() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> new Tache(0, "Tâche invalide")),
            () -> assertThrows(IllegalArgumentException.class, () -> new Tache(-5, "Tâche négative"))
        );
    }

    @Test
    @DisplayName("Priorite.fromString reconnaît les chiffres, les libellés accentués et rejette les valeurs inconnues")
    void testerPrioriteFromString() {
        assertAll(
            () -> assertEquals(Tache.Priorite.NORMALE, Tache.Priorite.fromString(null)),
            () -> assertEquals(Tache.Priorite.NORMALE, Tache.Priorite.fromString("   ")),
            () -> assertEquals(Tache.Priorite.BASSE, Tache.Priorite.fromString("1")),
            () -> assertEquals(Tache.Priorite.BASSE, Tache.Priorite.fromString("basse")),
            () -> assertEquals(Tache.Priorite.NORMALE, Tache.Priorite.fromString("2")),
            () -> assertEquals(Tache.Priorite.NORMALE, Tache.Priorite.fromString("Normale")),
            () -> assertEquals(Tache.Priorite.ELEVEE, Tache.Priorite.fromString("3")),
            () -> assertEquals(Tache.Priorite.ELEVEE, Tache.Priorite.fromString("Élevée")),
            () -> assertEquals(Tache.Priorite.ELEVEE, Tache.Priorite.fromString("eleve")),
            () -> assertThrows(IllegalArgumentException.class, () -> Tache.Priorite.fromString("URGENTE"))
        );
    }

    @Test
    @DisplayName("Statut.fromString reconnaît les statuts valides et rejette les valeurs inconnues")
    void testerStatutFromString() {
        assertAll(
            () -> assertEquals(Tache.Statut.A_FAIRE, Tache.Statut.fromString(null)),
            () -> assertEquals(Tache.Statut.A_FAIRE, Tache.Statut.fromString("")),
            () -> assertEquals(Tache.Statut.A_FAIRE, Tache.Statut.fromString("À faire")),
            () -> assertEquals(Tache.Statut.A_FAIRE, Tache.Statut.fromString("A_FAIRE")),
            () -> assertEquals(Tache.Statut.EN_COURS, Tache.Statut.fromString("en cours")),
            () -> assertEquals(Tache.Statut.EN_COURS, Tache.Statut.fromString("EN_COURS")),
            () -> assertEquals(Tache.Statut.TERMINEE, Tache.Statut.fromString("Terminée")),
            () -> assertEquals(Tache.Statut.TERMINEE, Tache.Statut.fromString("termine")),
            () -> assertThrows(IllegalArgumentException.class, () -> Tache.Statut.fromString("ANNULEE"))
        );
    }

    @Test
    @DisplayName("equals, hashCode et toString respectent l'identité par identifiant")
    void testerEqualsHashCodeEtToString() {
        Tache t1 = new Tache(1, "Titre A");
        Tache t1Bis = new Tache(1, "Titre B");
        Tache t2 = new Tache(2, "Titre A");

        assertAll(
            () -> assertEquals(t1, t1),
            () -> assertEquals(t1, t1Bis),
            () -> assertEquals(t1.hashCode(), t1Bis.hashCode()),
            () -> assertNotEquals(t1, t2),
            () -> assertNotEquals(t1, "pas une tâche"),
            () -> assertTrue(t1.toString().contains("#1")),
            () -> assertTrue(t1.toString().contains("aucune"))
        );
    }

    @Test
    @DisplayName("Refuser un titre contenant un saut de ligne afin d'éviter la corruption du CSV")
    void testerRefusTitreAvecSautDeLigne() {
        Tache tache = new Tache(1, "Titre valide");

        assertAll(
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> new Tache(2, "Ligne 1\nLigne 2")
            ),
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> new Tache(3, "Ligne 1\r\nLigne 2")
            ),
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> tache.setTitre("Titre\ninterdit")
            )
        );
    }
}