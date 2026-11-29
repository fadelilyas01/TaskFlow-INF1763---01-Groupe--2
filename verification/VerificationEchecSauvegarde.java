import ca.inf1763.taskflow.GestionnaireFichier;
import ca.inf1763.taskflow.GestionnaireTaches;
import ca.inf1763.taskflow.SaisieUtilisateur;

public class VerificationEchecSauvegarde {
    public static void main(String[] args) {
        GestionnaireTaches taches = new GestionnaireTaches();
        taches.ajouterTache("Titre confidentiel de verification");
        boolean resultat = new SaisieUtilisateur().sauvegarderInteractive(
                taches, new GestionnaireFichier("Titre confidentiel de verification"));
        if (resultat) {
            throw new IllegalStateException("La sauvegarde dans un dossier aurait dû échouer.");
        }
    }
}
