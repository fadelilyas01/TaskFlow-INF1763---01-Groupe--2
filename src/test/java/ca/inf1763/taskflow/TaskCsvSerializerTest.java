package ca.inf1763.taskflow;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Tests unitaires de TaskCsvSerializer")
class TaskCsvSerializerTest {

    @Test
    @DisplayName("Sérialiser puis désérialiser une tâche complète avec guillemets et virgules")
    void serialiserEtDeserialiserTacheAvecCaracteresSpeciaux() throws FichierCorrompuException {
        Tache originale = new Tache(
            7,
            "Corriger \"bug\", urgent",
            Tache.Priorite.ELEVEE,
            LocalDate.of(2026, 12, 18),
            Tache.Statut.EN_COURS
        );

        String ligne = TaskCsvSerializer.tacheVersLigneCsv(originale);
        Set<Integer> idsVus = new HashSet<>();
        Tache relue = TaskCsvSerializer.parserLigneVersTache(ligne, 2, "taches.csv", idsVus);

        assertAll(
            () -> assertEquals("7,\"Corriger \"\"bug\"\", urgent\",ELEVEE,2026-12-18,EN_COURS", ligne),
            () -> assertEquals(7, relue.getId()),
            () -> assertEquals("Corriger \"bug\", urgent", relue.getTitre()),
            () -> assertEquals(Tache.Priorite.ELEVEE, relue.getPriorite()),
            () -> assertEquals(LocalDate.of(2026, 12, 18), relue.getEcheance()),
            () -> assertEquals(Tache.Statut.EN_COURS, relue.getStatut()),
            () -> assertTrue(idsVus.contains(7))
        );
    }

    @Test
    @DisplayName("Sérialiser une tâche sans échéance laisse la colonne date vide")
    void serialiserTacheSansEcheance() throws FichierCorrompuException {
        Tache tache = new Tache(1, "Tâche simple");
        String ligne = TaskCsvSerializer.tacheVersLigneCsv(tache);
        Tache relue = TaskCsvSerializer.parserLigneVersTache(ligne, 2, "taches.csv", new HashSet<>());

        assertAll(
            () -> assertEquals("1,Tâche simple,NORMALE,,A_FAIRE", ligne),
            () -> assertNull(relue.getEcheance())
        );
    }

    @Test
    @DisplayName("Rejeter une tâche nulle lors de la sérialisation et gérer les cas limites d'échappement")
    void gererCasLimitesSerialisation() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> TaskCsvSerializer.tacheVersLigneCsv(null)),
            () -> assertEquals("", TaskCsvSerializer.echapperChampCsv(null)),
            () -> assertEquals("simple", TaskCsvSerializer.echapperChampCsv("simple")),
            () -> assertTrue(TaskCsvSerializer.parserLigneCsv(null).isEmpty())
        );
    }

    @Test
    @DisplayName("Rejeter les lignes CSV mal formées, dates impossibles, valeurs inconnues et doublons d'ID")
    void rejeterLignesCorrompues() throws FichierCorrompuException {
        Set<Integer> idsVus = new HashSet<>();
        TaskCsvSerializer.parserLigneVersTache("1,Valide,NORMALE,2026-12-20,A_FAIRE", 2, "t.csv", idsVus);

        assertAll(
            () -> assertThrows(FichierCorrompuException.class,
                () -> TaskCsvSerializer.parserLigneVersTache("1,TropCourt,NORMALE", 3, "t.csv", new HashSet<>())),
            () -> assertThrows(FichierCorrompuException.class,
                () -> TaskCsvSerializer.parserLigneVersTache("abc,Titre,NORMALE,,A_FAIRE", 3, "t.csv", new HashSet<>())),
            () -> assertThrows(FichierCorrompuException.class,
                () -> TaskCsvSerializer.parserLigneVersTache("0,Titre,NORMALE,,A_FAIRE", 3, "t.csv", new HashSet<>())),
            () -> assertThrows(FichierCorrompuException.class,
                () -> TaskCsvSerializer.parserLigneVersTache("2,   ,NORMALE,,A_FAIRE", 3, "t.csv", new HashSet<>())),
            () -> assertThrows(FichierCorrompuException.class,
                () -> TaskCsvSerializer.parserLigneVersTache("2,Titre,CRITIQUE,,A_FAIRE", 3, "t.csv", new HashSet<>())),
            () -> assertThrows(FichierCorrompuException.class,
                () -> TaskCsvSerializer.parserLigneVersTache("2,Titre,NORMALE,2026-02-30,A_FAIRE", 3, "t.csv", new HashSet<>())),
            () -> assertThrows(FichierCorrompuException.class,
                () -> TaskCsvSerializer.parserLigneVersTache("2,Titre,NORMALE,,INCONNU", 3, "t.csv", new HashSet<>())),
            () -> assertThrows(FichierCorrompuException.class,
                () -> TaskCsvSerializer.parserLigneVersTache("1,Doublon,NORMALE,,A_FAIRE", 4, "t.csv", idsVus))
        );
    }

    @Test
    @DisplayName("parserLigneCsv découpe correctement une ligne avec guillemets échappés")
    void parserLigneCsvDecoupeCorrectement() {
        List<String> colonnes = TaskCsvSerializer.parserLigneCsv("3,\"A, \"\"B\"\"\",BASSE,,TERMINEE");
        assertAll(
            () -> assertEquals(5, colonnes.size()),
            () -> assertEquals("3", colonnes.get(0)),
            () -> assertEquals("A, \"B\"", colonnes.get(1)),
            () -> assertEquals("BASSE", colonnes.get(2)),
            () -> assertEquals("", colonnes.get(3)),
            () -> assertEquals("TERMINEE", colonnes.get(4))
        );
    }
}
