package ca.inf1763.taskflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gère la collection des tâches de l'application :
 * création, recherche et gestion.
 */
public class GestionnaireTaches {

    private final List<Tache> taches = new ArrayList<>();
    private int prochainId = 1;

    public GestionnaireTaches() {
    }

    /**
     * Ajoute une nouvelle tâche avec seulement un titre.
     *
     * @param titre le titre de la tâche (non vide).
     * @return la tâche créée.
     * @throws IllegalArgumentException si le titre est vide ou invalide.
     */
    public Tache ajouterTache(String titre) {
        return ajouterTache(titre, Tache.Priorite.NORMALE, null);
    }

    /**
     * Ajoute une nouvelle tâche avec titre et échéance.
     *
     * @param titre le titre de la tâche (non vide).
     * @param echeance l'échéance de la tâche (ou null).
     * @return la tâche créée.
     * @throws IllegalArgumentException si le titre est vide ou invalide.
     */
    public Tache ajouterTache(String titre, LocalDate echeance) {
        return ajouterTache(titre, Tache.Priorite.NORMALE, echeance);
    }

    /**
     * Ajoute une nouvelle tâche avec titre et priorité (US-02).
     *
     * @param titre le titre de la tâche (non vide).
     * @param priorite la priorité de la tâche.
     * @return la tâche créée.
     * @throws IllegalArgumentException si le titre est vide ou invalide.
     */
    public Tache ajouterTache(String titre, Tache.Priorite priorite) {
        return ajouterTache(titre, priorite, null);
    }

    /**
     * Ajoute une nouvelle tâche avec titre, priorité et échéance.
     *
     * @param titre le titre de la tâche (non vide).
     * @param priorite la priorité de la tâche.
     * @param echeance l'échéance de la tâche (ou null).
     * @return la tâche créée.
     * @throws IllegalArgumentException si le titre est vide ou invalide.
     */
    public Tache ajouterTache(String titre, Tache.Priorite priorite, LocalDate echeance) {
        if (titre == null || titre.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide.");
        }

        Tache nouvelleTache = new Tache(prochainId, titre.trim(), priorite, echeance);
        taches.add(nouvelleTache);
        prochainId++;

        return nouvelleTache;
    }

    /**
     * Ajoute une tâche déjà existante (notamment lors du rechargement de données).
     * Met à jour le compteur d'identifiant si nécessaire pour assurer l'unicité des futurs IDs.
     *
     * @param tache la tâche à ajouter.
     */
    public void ajouterTacheExistante(Tache tache) {
        if (tache == null) {
            throw new IllegalArgumentException("La tâche ne peut pas être nulle.");
        }
        if (trouverTacheParId(tache.getId()) != null) {
            throw new IllegalArgumentException(
                "Une tâche avec l'identifiant #" + tache.getId() + " existe déjà."
            );
        }

        taches.add(tache);

        if (tache.getId() >= prochainId) {
            prochainId = tache.getId() + 1;
        }
    }

    /**
     * Recherche une tâche par son identifiant unique.
     *
     * @param id identifiant recherché.
     * @return la tâche si trouvée, sinon null.
     */
    public Tache trouverTacheParId(int id) {
        for (Tache tacheCourante : taches) {
            if (tacheCourante.getId() == id) {
                return tacheCourante;
            }
        }
        return null;
    }

    /**
     * Recherche une tâche par son identifiant et valide son existence (Refactoring R6 : Unify Validation).
     *
     * @param id identifiant de la tâche recherchée.
     * @return la tâche trouvée.
     * @throws IllegalArgumentException si aucune tâche n'est trouvée avec cet identifiant.
     */
    public Tache validerTacheExistante(int id) {
        Tache tache = trouverTacheParId(id);
        if (tache == null) {
            throw new IllegalArgumentException("Aucune tâche trouvée avec l'identifiant #" + id + ".");
        }
        return tache;
    }

    /**
     * Résultat du marquage d'une tâche comme terminée (US-04).
     */
    public enum ResultatMarquageTerminee {
        SUCCES,
        DEJA_TERMINEE,
        INTROUVABLE
    }

    /**
     * Marque une tâche comme terminée à l'aide de son identifiant (US-04).
     * Si la tâche est trouvée et n'est pas encore terminée, son statut passe à TERMINEE
     * sans modifier ses autres attributs (titre, priorité, échéance).
     *
     * @param id identifiant de la tâche.
     * @return SUCCES si modifiée, DEJA_TERMINEE si elle l'était déjà,
     *         INTROUVABLE si inexistante.
     */
    public ResultatMarquageTerminee marquerTerminee(int id) {
        Tache tacheTrouvee = trouverTacheParId(id);

        if (tacheTrouvee == null) {
            return ResultatMarquageTerminee.INTROUVABLE;
        }

        if (tacheTrouvee.getStatut() == Tache.Statut.TERMINEE) {
            return ResultatMarquageTerminee.DEJA_TERMINEE;
        }

        tacheTrouvee.setStatut(Tache.Statut.TERMINEE);
        return ResultatMarquageTerminee.SUCCES;
    }

    /**
     * Retire l'échéance d'une tâche existante identifiée par son identifiant (US-07).
     * Si la tâche existe, son échéance est supprimée et la méthode retourne true.
     * Si l'identifiant est introuvable, la méthode retourne false sans impacter les autres éléments.
     *
     * @param id identifiant de la tâche.
     * @return true si l'échéance a été retirée avec succès,
     *         false si la tâche est introuvable.
     */
    public boolean retirerEcheance(int id) {
        Tache tacheTrouvee = trouverTacheParId(id);

        if (tacheTrouvee == null) {
            return false;
        }

        tacheTrouvee.retirerEcheance();
        return true;
    }

    /**
     * Modifie la priorité d'une tâche existante identifiée par son identifiant (US-05).
     *
     * @param id identifiant de la tâche.
     * @param nouvellePriorite nouvelle priorité à appliquer.
     * @return true si la modification a été effectuée avec succès,
     *         false si la tâche est introuvable.
     * @throws IllegalArgumentException si la priorité fournie est nulle.
     */
    public boolean modifierPriorite(int id, Tache.Priorite nouvellePriorite) {
        if (nouvellePriorite == null) {
            throw new IllegalArgumentException("La priorité ne peut pas être nulle.");
        }

        Tache tacheTrouvee = trouverTacheParId(id);

        if (tacheTrouvee == null) {
            return false;
        }

        tacheTrouvee.setPriorite(nouvellePriorite);
        return true;
    }

    /**
     * Attribue ou modifie l'échéance d'une tâche existante identifiée par son identifiant (US-06).
     *
     * @param id identifiant de la tâche.
     * @param nouvelleEcheance nouvelle date d'échéance (non nulle).
     * @return true si l'échéance a été mise à jour avec succès,
     *         false si la tâche est introuvable.
     * @throws IllegalArgumentException si l'échéance fournie est nulle.
     */
    public boolean modifierEcheance(int id, LocalDate nouvelleEcheance) {
        if (nouvelleEcheance == null) {
            throw new IllegalArgumentException(
                "L'échéance ne peut pas être nulle. Utilisez retirerEcheance pour la supprimer."
            );
        }

        Tache tacheTrouvee = trouverTacheParId(id);

        if (tacheTrouvee == null) {
            return false;
        }

        tacheTrouvee.setEcheance(nouvelleEcheance);
        return true;
    }

    /**
     * Retourne une vue non modifiable de la liste des tâches.
     *
     * @return liste des tâches.
     */
    public List<Tache> getTaches() {
        return Collections.unmodifiableList(new ArrayList<>(taches));
    }

    public int getProchainId() {
        return prochainId;
    }

    public void setProchainId(int prochainId) {
        this.prochainId = prochainId;
    }

    /**
     * Sauvegarde explicitement l'ensemble des tâches dans un fichier local
     * via le gestionnaire de fichier (US-08).
     *
     * @param gestionnaireFichier le gestionnaire de fichier responsable de l'écriture.
     * @throws java.io.IOException en cas d'erreur lors de l'écriture.
     */
    public void sauvegarder(GestionnaireFichier gestionnaireFichier) throws java.io.IOException {
        if (gestionnaireFichier == null) {
            throw new IllegalArgumentException("Le gestionnaire de fichier ne peut pas être nul.");
        }

        gestionnaireFichier.sauvegarderTaches(this.taches);
    }

    /**
     * Charge automatiquement les tâches au démarrage à partir du gestionnaire de fichier (US-09).
     * Si le fichier n'existe pas, démarre avec une liste vide sans lever d'exception.
     * Si le fichier existe et est valide, les tâches sont rechargées avec leurs attributs exacts.
     *
     * @param gestionnaireFichier le gestionnaire de fichier source.
     * @return le nombre de tâches rechargées.
     * @throws java.io.IOException en cas d'erreur I/O.
     * @throws FichierCorrompuException si le fichier de données est corrompu.
     */
    public int chargerAutomatiquement(GestionnaireFichier gestionnaireFichier)
            throws java.io.IOException, FichierCorrompuException {

        if (gestionnaireFichier == null) {
            throw new IllegalArgumentException("Le gestionnaire de fichier ne peut pas être nul.");
        }

        List<Tache> tachesRechargees = gestionnaireFichier.chargerTaches();

        this.taches.clear();
        this.prochainId = 1;

        for (Tache tacheRechargee : tachesRechargees) {
            ajouterTacheExistante(tacheRechargee);
        }

        recalculerProchainId();
        return tachesRechargees.size();
    }

    /**
     * Recalcule l'identifiant pour la prochaine tâche créée en s'assurant qu'il soit
     * strictement supérieur au maximum des identifiants existants (US-10).
     * Garantit l'absence totale de collision ou d'écrasement d'identifiants
     * après rechargement ou cycles d'arrêt/redémarrage successifs.
     */
    public void recalculerProchainId() {
        int identifiantMaximum = 0;

        for (Tache tacheCourante : taches) {
            if (tacheCourante.getId() > identifiantMaximum) {
                identifiantMaximum = tacheCourante.getId();
            }
        }

        this.prochainId = Math.max(this.prochainId, identifiantMaximum + 1);
    }

    /**
     * Vide la liste des tâches et réinitialise le compteur.
     */
    public void vider() {
        taches.clear();
        prochainId = 1;
    }
}
