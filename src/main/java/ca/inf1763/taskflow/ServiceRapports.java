package ca.inf1763.taskflow;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service métier chargé de calculer le résumé d'avancement des tâches
 * et de simuler l'envoi au service de rapports sans appel réseau (US-15).
 */
public class ServiceRapports {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceRapports.class);

    public static final String PROPRIETE_URL = "rapports.url";
    public static final String PROPRIETE_CLE = "rapports.cle";
    public static final String ENV_URL = "RAPPORTS_URL";
    public static final String ENV_CLE = "RAPPORTS_CLE";
    public static final String URL_PAR_DEFAUT = "http://localhost:8080/rapports";
    private static final int NB_CARACTERES_VISIBLES = 4;
    private static final String MASQUE_SECRET = "****";

    /**
     * Résumé agrégé des tâches par statut et nombre de tâches en retard.
     */
    public record ResumeTaches(int aFaire, int enCours, int terminees, int enRetard, int total) {
    }

    /**
     * Résultat d'un envoi simulé vers le service de rapports (sans jamais exposer la clé en clair).
     */
    public record ResultatRapportSimule(ResumeTaches resume, String urlService, String cleMasquee) {
    }

    /**
     * Calcule le nombre de tâches par statut et le nombre de tâches en retard.
     *
     * @param taches liste des tâches à analyser
     * @return résumé agrégé
     */
    public ResumeTaches calculerResume(List<Tache> taches) {
        if (taches == null) {
            throw new IllegalArgumentException("La liste de tâches ne peut pas être nulle.");
        }

        int aFaire = 0;
        int enCours = 0;
        int terminees = 0;
        int enRetard = 0;

        for (Tache tache : taches) {
            if (tache == null) {
                continue;
            }
            switch (tache.getStatut()) {
                case A_FAIRE:
                    aFaire++;
                    break;
                case EN_COURS:
                    enCours++;
                    break;
                case TERMINEE:
                    terminees++;
                    break;
            }
            if (tache.estEnRetard()) {
                enRetard++;
            }
        }

        int total = aFaire + enCours + terminees;
        return new ResumeTaches(aFaire, enCours, terminees, enRetard, total);
    }

    /**
     * Masque une clé secrète en ne conservant que ses 4 premiers caractères suivis de {@code ****}.
     * Si la clé comporte moins de 4 caractères, retourne uniquement {@code ****} pour éviter toute divulgation.
     *
     * @param cleSecrete clé secrète à masquer
     * @return clé masquée
     */
    public static String masquerCle(String cleSecrete) {
        if (cleSecrete == null || cleSecrete.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "La clé secrète du service de rapports (RAPPORTS_CLE) est obligatoire."
            );
        }
        String cleNettoyee = cleSecrete.trim();
        if (cleNettoyee.length() < NB_CARACTERES_VISIBLES) {
            return MASQUE_SECRET;
        }
        return cleNettoyee.substring(0, NB_CARACTERES_VISIBLES) + MASQUE_SECRET;
    }

    /**
     * Prépare l'envoi simulé du résumé des tâches vers le service de rapports.
     * Aucun appel réseau n'est effectué et aucun secret en clair n'est journalisé.
     *
     * @param taches     liste des tâches à résumer
     * @param urlService adresse du service de rapports issue de la configuration active
     * @param cleSecrete clé d'accès issue de la configuration active
     * @return résultat prêt à être affiché en console
     */
    public ResultatRapportSimule simulerEnvoiRapport(List<Tache> taches, String urlService, String cleSecrete) {
        if (urlService == null || urlService.trim().isEmpty()) {
            throw new IllegalArgumentException("L'adresse du service de rapports (rapports.url) est obligatoire.");
        }

        String cleMasquee = masquerCle(cleSecrete);
        ResumeTaches resume = calculerResume(taches);

        LOG.info(
            "Envoi simulé du résumé des tâches : total={}, à_faire={}, en_cours={}, terminées={}, en_retard={}",
            resume.total(), resume.aFaire(), resume.enCours(), resume.terminees(), resume.enRetard()
        );

        return new ResultatRapportSimule(resume, urlService.trim(), cleMasquee);
    }

    /**
     * Résout l'adresse du service de rapports selon l'ordre de priorité :
     * propriété système {@code -Drapports.url}, puis variable d'environnement {@code RAPPORTS_URL},
     * puis valeur par défaut locale.
     */
    public static String resoudreUrlRapports(Map<String, String> env, java.util.Properties props) {
        String depuisProp = (props != null) ? props.getProperty(PROPRIETE_URL) : null;
        if (depuisProp != null && !depuisProp.trim().isEmpty()) {
            return depuisProp.trim();
        }
        String depuisEnv = (env != null) ? env.get(ENV_URL) : null;
        if (depuisEnv != null && !depuisEnv.trim().isEmpty()) {
            return depuisEnv.trim();
        }
        return URL_PAR_DEFAUT;
    }

    /**
     * Résout la clé secrète selon l'ordre de priorité :
     * propriété système {@code -Drapports.cle}, puis variable d'environnement {@code RAPPORTS_CLE}.
     * Ne fournit jamais de valeur par défaut codée en dur.
     */
    public static String resoudreCleRapports(Map<String, String> env, java.util.Properties props) {
        String depuisProp = (props != null) ? props.getProperty(PROPRIETE_CLE) : null;
        if (depuisProp != null && !depuisProp.trim().isEmpty()) {
            return depuisProp.trim();
        }
        String depuisEnv = (env != null) ? env.get(ENV_CLE) : null;
        if (depuisEnv != null && !depuisEnv.trim().isEmpty()) {
            return depuisEnv.trim();
        }
        return null;
    }
}
