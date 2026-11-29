package ca.inf1763.taskflow;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Service d'exportation des tâches au format Excel (.xlsx) via Apache POI.
 * Implémente US-13 (Export nominal) et US-14 (Gestion des erreurs et cas limites).
 */
public class ExporteurExcel {

    public static final String CHEMIN_PAR_DEFAUT = "data/taches.xlsx";
    public static final String[] EN_TETES = {"id", "titre", "priorite", "echeance", "statut"};

    /**
     * Exporte la collection de tâches vers un fichier Excel .xlsx.
     *
     * @param taches      la liste des tâches à exporter.
     * @param destination le chemin du fichier cible (ex: "data/taches.xlsx").
     * @throws IOException en cas d'erreur d'entrée/sortie (dossier inexistant, fichier verrouillé).
     */
    public void exporter(List<Tache> taches, String destination) throws IOException {
        String chemin = (destination == null || destination.trim().isEmpty()) ? CHEMIN_PAR_DEFAUT : destination.trim();
        File fichier = new File(chemin);

        // US-14 : Si le répertoire parent est spécifié mais n'existe pas, lever IOException
        File parent = fichier.getParentFile();
        if (parent != null && !parent.exists()) {
            throw new IOException("Le répertoire de destination n'existe pas : " + parent.getPath());
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Tâches");

            // En-tête avec police en gras
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            // Ligne 0 : En-têtes des colonnes (id, titre, priorite, echeance, statut)
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < EN_TETES.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(EN_TETES[i]);
                cell.setCellStyle(headerStyle);
            }

            // Écriture des lignes de données (US-13 & US-14 : liste vide = en-tête seul)
            int numLigne = 1;
            if (taches != null) {
                for (Tache tache : taches) {
                    Row row = sheet.createRow(numLigne++);
                    row.createCell(0).setCellValue(tache.getId());
                    row.createCell(1).setCellValue(tache.getTitre());
                    row.createCell(2).setCellValue(tache.getPriorite() != null ? tache.getPriorite().name() : "");

                    // Cellule vide si pas d'échéance
                    Cell cellEcheance = row.createCell(3);
                    if (tache.getEcheance() != null) {
                        cellEcheance.setCellValue(tache.getEcheance().toString());
                    } else {
                        cellEcheance.setCellValue("");
                    }

                    row.createCell(4).setCellValue(tache.getStatut() != null ? tache.getStatut().name() : "");
                }
            }

            // Ajustement automatique de la largeur des colonnes
            for (int i = 0; i < EN_TETES.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Écriture sur disque
            try (FileOutputStream fos = new FileOutputStream(fichier)) {
                workbook.write(fos);
            }
        }
    }
}
