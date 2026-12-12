package ca.inf1763.taskflow;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Tests unitaires de SaisieUtilisateur")
class SaisieUtilisateurTest {

    @TempDir
    Path tempDir;

    private SaisieUtilisateur creerSaisie(String entree) {
        Scanner scanner = new Scanner(
            new ByteArrayInputStream(entree.getBytes(StandardCharsets.UTF_8)),
            StandardCharsets.UTF_8
        );
        return new SaisieUtilisateur(scanner, new VueConsole());
    }

    @Test
    @DisplayName("Ajouter des tâches de manière interactive avec titre, priorité et échéance")
    void ajouterTachesInteractives() {
        GestionnaireTaches gestionnaire = new GestionnaireTaches();

        Tache t1 = creerSaisie("\nCorriger bug\n").ajouterTacheTitreInteractive(gestionnaire);
        Tache t2 = creerSaisie("Prioritaire\ninvalide\n3\n").ajouterTachePrioriteInteractive(gestionnaire);
        Tache t3 = creerSaisie("Planifiée\n2026-02-30\n2026-12-31\n").ajouterTacheEcheanceInteractive(gestionnaire);
        Tache annulee = creerSaisie("annuler\n").ajouterTacheTitreInteractive(gestionnaire);

        assertAll(
            () -> assertNotNull(t1),
            () -> assertEquals("Corriger bug", t1.getTitre()),
            () -> assertNotNull(t2),
            () -> assertEquals(Tache.Priorite.ELEVEE, t2.getPriorite()),
            () -> assertNotNull(t3),
            () -> assertEquals(LocalDate.of(2026, 12, 31), t3.getEcheance()),
            () -> assertNull(annulee),
            () -> assertEquals(3, gestionnaire.getTaches().size())
        );
    }

    @Test
    @DisplayName("Modifier priorité, échéance, retirer échéance et marquer terminée de manière interactive")
    void modifierEtTerminerTacheInteractive() {
        GestionnaireTaches gestionnaire = new GestionnaireTaches();
        Tache tache = gestionnaire.ajouterTache("Tâche test");

        boolean prioriteOk = creerSaisie("1\n3\n").modifierPrioriteInteractive(gestionnaire);
        boolean echeanceOk = creerSaisie("1\n\n2026-12-28\n").modifierEcheanceInteractive(gestionnaire);
        boolean retraitOk = creerSaisie("1\n").retirerEcheanceInteractive(gestionnaire);
        boolean retraitDejaAbsent = creerSaisie("1\n").retirerEcheanceInteractive(gestionnaire);
        boolean termineeOk = creerSaisie("1\n").marquerTermineeInteractive(gestionnaire);
        boolean dejaTerminee = creerSaisie("1\n").marquerTermineeInteractive(gestionnaire);
        boolean idInvalide = creerSaisie("abc\n").marquerTermineeInteractive(gestionnaire);
        boolean idInconnu = creerSaisie("999\n").marquerTermineeInteractive(gestionnaire);

        assertAll(
            () -> assertTrue(prioriteOk),
            () -> assertEquals(Tache.Priorite.ELEVEE, tache.getPriorite()),
            () -> assertTrue(echeanceOk),
            () -> assertTrue(retraitOk),
            () -> assertTrue(retraitDejaAbsent),
            () -> assertNull(tache.getEcheance()),
            () -> assertTrue(termineeOk),
            () -> assertTrue(dejaTerminee),
            () -> assertEquals(Tache.Statut.TERMINEE, tache.getStatut()),
            () -> assertFalse(idInvalide),
            () -> assertFalse(idInconnu)
        );
    }

    @Test
    @DisplayName("Gérer proprement la fin de flux (EOF) sans lever NoSuchElementException")
    void gererFinDeFluxSansCrash() {
        GestionnaireTaches gestionnaire = new GestionnaireTaches();
        gestionnaire.ajouterTache("Existante");

        assertAll(
            () -> assertNull(creerSaisie("").ajouterTacheTitreInteractive(gestionnaire)),
            () -> assertNull(creerSaisie("Titre\n").ajouterTachePrioriteInteractive(gestionnaire)),
            () -> assertNull(creerSaisie("Titre\n").ajouterTacheEcheanceInteractive(gestionnaire)),
            () -> assertFalse(creerSaisie("").marquerTermineeInteractive(gestionnaire)),
            () -> assertFalse(creerSaisie("").exporterExcelInteractive(gestionnaire))
        );
    }

    @Test
    @DisplayName("Sauvegarder et exporter en Excel de manière interactive")
    void sauvegarderEtExporterExcelInteractive() {
        GestionnaireTaches gestionnaire = new GestionnaireTaches();
        gestionnaire.ajouterTache("Tâche à persister");

        Path csv = tempDir.resolve("taches.csv");
        Path xlsx = tempDir.resolve("taches.xlsx");

        boolean sauvegardeOk = creerSaisie("").sauvegarderInteractive(gestionnaire, new GestionnaireFichier(csv.toString()));
        boolean exportOk = creerSaisie(xlsx + "\n").exporterExcelInteractive(gestionnaire);
        boolean exportAnnule = creerSaisie("annuler\n").exporterExcelInteractive(gestionnaire);

        assertAll(
            () -> assertTrue(sauvegardeOk),
            () -> assertTrue(Files.exists(csv)),
            () -> assertTrue(exportOk),
            () -> assertTrue(Files.exists(xlsx)),
            () -> assertFalse(exportAnnule)
        );
    }
}
