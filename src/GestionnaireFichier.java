import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Gère la persistance des données de l'application dans des fichiers CSV locaux (US-08).
 */
public class GestionnaireFichier {

    public static final String CHEMIN_PAR_DEFAUT = "data/taches.csv";
    public static final String SEPARATEUR_CSV = ",";
    public static final String ENTETE_CSV = "id,titre,priorite,echeance,statut";

    private final String cheminFichier;

    public GestionnaireFichier() {
        this(CHEMIN_PAR_DEFAUT);
    }

    public GestionnaireFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public String getCheminFichier() {
        return cheminFichier;
    }

    /**
     * Sauvegarde explicitement la liste des tâches dans le fichier par défaut (US-08).
     *
     * @param taches liste des tâches à sauvegarder.
     * @throws IOException en cas d'erreur d'écriture disque.
     */
    public void sauvegarderTaches(List<Tache> taches) throws IOException {
        sauvegarderTaches(taches, this.cheminFichier);
    }

    /**
     * Sauvegarde explicitement la liste des tâches dans un fichier local spécifié (US-08).
     * Toutes les informations des tâches sont écrites et les identifiants primaires
     * sont strictement conservés.
     *
     * @param taches        liste des tâches à sauvegarder.
     * @param cheminCible le chemin du fichier cible.
     * @throws IOException en cas d'erreur d'écriture disque.
     */
    public void sauvegarderTaches(List<Tache> taches, String cheminCible) throws IOException {
        File fichier = new File(cheminCible);
        File dossierParent = fichier.getParentFile();
        if (dossierParent != null && !dossierParent.exists()) {
            boolean dossierCree = dossierParent.mkdirs();
            if (!dossierCree && !dossierParent.exists()) {
                throw new IOException("Impossible de créer le dossier parent : " + dossierParent.getAbsolutePath());
            }
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {
            
            // Écriture de la ligne d'en-tête
            writer.write(ENTETE_CSV);
            writer.newLine();

            // Écriture de chaque tâche
            if (taches != null) {
                for (Tache tache : taches) {
                    writer.write(tacheVersLigneCsv(tache));
                    writer.newLine();
                }
            }
            writer.flush();
        }
    }

    /**
     * Convertit une tâche en ligne CSV conforme (US-08).
     * Format : id,titre,priorite,echeance,statut
     *
     * @param tache la tâche à formater.
     * @return la ligne CSV correspondante.
     */
    public String tacheVersLigneCsv(Tache tache) {
        String echeanceStr = (tache.getEcheance() != null) ? tache.getEcheance().toString() : "";
        String titreEchappe = echapperChampCsv(tache.getTitre());
        return tache.getId() + SEPARATEUR_CSV
                + titreEchappe + SEPARATEUR_CSV
                + tache.getPriorite().name() + SEPARATEUR_CSV
                + echeanceStr + SEPARATEUR_CSV
                + tache.getStatut().name();
    }

    /**
     * Échappe un champ pour le format CSV selon la RFC 4180.
     */
    private String echapperChampCsv(String texte) {
        if (texte == null) {
            return "";
        }
        if (texte.contains("\"") || texte.contains(",") || texte.contains("\n") || texte.contains("\r")) {
            return "\"" + texte.replace("\"", "\"\"") + "\"";
        }
        return texte;
    }
}
