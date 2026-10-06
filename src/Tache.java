import java.time.LocalDate;

/**
 * Représente une tâche gérée par l'application TaskFlow.
 */
public class Tache {

    /** Niveaux de priorité possibles pour une tâche. */
    public enum Priorite {
        BASSE,
        NORMALE,
        ELEVEE
    }

    /** Statuts possibles pour une tâche. */
    public enum Statut {
        A_FAIRE,
        EN_COURS,
        TERMINEE
    }

    private final int id;
    private final String titre;
    private Priorite priorite;
    private LocalDate echeance;
    private Statut statut;

    /**
     * Crée une tâche avec les valeurs par défaut : priorité Normale,
     * aucune échéance et statut À faire.
     */
    public Tache(int id, String titre) {
        this(id, titre, Priorite.NORMALE, null);
    }

    public Tache(int id, String titre, Priorite priorite, LocalDate echeance) {
        this.id = id;
        this.titre = titre;
        this.priorite = priorite;
        this.echeance = echeance;
        this.statut = Statut.A_FAIRE;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    /** @return l'échéance de la tâche, ou {@code null} si aucune n'est définie. */
    public LocalDate getEcheance() {
        return echeance;
    }

    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    @Override
    public String toString() {
        String echeanceAffichee = (echeance != null) ? echeance.toString() : "aucune";
        return "#" + id + " [" + statut + "] " + titre
                + " (priorité : " + priorite + ", échéance : " + echeanceAffichee + ")";
    }
}
