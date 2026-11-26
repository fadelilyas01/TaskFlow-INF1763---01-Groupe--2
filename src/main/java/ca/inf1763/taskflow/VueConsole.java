package ca.inf1763.taskflow;

/**
 * Vue console de TaskFlow : formate et affiche les menus, tableaux, bannières
 * et messages destinés à l'utilisateur (Refactoring R4 : Extract Class).
 */
public class VueConsole {

    public void afficherMenu() {
        System.out.println("\n----------------- Menu TaskFlow -----------------");
        System.out.println(" 1. Ajouter une tâche (titre seul)");
        System.out.println(" 2. Ajouter une tâche (avec priorité)");
        System.out.println(" 3. Ajouter une tâche (avec échéance)");
        System.out.println(" 4. Afficher la liste des tâches");
        System.out.println(" 5. Marquer une tâche comme terminée");
        System.out.println(" 6. Modifier la priorité d'une tâche");
        System.out.println(" 7. Modifier/attribuer l'échéance d'une tâche");
        System.out.println(" 8. Retirer l'échéance d'une tâche");
        System.out.println(" 9. Sauvegarder les tâches dans le fichier local");
        System.out.println(" 0. Quitter");
        System.out.println("-------------------------------------------------");
    }

    public void afficherInviteChoix() {
        System.out.print("Choisissez une option (0-9) : ");
    }

    public void afficherAuRevoir() {
        System.out.println("\nMerci d'avoir utilisé TaskFlow. Au revoir !");
    }

    public void afficherOptionInvalide() {
        System.out.println("Option invalide. Veuillez saisir un chiffre entre 0 et 9.");
    }
}
