import java.util.List;

/**
 * Point d'entrée principal de l'application TaskFlow.
 */
public class Main {

    public static void main(String[] args) {
        GestionnaireFichier gestionnaireFichier = new GestionnaireFichier();
        GestionnaireTaches gestionnaireTaches = new GestionnaireTaches();

        // US-11 & US-09 : Rechargement des données et vérification de conformité
        try {
            List<Tache> tachesChargees = gestionnaireFichier.chargerTaches();
            for (Tache t : tachesChargees) {
                gestionnaireTaches.ajouterTacheExistante(t);
            }
            if (!tachesChargees.isEmpty()) {
                System.out.println("Données rechargées avec succès : " + tachesChargees.size() + " tâche(s) présente(s).");
            }
        } catch (FichierCorrompuException e) {
            System.err.println("ERREUR CRITIQUE [US-11] : Le fichier de données est corrompu ou mal formé.");
            System.err.println("Cause : " + e.getMessage());
            System.err.println("Interruption immédiate du démarrage pour préserver l'intégrité de vos données.");
            return;
        } catch (Exception e) {
            System.err.println("Erreur d'accès au fichier de données : " + e.getMessage());
            return;
        }

        System.out.println("=== TaskFlow démarré avec succès ===");
    }
}
