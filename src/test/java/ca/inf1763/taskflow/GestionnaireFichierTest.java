package ca.inf1763.taskflow;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Tests unitaires de GestionnaireFichier")
class GestionnaireFichierTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Sauvegarder puis recharger des tâches préserve tous les attributs et crée le dossier parent")
    void sauvegarderEtRechargerTaches() throws IOException, FichierCorrompuException {
        Path fichier = tempDir.resolve("sous-dossier").resolve("taches.csv");
        GestionnaireFichier gf = new GestionnaireFichier(fichier.toString());
        GestionnaireTaches gestionnaire = new GestionnaireTaches();
        gestionnaire.ajouterTache("Première tâche", Tache.Priorite.ELEVEE, LocalDate.of(2026, 12, 22));
        gestionnaire.ajouterTache("Seconde, avec virgule");

        gestionnaire.sauvegarder(gf);

        GestionnaireTaches recharge = new GestionnaireTaches();
        int nb = recharge.chargerAutomatiquement(gf);

        assertAll(
            () -> assertTrue(Files.exists(fichier)),
            () -> assertEquals(2, nb),
            () -> assertEquals("Première tâche", recharge.trouverTacheParId(1).getTitre()),
            () -> assertEquals("Seconde, avec virgule", recharge.trouverTacheParId(2).getTitre()),
            () -> assertEquals(3, recharge.getProchainId())
        );
    }

    @Test
    @DisplayName("Charger un fichier absent ou vide retourne une liste vide sans erreur")
    void chargerFichierAbsentOuVide() throws IOException, FichierCorrompuException {
        Path absent = tempDir.resolve("inexistant.csv");
        Path vide = tempDir.resolve("vide.csv");
        Files.writeString(vide, "", StandardCharsets.UTF_8);

        assertAll(
            () -> assertTrue(new GestionnaireFichier(absent.toString()).chargerTaches().isEmpty()),
            () -> assertTrue(new GestionnaireFichier(vide.toString()).chargerTaches().isEmpty())
        );
    }

    @Test
    @DisplayName("Charger un fichier avec BOM UTF-8 et lignes vides réussit")
    void chargerFichierAvecBomEtLignesVides() throws IOException, FichierCorrompuException {
        Path fichier = tempDir.resolve("bom.csv");
        String contenu = "\uFEFFid,titre,priorite,echeance,statut\n\n4,Tâche BOM,BASSE,,A_FAIRE\n   \n";
        Files.writeString(fichier, contenu, StandardCharsets.UTF_8);

        List<Tache> taches = new GestionnaireFichier(fichier.toString()).chargerTaches();
        assertEquals(1, taches.size());
        assertEquals(4, taches.get(0).getId());
    }

    @Test
    @DisplayName("Rejeter un répertoire ou un en-tête CSV invalide")
    void rejeterRepertoireEtEnteteInvalide() throws IOException {
        Path mauvaisEntete = tempDir.resolve("invalide.csv");
        Files.writeString(mauvaisEntete, "mauvais,entete\n1,A,BASSE,,A_FAIRE\n", StandardCharsets.UTF_8);

        assertAll(
            () -> assertThrows(FichierCorrompuException.class,
                () -> new GestionnaireFichier(tempDir.toString()).chargerTaches()),
            () -> assertThrows(FichierCorrompuException.class,
                () -> new GestionnaireFichier(mauvaisEntete.toString()).chargerTaches())
        );
    }

    @Test
    @DisplayName("Résoudre le chemin par défaut respecte TASKFLOW_DONNEES")
    void resoudreCheminParDefautRespecteEnv() {
        assertAll(
            () -> assertEquals("/data/custom.csv",
                GestionnaireFichier.resoudreCheminParDefaut(Map.of("TASKFLOW_DONNEES", " /data/custom.csv "))),
            () -> assertEquals(GestionnaireFichier.CHEMIN_PAR_DEFAUT,
                GestionnaireFichier.resoudreCheminParDefaut(Map.of())),
            () -> assertEquals(GestionnaireFichier.CHEMIN_PAR_DEFAUT,
                GestionnaireFichier.resoudreCheminParDefaut(null))
        );
    }
}
