package ca.inf1763.taskflow;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Représente une tâche gérée par l'application TaskFlow.
 */
public class Tache {

    /**
     * Niveaux de priorité possibles pour une tâche.
     */
    public enum Priorite {
        BASSE,
        NORMALE,
        ELEVEE;

        public static Priorite fromString(String texte) {
            if (texte == null || texte.trim().isEmpty()) {
                return NORMALE;
            }
            String s = texte.trim().toUpperCase()
                    .replace("É", "E")
                    .replace("È", "E")
                    .replace("Ê", "E");
            switch (s) {
                case "1":
                case "BASSE":
                    return BASSE;
                case "2":
                case "NORMALE":
                    return NORMALE;
                case "3":
                case "ELEVEE":
                case "ELEVE":
                    return ELEVEE;
                default:
                    throw new IllegalArgumentException("Priorité invalide : " + texte);
            }
        }
    }

    /**
     * Statuts possibles pour une tâche.
     */
    public enum Statut {
        A_FAIRE,
        EN_COURS,
        TERMINEE;

        public static Statut fromString(String texte) {
            if (texte == null || texte.trim().isEmpty()) {
                return A_FAIRE;
            }
            String s = texte.trim().toUpperCase()
                    .replace("À", "A")
                    .replace("É", "E")
                    .replace("È", "E");
            switch (s) {
                case "A_FAIRE":
                case "A FAIRE":
                    return A_FAIRE;
                case "EN_COURS":
                case "EN COURS":
                    return EN_COURS;
                case "TERMINEE":
                case "TERMINE":
                    return TERMINEE;
                default:
                    throw new IllegalArgumentException("Statut invalide : " + texte);
            }
        }
    }

    private final int id;
    private String titre;
    private Priorite priorite;
    private LocalDate echeance;
    private Statut statut;

    /**
     * Crée une tâche avec les valeurs par défaut : priorité NORMALE,
     * aucune échéance et statut A_FAIRE.
     *
     * @param id    identifiant unique de la tâche
     * @param titre titre de la tâche (ne peut être vide)
     */
    public Tache(int id, String titre) {
        this(id, titre, Priorite.NORMALE, null, Statut.A_FAIRE);
    }

    /**
     * Crée une tâche avec priorité et échéance spécifiées, statut par défaut A_FAIRE.
     *
     * @param id       identifiant unique de la tâche
     * @param titre    titre de la tâche (ne peut être vide)
     * @param priorite priorité de la tâche
     * @param echeance date d'échéance optionnelle (peut être null)
     */
    public Tache(int id, String titre, Priorite priorite, LocalDate echeance) {
        this(id, titre, priorite, echeance, Statut.A_FAIRE);
    }

    /**
     * Constructeur complet pour la création ou le rechargement de tâche.
     *
     * @param id       identifiant unique de la tâche
     * @param titre    titre de la tâche (ne peut être vide)
     * @param priorite priorité de la tâche
     * @param echeance date d'échéance optionnelle (peut être null)
     * @param statut   statut d'avancement de la tâche
     */
    public Tache(int id, String titre, Priorite priorite, LocalDate echeance, Statut statut) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant de la tâche doit être strictement positif.");
        }
        if (titre == null || titre.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide.");
        }
        if (titre.indexOf('\n') >= 0 || titre.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("Le titre ne peut pas contenir de saut de ligne.");
        }
        this.id = id;
        this.titre = titre.trim();
        this.priorite = (priorite != null) ? priorite : Priorite.NORMALE;
        this.echeance = echeance;
        this.statut = (statut != null) ? statut : Statut.A_FAIRE;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        if (titre == null || titre.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide.");
        }
        if (titre.indexOf('\n') >= 0 || titre.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("Le titre ne peut pas contenir de saut de ligne.");
        }
        this.titre = titre.trim();
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité ne peut pas être nulle.");
        }
        this.priorite = priorite;
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    /**
     * Supprime l'échéance de la tâche (repasse à l'état sans échéance) (US-07).
     */
    public void retirerEcheance() {
        this.echeance = null;
    }
    
    /**
     * Vérifie si la tâche est en retard.
     * Une tâche est en retard si son échéance est dépassée
     * et si elle n'est pas terminée.
     *
     * @return true si la tâche est en retard
     */
    public boolean estEnRetard() {
        return echeance != null
                && echeance.isBefore(LocalDate.now())
                && statut != Statut.TERMINEE;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        if (statut == null) {
            throw new IllegalArgumentException("Le statut ne peut pas être nul.");
        }
        this.statut = statut;
    }

    @Override
    public String toString() {
        String echeanceAffichee = (echeance != null) ? echeance.toString() : "aucune";
        return "#" + id + " [" + statut + "] " + titre
                + " (priorité : " + priorite + ", échéance : " + echeanceAffichee + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tache)) return false;
        Tache tache = (Tache) o;
        return id == tache.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
