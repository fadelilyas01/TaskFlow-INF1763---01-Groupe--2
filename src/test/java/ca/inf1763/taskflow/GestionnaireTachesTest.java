package ca.inf1763.taskflow;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Tests unitaires de GestionnaireTaches")
class GestionnaireTachesTest {

    private GestionnaireTaches gestionnaire;

    @BeforeEach
    void initialiser() {
        gestionnaire = new GestionnaireTaches();
    }

    @Test
    @DisplayName("Ajouter une tâche avec titre seul applique les valeurs par défaut et incrémente l'identifiant")
    void ajouterTacheAvecTitreSeulAppliqueValeursParDefaut() {
        // Arrange
        String titre = "  Vérifier les sauvegardes  ";

        // Act
        Tache tache = gestionnaire.ajouterTache(titre);

        // Assert
        assertAll(
            () -> assertEquals(1, tache.getId()),
            () -> assertEquals("Vérifier les sauvegardes", tache.getTitre()),
            () -> assertEquals(Tache.Priorite.NORMALE, tache.getPriorite()),
            () -> assertNull(tache.getEcheance()),
            () -> assertEquals(Tache.Statut.A_FAIRE, tache.getStatut()),
            () -> assertEquals(2, gestionnaire.getProchainId()),
            () -> assertEquals(1, gestionnaire.getTaches().size())
        );
    }

    @Test
    @DisplayName("Ajouter des tâches avec priorité et échéance conserve tous les attributs")
    void ajouterTachesAvecPrioriteEtEcheance() {
        // Arrange
        LocalDate echeance = LocalDate.of(2026, 12, 20);

        // Act
        Tache tachePriorite = gestionnaire.ajouterTache("Corriger ticket urgent", Tache.Priorite.ELEVEE);
        Tache tacheEcheance = gestionnaire.ajouterTache("Préparer rapport", echeance);
        Tache tacheComplete = gestionnaire.ajouterTache("Mettre à jour serveur", Tache.Priorite.BASSE, echeance);

        // Assert
        assertAll(
            () -> assertEquals(1, tachePriorite.getId()),
            () -> assertEquals(Tache.Priorite.ELEVEE, tachePriorite.getPriorite()),
            () -> assertNull(tachePriorite.getEcheance()),
            () -> assertEquals(2, tacheEcheance.getId()),
            () -> assertEquals(Tache.Priorite.NORMALE, tacheEcheance.getPriorite()),
            () -> assertEquals(echeance, tacheEcheance.getEcheance()),
            () -> assertEquals(3, tacheComplete.getId()),
            () -> assertEquals(Tache.Priorite.BASSE, tacheComplete.getPriorite()),
            () -> assertEquals(echeance, tacheComplete.getEcheance())
        );
    }

    @Test
    @DisplayName("Refuser l'ajout d'une tâche dont le titre est nul, vide ou composé d'espaces")
    void ajouterTacheTitreInvalideLeveException() {
        // Arrange / Act / Assert
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouterTache(null)),
            () -> assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouterTache("")),
            () -> assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouterTache("   "))
        );
        assertTrue(gestionnaire.getTaches().isEmpty());
        assertEquals(1, gestionnaire.getProchainId());
    }

    @Test
    @DisplayName("Marquer une tâche comme terminée retourne SUCCES, puis DEJA_TERMINEE, et INTROUVABLE si absente")
    void marquerTermineeGereLesTroisCas() {
        // Arrange
        LocalDate echeance = LocalDate.of(2026, 12, 15);
        Tache tache = gestionnaire.ajouterTache("Installer correctif", Tache.Priorite.ELEVEE, echeance);

        // Act
        GestionnaireTaches.ResultatMarquageTerminee premierAppel = gestionnaire.marquerTerminee(tache.getId());
        GestionnaireTaches.ResultatMarquageTerminee secondAppel = gestionnaire.marquerTerminee(tache.getId());
        GestionnaireTaches.ResultatMarquageTerminee introuvable = gestionnaire.marquerTerminee(999);

        // Assert
        assertAll(
            () -> assertEquals(GestionnaireTaches.ResultatMarquageTerminee.SUCCES, premierAppel),
            () -> assertEquals(GestionnaireTaches.ResultatMarquageTerminee.DEJA_TERMINEE, secondAppel),
            () -> assertEquals(GestionnaireTaches.ResultatMarquageTerminee.INTROUVABLE, introuvable),
            () -> assertEquals(Tache.Statut.TERMINEE, tache.getStatut()),
            () -> assertEquals("Installer correctif", tache.getTitre()),
            () -> assertEquals(Tache.Priorite.ELEVEE, tache.getPriorite()),
            () -> assertEquals(echeance, tache.getEcheance())
        );
    }

    @Test
    @DisplayName("Modifier la priorité met à jour la tâche existante et retourne false pour un identifiant inconnu")
    void modifierPrioriteExistanteEtInexistante() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("Analyser journaux");

        // Act
        boolean resultatExistant = gestionnaire.modifierPriorite(tache.getId(), Tache.Priorite.ELEVEE);
        boolean resultatInexistant = gestionnaire.modifierPriorite(404, Tache.Priorite.BASSE);

        // Assert
        assertAll(
            () -> assertTrue(resultatExistant),
            () -> assertFalse(resultatInexistant),
            () -> assertEquals(Tache.Priorite.ELEVEE, tache.getPriorite())
        );
    }

    @Test
    @DisplayName("Modifier puis retirer l'échéance met à jour la tâche sans impacter les autres")
    void modifierEtRetirerEcheance() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("Planifier déploiement");
        LocalDate nouvelleDate = LocalDate.of(2026, 12, 24);

        // Act
        boolean modifOk = gestionnaire.modifierEcheance(tache.getId(), nouvelleDate);
        LocalDate dateApresModif = tache.getEcheance();
        boolean retraitOk = gestionnaire.retirerEcheance(tache.getId());
        boolean modifInconnue = gestionnaire.modifierEcheance(999, nouvelleDate);
        boolean retraitInconnu = gestionnaire.retirerEcheance(999);

        // Assert
        assertAll(
            () -> assertTrue(modifOk),
            () -> assertEquals(nouvelleDate, dateApresModif),
            () -> assertTrue(retraitOk),
            () -> assertNull(tache.getEcheance()),
            () -> assertFalse(modifInconnue),
            () -> assertFalse(retraitInconnu)
        );
    }

    @Test
    @DisplayName("Valider une tâche existante retourne la tâche ou lève une exception si l'identifiant est inconnu")
    void validerTacheExistanteEtIdentifiantInconnu() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("Documenter API");

        // Act
        Tache trouvee = gestionnaire.validerTacheExistante(tache.getId());

        // Assert
        assertNotNull(trouvee);
        assertEquals(tache.getId(), trouvee.getId());
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.validerTacheExistante(999));
    }

    @Test
    @DisplayName("Continuité des identifiants après ajout de tâches existantes non consécutives")
    void continuiteDesIdentifiantsApresRechargement() {
        // Arrange
        Tache tache2 = new Tache(2, "Tâche rechargée 2");
        Tache tache10 = new Tache(10, "Tâche rechargée 10");

        // Act
        gestionnaire.ajouterTacheExistante(tache2);
        gestionnaire.ajouterTacheExistante(tache10);
        gestionnaire.setProchainId(3);
        gestionnaire.recalculerProchainId();
        Tache nouvelleTache = gestionnaire.ajouterTache("Nouvelle tâche après rechargement");

        // Assert
        assertAll(
            () -> assertEquals(11, nouvelleTache.getId()),
            () -> assertEquals(12, gestionnaire.getProchainId()),
            () -> assertEquals(3, gestionnaire.getTaches().size())
        );
    }

    @Test
    @DisplayName("Refuser les paramètres nuls dans les méthodes de gestion et de persistance")
    void parametresNulsLeventIllegalArgumentException() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("Tâche de référence");

        // Act / Assert
        assertAll(
            () -> assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.modifierPriorite(tache.getId(), null)),
            () -> assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.modifierEcheance(tache.getId(), null)),
            () -> assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.ajouterTacheExistante(null)),
            () -> assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.sauvegarder(null)),
            () -> assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.chargerAutomatiquement(null))
        );
    }

    @Test
    @DisplayName("Vider le gestionnaire réinitialise la liste et le compteur, et getTaches retourne une vue non modifiable")
    void viderEtImmutabiliteDeLaVue() {
        // Arrange
        gestionnaire.ajouterTache("Tâche temporaire");
        List<Tache> vue = gestionnaire.getTaches();

        // Act
        gestionnaire.vider();

        // Assert
        assertAll(
            () -> assertThrows(UnsupportedOperationException.class, () -> vue.add(new Tache(99, "Interdite"))),
            () -> assertTrue(gestionnaire.getTaches().isEmpty()),
            () -> assertEquals(1, gestionnaire.getProchainId())
        );
    }

    @Test
    @DisplayName("Refuser l'ajout d'une tâche existante dont l'identifiant est déjà présent")
    void ajouterTacheExistanteDoublonLeveException() {
        gestionnaire.ajouterTacheExistante(new Tache(5, "Première"));
        assertThrows(IllegalArgumentException.class,
            () -> gestionnaire.ajouterTacheExistante(new Tache(5, "Doublon")));
    }
}
