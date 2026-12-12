package ca.inf1763.taskflow;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Tests unitaires de ExporteurExcel")
class ExporteurExcelTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Exporter des tâches crée un classeur .xlsx valide et neutralise les formules")
    void exporterTachesEtNeutraliserFormules() throws IOException {
        Path fichier = tempDir.resolve("export.xlsx");
        List<Tache> taches = List.of(
            new Tache(1, "Tâche normale", Tache.Priorite.ELEVEE, LocalDate.of(2026, 12, 25), Tache.Statut.EN_COURS),
            new Tache(2, "=SUM(A1:A2)", Tache.Priorite.BASSE, null, Tache.Statut.A_FAIRE)
        );

        new ExporteurExcel().exporter(taches, fichier.toString());

        try (FileInputStream fis = new FileInputStream(fichier.toFile());
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet("Tâches");
            Row entete = sheet.getRow(0);
            Row ligne1 = sheet.getRow(1);
            Row ligne2 = sheet.getRow(2);

            assertAll(
                () -> assertEquals("id", entete.getCell(0).getStringCellValue()),
                () -> assertEquals("titre", entete.getCell(1).getStringCellValue()),
                () -> assertEquals(1.0, ligne1.getCell(0).getNumericCellValue()),
                () -> assertEquals("Tâche normale", ligne1.getCell(1).getStringCellValue()),
                () -> assertEquals("2026-12-25", ligne1.getCell(3).getStringCellValue()),
                () -> assertEquals("'=SUM(A1:A2)", ligne2.getCell(1).getStringCellValue()),
                () -> assertEquals("", ligne2.getCell(3).getStringCellValue())
            );
        }
    }

    @Test
    @DisplayName("Exporter une liste vide génère un classeur contenant uniquement la ligne d'en-tête")
    void exporterListeVide() throws IOException {
        Path fichier = tempDir.resolve("vide.xlsx");
        new ExporteurExcel().exporter(Collections.emptyList(), fichier.toString());

        try (FileInputStream fis = new FileInputStream(fichier.toFile());
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet("Tâches");
            assertEquals(0, sheet.getLastRowNum());
        }
    }

    @Test
    @DisplayName("Lever IOException si le dossier personnalisé de destination n'existe pas")
    void rejeterDossierInexistant() {
        Path inexistant = tempDir.resolve("dossier_absent").resolve("export.xlsx");
        assertThrows(IOException.class,
            () -> new ExporteurExcel().exporter(Collections.emptyList(), inexistant.toString()));
    }

    @Test
    @DisplayName("neutraliserFormuleExcel protège tous les préfixes dangereux")
    void testerNeutralisationFormules() {
        assertAll(
            () -> assertEquals("", ExporteurExcel.neutraliserFormuleExcel(null)),
            () -> assertEquals("", ExporteurExcel.neutraliserFormuleExcel("")),
            () -> assertEquals("Normal", ExporteurExcel.neutraliserFormuleExcel("Normal")),
            () -> assertEquals("'=1+1", ExporteurExcel.neutraliserFormuleExcel("=1+1")),
            () -> assertEquals("'+cmd", ExporteurExcel.neutraliserFormuleExcel("+cmd")),
            () -> assertEquals("'-10", ExporteurExcel.neutraliserFormuleExcel("-10")),
            () -> assertEquals("'@user", ExporteurExcel.neutraliserFormuleExcel("@user"))
        );
    }

    @Test
    @DisplayName("Résoudre le chemin d'export par défaut respecte TASKFLOW_EXPORTS")
    void resoudreCheminParDefautRespecteEnv() {
        String depuisEnv = ExporteurExcel.resoudreCheminParDefaut(Map.of("TASKFLOW_EXPORTS", "/exports"));
        assertAll(
            () -> assertEquals(new File("/exports", "taches.xlsx").getPath(), depuisEnv),
            () -> assertEquals(ExporteurExcel.CHEMIN_PAR_DEFAUT, ExporteurExcel.resoudreCheminParDefaut(Map.of())),
            () -> assertTrue(ExporteurExcel.resoudreCheminParDefaut(null).endsWith("taches.xlsx"))
        );
    }
}
