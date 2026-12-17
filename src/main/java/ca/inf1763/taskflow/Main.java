package ca.inf1763.taskflow;

import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Point d'entrée principal de l'application TaskFlow.
 */
public class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final String OPTION_AJOUTER_TITRE = "1";
    private static final String OPTION_AJOUTER_PRIORITE = "2";
    private static final String OPTION_AJOUTER_ECHEANCE = "3";
    private static final String OPTION_AFFICHER = "4";
    private static final String OPTION_MARQUER_TERMINEE = "5";
    private static final String OPTION_MODIFIER_PRIORITE = "6";
    private static final String OPTION_MODIFIER_ECHEANCE = "7";
    private static final String OPTION_RETIRER_ECHEANCE = "8";
    private static final String OPTION_SAUVEGARDER = "9";
    private static final String OPTION_EXPORTER_EXCEL = "10";
    private static final String OPTION_ENVOYER_RAPPORT = "11";
    private static final String OPTION_QUITTER = "0";

    public static void main(String[] args) {
        LOG.info("Démarrage de TaskFlow");
        ConfigurationTaskFlow configuration;
        try {
            configuration = ConfigurationTaskFlow.charger();
        } catch (IllegalStateException e) {
            LOG.error("Échec du chargement de la configuration : {}", e.getMessage());
            System.err.println("ERREUR DE CONFIGURATION : " + e.getMessage());
            System.exit(1);
            return;
        }
        LOG.info("Environnement actif : {}", configuration.getEnvironnement());
        try {
            executer(configuration);
        } finally {
            LOG.info("Arrêt de TaskFlow");
        }
    }

    private static void executer(ConfigurationTaskFlow configuration) {
        Scanner scanner = new Scanner(System.in);
        GestionnaireFichier gestionnaireFichier = new GestionnaireFichier(configuration.getCheminDonnees());
        GestionnaireTaches gestionnaireTaches = new GestionnaireTaches();

        VueConsole vue = new VueConsole();
        SaisieUtilisateur saisieUtilisateur = new SaisieUtilisateur(scanner, vue);
        ServiceRapports serviceRapports = new ServiceRapports();

        // US-11 & US-09 : Rechargement des données et vérification de conformité
        try {
            int nombreTachesRechargees = gestionnaireTaches.chargerAutomatiquement(gestionnaireFichier);
            LOG.info("{} tâche(s) rechargée(s)", nombreTachesRechargees);
            if (nombreTachesRechargees > 0) {
                vue.afficherDonneesRechargees(nombreTachesRechargees);
                vue.afficherResumeTaches(gestionnaireTaches.getTaches(), nombreTachesRechargees);
            } else {
                vue.afficherDemarrageSansDonnees();
            }
        } catch (FichierCorrompuException e) {
            LOG.error("Fichier de données corrompu ou mal formé");
            vue.afficherFichierCorrompu(e.getMessage());
            return;
        } catch (Exception e) {
            LOG.error("Erreur d'accès au fichier de données");
            vue.afficherErreurAccesFichier(e.getMessage());
            return;
        }

        vue.afficherBanniereDemarrage();

        boolean continuer = true;

        while (continuer) {
            vue.afficherMenu();
            vue.afficherInviteChoix();
            if (!scanner.hasNextLine()) {
                LOG.info("Fin du flux d'entrée détectée, arrêt propre de l'application");
                break;
            }
            String choix = scanner.nextLine().trim();

            switch (choix) {
                case OPTION_AJOUTER_TITRE:
                    saisieUtilisateur.ajouterTacheTitreInteractive(gestionnaireTaches);
                    break;
                case OPTION_AJOUTER_PRIORITE:
                    saisieUtilisateur.ajouterTachePrioriteInteractive(gestionnaireTaches);
                    break;
                case OPTION_AJOUTER_ECHEANCE:
                    saisieUtilisateur.ajouterTacheEcheanceInteractive(gestionnaireTaches);
                    break;
                case OPTION_AFFICHER:
                    vue.afficherTaches(gestionnaireTaches.getTaches());
                    break;
                case OPTION_MARQUER_TERMINEE:
                    saisieUtilisateur.marquerTermineeInteractive(gestionnaireTaches);
                    break;
                case OPTION_MODIFIER_PRIORITE:
                    saisieUtilisateur.modifierPrioriteInteractive(gestionnaireTaches);
                    break;
                case OPTION_MODIFIER_ECHEANCE:
                    saisieUtilisateur.modifierEcheanceInteractive(gestionnaireTaches);
                    break;
                case OPTION_RETIRER_ECHEANCE:
                    saisieUtilisateur.retirerEcheanceInteractive(gestionnaireTaches);
                    break;
                case OPTION_SAUVEGARDER:
                    saisieUtilisateur.sauvegarderInteractive(gestionnaireTaches, gestionnaireFichier);
                    break;
                case OPTION_EXPORTER_EXCEL:
                case "e":
                case "E":
                    saisieUtilisateur.exporterExcelInteractive(
                            gestionnaireTaches, configuration.getCheminExportExcelParDefaut());
                    break;
                case OPTION_ENVOYER_RAPPORT:
                case "r":
                case "R":
                    executerEnvoiRapportSimule(gestionnaireTaches, serviceRapports, configuration, vue);
                    break;
                case OPTION_QUITTER:
                    vue.afficherAuRevoir();
                    continuer = false;
                    break;
                default:
                    vue.afficherOptionInvalide();
                    LOG.warn("Option de menu invalide refusée : {}", choix);
            }
        }
    }

    private static void executerEnvoiRapportSimule(
            GestionnaireTaches gestionnaireTaches,
            ServiceRapports serviceRapports,
            ConfigurationTaskFlow configuration,
            VueConsole vue) {
        try {
            ServiceRapports.ResultatRapportSimule resultat = serviceRapports.simulerEnvoiRapport(
                    gestionnaireTaches.getTaches(),
                    configuration.getRapportsUrl(),
                    configuration.getRapportsCle());
            vue.afficherRapportSimule(resultat);
        } catch (IllegalArgumentException e) {
            LOG.warn("Échec de la simulation d'envoi de rapport : paramètre de configuration manquant ou invalide");
            vue.afficherErreurRapport(e.getMessage());
        }
    }
}
