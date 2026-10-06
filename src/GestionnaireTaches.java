import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gère la collection des tâches : création, attribution des identifiants
 * et consultation.
 */
public class GestionnaireTaches {

    private final List<Tache> taches = new ArrayList<>();
    private int prochainId = 1;

    /**
     * Ajoute une tâche en ne spécifiant qu'un titre. La priorité est fixée à
     * Normale et aucune échéance n'est définie (US-1).
     *
     * @param titre le titre de la tâche, ne doit pas être vide ni composé
     *              uniquement d'espaces.
     * @return la tâche créée.
     * @throws IllegalArgumentException si le titre est vide ou invalide.
     */
    public Tache ajouterTache(String titre) {
        return ajouterTache(titre, null);
    }

    /**
     * Ajoute une tâche avec un titre et une échéance optionnelle (US-3).
     * Deux tâches peuvent partager le même titre ; chacune reçoit un
     * identifiant distinct.
     *
     * @param titre    le titre de la tâche, ne doit pas être vide ni composé
     *                 uniquement d'espaces.
     * @param echeance l'échéance de la tâche, ou {@code null} si aucune.
     * @return la tâche créée.
     * @throws IllegalArgumentException si le titre est vide ou invalide.
     */
    public Tache ajouterTache(String titre, LocalDate echeance) {
        if (titre == null || titre.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide.");
        }
        Tache tache = new Tache(prochainId, titre.trim(), Tache.Priorite.NORMALE, echeance);
        taches.add(tache);
        prochainId++;
        return tache;
    }

    /** @return une copie non modifiable de la liste des tâches. */
    public List<Tache> getTaches() {
        return Collections.unmodifiableList(new ArrayList<>(taches));
    }
}
