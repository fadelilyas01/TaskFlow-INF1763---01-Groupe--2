package ca.inf1763.taskflow;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Responsable de la sérialisation et désérialisation CSV des tâches
 * selon la norme RFC 4180 (Refactoring R1 : Extract Class).
 * Isole la logique de transformation textuelle CSV du système d'entrée/sortie sur disque.
 */
public final class TaskCsvSerializer {

    public static final String SEPARATEUR_CSV = ",";
    public static final String ENTETE_CSV = "id,titre,priorite,echeance,statut";
    public static final int NB_COLONNES_CSV = 5;
    private static final char SEPARATEUR_CAR = ',';
    private static final char GUILLEMET = '"';

    public static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter
            .ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    private TaskCsvSerializer() {
        // Constructeur privé pour classe utilitaire
    }

    /**
     * Convertit une tâche en ligne CSV conforme à la RFC 4180 (US-08).
     * Format : id,titre,priorite,echeance,statut
     *
     * @param tache la tâche à sérialiser.
     * @return la ligne CSV correspondante.
     */
    public static String tacheVersLigneCsv(Tache tache) {
        if (tache == null) {
            throw new IllegalArgumentException("La tâche à sérialiser ne peut pas être nulle.");
        }
        String echeanceStr = (tache.getEcheance() != null) ? tache.getEcheance().toString() : "";
        String titreEchappe = echapperChampCsv(tache.getTitre());
        return tache.getId() + SEPARATEUR_CSV
                + titreEchappe + SEPARATEUR_CSV
                + tache.getPriorite().name() + SEPARATEUR_CSV
                + echeanceStr + SEPARATEUR_CSV
                + tache.getStatut().name();
    }

    /**
     * Désérialise une ligne CSV en instance de Tache en validant rigoureusement son format (US-11).
     *
     * @param ligne         la ligne brute à parser.
     * @param noLigne       le numéro de la ligne dans le fichier source (pour les messages d'erreur).
     * @param cheminFichier le chemin du fichier (pour le contexte d'erreur).
     * @param idsVus        l'ensemble des identifiants déjà rencontrés pour détecter les doublons (US-10).
     * @return la tâche désérialisée.
     * @throws FichierCorrompuException si la ligne est mal formée, incomplète ou invalide.
     */
    public static Tache parserLigneVersTache(String ligne, int noLigne, String cheminFichier, Set<Integer> idsVus)
            throws FichierCorrompuException {

        List<String> colonnes = parserLigneCsv(ligne);
        if (colonnes.size() != NB_COLONNES_CSV) {
            throw new FichierCorrompuException("Ligne " + noLigne + " mal formée dans '" + cheminFichier
                    + "' : attendu " + NB_COLONNES_CSV + " colonnes, trouvé " + colonnes.size() + " colonne(s). Ligne : [" + ligne + "]");
        }

        // 1. Validation de l'identifiant (id)
        int id;
        try {
            id = Integer.parseInt(colonnes.get(0).trim());
            if (id <= 0) {
                throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminFichier
                        + "' : l'identifiant doit être un entier strictement positif, reçu : " + colonnes.get(0));
            }
        } catch (NumberFormatException e) {
            throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminFichier
                    + "' : identifiant non numérique '" + colonnes.get(0) + "'.");
        }

        // 2. Validation du titre
        String titre = colonnes.get(1);
        if (titre == null || titre.trim().isEmpty()) {
            throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminFichier
                    + "' : le titre ne peut pas être vide.");
        }

        // 3. Validation de la priorité
        Tache.Priorite priorite;
        try {
            priorite = Tache.Priorite.valueOf(colonnes.get(2).trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminFichier
                    + "' : priorité inconnue '" + colonnes.get(2) + "'. Valeurs attendues : BASSE, NORMALE, ELEVEE.");
        }

        // 4. Validation de l'échéance (optionnelle mais strictement validée si présente)
        String echeanceStr = colonnes.get(3).trim();
        LocalDate echeance = null;
        if (!echeanceStr.isEmpty()) {
            try {
                echeance = LocalDate.parse(echeanceStr, FORMAT_DATE);
            } catch (DateTimeParseException e) {
                throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminFichier
                        + "' : échéance invalide '" + echeanceStr + "' (format AAAA-MM-JJ attendu).");
            }
        }

        // 5. Validation du statut
        Tache.Statut statut;
        try {
            statut = Tache.Statut.valueOf(colonnes.get(4).trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminFichier
                    + "' : statut inconnu '" + colonnes.get(4) + "'. Valeurs attendues : A_FAIRE, EN_COURS, TERMINEE.");
        }

        // 6. Validation de l'unicité des identifiants (US-10, US-11)
        if (idsVus != null && !idsVus.add(id)) {
            throw new FichierCorrompuException("Ligne " + noLigne + " corrompue dans '" + cheminFichier
                    + "' : identifiant dupliqué #" + id + ".");
        }

        return new Tache(id, titre, priorite, echeance, statut);
    }

    /**
     * Découpe une ligne CSV en respectant les guillemets RFC 4180.
     *
     * @param ligne la ligne CSV à découper.
     * @return la liste ordonnée des valeurs des colonnes.
     */
    public static List<String> parserLigneCsv(String ligne) {
        List<String> tokens = new ArrayList<>();
        if (ligne == null) {
            return tokens;
        }

        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < ligne.length(); i++) {
            char c = ligne.charAt(i);
            if (c == GUILLEMET) {
                if (inQuotes && i + 1 < ligne.length() && ligne.charAt(i + 1) == GUILLEMET) {
                    sb.append(GUILLEMET);
                    i++; // Sauter le guillemet échappé
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == SEPARATEUR_CAR && !inQuotes) {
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
     * Échappe un champ textuel pour le format CSV selon la RFC 4180.
     *
     * @param texte le texte à échapper.
     * @return le champ formaté conforme.
     */
    public static String echapperChampCsv(String texte) {
        if (texte == null) {
            return "";
        }
        if (texte.contains("\"") || texte.contains(",") || texte.contains("\n") || texte.contains("\r")) {
            return "\"" + texte.replace("\"", "\"\"") + "\"";
        }
        return texte;
    }
}
