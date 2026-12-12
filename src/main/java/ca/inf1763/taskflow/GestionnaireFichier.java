package ca.inf1763.taskflow;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Gère les entrées/sorties physiques des fichiers de l'application (US-08, US-11).
 * La logique de sérialisation et désérialisation CSV est déléguée à {@link TaskCsvSerializer}
 * (Refactoring R1 : Séparation de la persistance CSV et de la logique métier).
 */
public class GestionnaireFichier {

    public static final String CHEMIN_PAR_DEFAUT = "data/taches.csv";
    public static final String ENV_CHEMIN_DONNEES = "TASKFLOW_DONNEES";
    public static final String SEPARATEUR_CSV = TaskCsvSerializer.SEPARATEUR_CSV;
    public static final String ENTETE_CSV = TaskCsvSerializer.ENTETE_CSV;

    private final String cheminFichier;

    public GestionnaireFichier() {
        this(resoudreCheminParDefaut(System.getenv()));
    }

    /**
     * Résout le chemin du fichier de données depuis la variable d'environnement
     * {@code TASKFLOW_DONNEES} si définie, sinon retourne {@link #CHEMIN_PAR_DEFAUT}.
     */
    public static String resoudreCheminParDefaut(java.util.Map<String, String> env) {
        if (env != null) {
            String depuisEnv = env.get(ENV_CHEMIN_DONNEES);
            if (depuisEnv != null && !depuisEnv.trim().isEmpty()) {
                return depuisEnv.trim();
            }
        }
        return CHEMIN_PAR_DEFAUT;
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
     * @param taches      liste des tâches à sauvegarder.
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

            // Écriture de chaque tâche via le sérialiseur dédié (R1)
            if (taches != null) {
                for (Tache tache : taches) {
                    writer.write(TaskCsvSerializer.tacheVersLigneCsv(tache));
                    writer.newLine();
                }
            }
            writer.flush();
        }
    }

    /**
     * Charge les tâches depuis le fichier par défaut (US-11).
     *
     * @return la liste des tâches rechargées.
     * @throws IOException              en cas d'erreur I/O.
     * @throws FichierCorrompuException si le fichier est mal formé ou illisible.
     */
    public List<Tache> chargerTaches() throws IOException, FichierCorrompuException {
        return chargerTaches(this.cheminFichier);
    }

    /**
     * Charge les tâches depuis un fichier spécifié en validant rigoureusement son format (US-11).
     * Si le fichier est corrompu ou mal formé, une exception claire est levée sans que le fichier
     * ne soit altéré, vidé ou écrasé.
     *
     * @param cheminCible chemin du fichier de données à charger.
     * @return liste des tâches lues.
     * @throws IOException              en cas d'erreur I/O.
     * @throws FichierCorrompuException si le fichier est mal formé ou illisible.
     */
    public List<Tache> chargerTaches(String cheminCible) throws IOException, FichierCorrompuException {
        File fichier = new File(cheminCible);
        List<Tache> liste = new ArrayList<>();
        Set<Integer> idsVus = new HashSet<>();

        // Si le fichier n'existe pas, l'application démarre normalement avec une liste vide (US-09)
        if (!fichier.exists()) {
            return liste;
        }

        if (fichier.isDirectory()) {
            throw new FichierCorrompuException("Le chemin spécifié est un répertoire, pas un fichier : " + cheminCible);
        }

        // Lecture stricte en lecture seule pour ne jamais altérer le fichier source
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fichier), StandardCharsets.UTF_8))) {

            String ligneEntete = reader.readLine();
            // Fichier vide sans aucune ligne
            if (ligneEntete == null) {
                return liste;
            }

            // Vérification de l'en-tête CSV
            String enteteNettoyee = ligneEntete.replace("\uFEFF", "").trim(); // gestion BOM éventuel
            if (!enteteNettoyee.equalsIgnoreCase(ENTETE_CSV)) {
                throw new FichierCorrompuException("En-tête CSV invalide dans '" + cheminCible
                        + "'. Attendu : '" + ENTETE_CSV + "', reçu : '" + ligneEntete + "'");
            }

            String ligne;
            int noLigne = 1;

            while ((ligne = reader.readLine()) != null) {
                noLigne++;
                String ligneTrim = ligne.trim();
                if (ligneTrim.isEmpty()) {
                    continue; // ligne vide tolérée
                }

                // Délégation du parsing et de la validation à TaskCsvSerializer (R1)
                Tache tache = TaskCsvSerializer.parserLigneVersTache(ligne, noLigne, cheminCible, idsVus);
                liste.add(tache);
            }
        }

        return liste;
    }

    /**
     * Méthode de compatibilité déléguant à {@link TaskCsvSerializer#parserLigneCsv(String)}.
     */
    public List<String> parserLigneCsv(String ligne) {
        return TaskCsvSerializer.parserLigneCsv(ligne);
    }

    /**
     * Méthode de compatibilité déléguant à {@link TaskCsvSerializer#tacheVersLigneCsv(Tache)}.
     */
    public String tacheVersLigneCsv(Tache tache) {
        return TaskCsvSerializer.tacheVersLigneCsv(tache);
    }
}
