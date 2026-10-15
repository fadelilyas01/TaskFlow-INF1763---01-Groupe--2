import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Gère la persistance des données de l'application dans des fichiers CSV locaux (US-08, US-11).
 */
public class GestionnaireFichier {

    public static final String CHEMIN_PAR_DEFAUT = "data/taches.csv";
    public static final String SEPARATEUR_CSV = ",";
    public static final String ENTETE_CSV = "id,titre,priorite,echeance,statut";

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter
            .ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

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

                List<String> colonnes = parserLigneCsv(ligne);
                if (colonnes.size() != 5) {
                    throw new FichierCorrompuException("Ligne " + noLigne + " mal formée dans '" + cheminCible
                            + "' : attendu 5 colonnes, trouvé " + colonnes.size() + " colonne(s). Ligne : [" + ligne + "]");
                }

                // 1. Validation de l'identifiant (id)
                int id;
                try {
                    id = Integer.parseInt(colonnes.get(0).trim());
                    if (id <= 0) {
                        throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminCible
                                + "' : l'identifiant doit être un entier strictement positif, reçu : " + colonnes.get(0));
                    }
                } catch (NumberFormatException e) {
                    throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminCible
                            + "' : identifiant non numérique '" + colonnes.get(0) + "'.");
                }

                // 2. Validation du titre
                String titre = colonnes.get(1);
                if (titre == null || titre.trim().isEmpty()) {
                    throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminCible
                            + "' : le titre ne peut pas être vide.");
                }

                // 3. Validation de la priorité
                Tache.Priorite priorite;
                try {
                    priorite = Tache.Priorite.valueOf(colonnes.get(2).trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminCible
                            + "' : priorité inconnue '" + colonnes.get(2) + "'. Valeurs attendues : BASSE, NORMALE, ELEVEE.");
                }

                // 4. Validation de l'échéance (optionnelle mais strictement validée si présente)
                String echeanceStr = colonnes.get(3).trim();
                LocalDate echeance = null;
                if (!echeanceStr.isEmpty()) {
                    try {
                        echeance = LocalDate.parse(echeanceStr, FORMAT_DATE);
                    } catch (DateTimeParseException e) {
                        throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminCible
                                + "' : échéance invalide '" + echeanceStr + "' (format AAAA-MM-JJ attendu).");
                    }
                }

                // 5. Validation du statut
                Tache.Statut statut;
                try {
                    statut = Tache.Statut.valueOf(colonnes.get(4).trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminCible
                            + "' : statut inconnu '" + colonnes.get(4) + "'. Valeurs attendues : A_FAIRE, EN_COURS, TERMINEE.");
                }
                // 6. Validation de l'unicité des identifiants (US-10, US-11)
                // Contribution Serigne : Détection et signalement des identifiants dupliqués dans le fichier CSV.
                // Optimisation collective : Utilisation d'un HashSet (recherche en O(1) au lieu de O(N^2)) et harmonisation du message d'erreur.
                if (!idsVus.add(id)) {
                    throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminCible
                            + "' : identifiant dupliqué #" + id + ".");
                }

                liste.add(new Tache(id, titre, priorite, echeance, statut));
            }
        }

        return liste;
    }

    /**
     * Découpe une ligne CSV en respectant les guillemets RFC 4180.
     */
    public List<String> parserLigneCsv(String ligne) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < ligne.length(); i++) {
            char c = ligne.charAt(i);
            if (c == '\"') {
                if (inQuotes && i + 1 < ligne.length() && ligne.charAt(i + 1) == '\"') {
                    sb.append('\"');
                    i++; // Sauter le guillemet échappé
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString());
        return tokens;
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
