package ca.inf1763.taskflow;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Charge et valide la configuration multi-environnements de TaskFlow ({@code dev}, {@code test}, {@code prod})
 * sans recompilation du JAR, selon l'ordre de priorité strict :
 * <ol>
 *   <li>Propriété système JVM ({@code -D...})</li>
 *   <li>Variable d'environnement</li>
 *   <li>Fichier spécifique à l'environnement ({@code application-&lt;env&gt;.properties})</li>
 *   <li>Fichier de base ({@code application.properties})</li>
 * </ol>
 */
public class ConfigurationTaskFlow {

    public static final String ENV_APP_ENV = "APP_ENV";
    public static final String PROP_APP_ENV = "app.env";
    public static final String ENVIRONNEMENT_PAR_DEFAUT = "dev";
    public static final Set<String> ENVIRONNEMENTS_VALIDES = Set.of("dev", "test", "prod");

    public static final String CLE_DONNEES = "taskflow.donnees";
    public static final String ENV_DONNEES = "TASKFLOW_DONNEES";

    public static final String CLE_EXPORTS = "taskflow.exports";
    public static final String ENV_EXPORTS = "TASKFLOW_EXPORTS";

    public static final String CLE_RAPPORTS_URL = ServiceRapports.PROPRIETE_URL;
    public static final String ENV_RAPPORTS_URL = ServiceRapports.ENV_URL;

    public static final String CLE_RAPPORTS_CLE = ServiceRapports.PROPRIETE_CLE;
    public static final String ENV_RAPPORTS_CLE = ServiceRapports.ENV_CLE;

    private static final String FICHIER_BASE = "application.properties";

    private final String environnement;
    private final String cheminDonnees;
    private final String dossierExports;
    private final String rapportsUrl;
    private final String rapportsCle;

    private ConfigurationTaskFlow(
            String environnement,
            String cheminDonnees,
            String dossierExports,
            String rapportsUrl,
            String rapportsCle) {
        this.environnement = environnement;
        this.cheminDonnees = cheminDonnees;
        this.dossierExports = dossierExports;
        this.rapportsUrl = rapportsUrl;
        this.rapportsCle = rapportsCle;
    }

    /**
     * Charge la configuration à partir des variables d'environnement et propriétés système courantes.
     *
     * @return configuration validée
     * @throws IllegalStateException si {@code APP_ENV} est inconnu ou si un paramètre obligatoire manque
     */
    public static ConfigurationTaskFlow charger() {
        return charger(System.getenv(), System.getProperties());
    }

    /**
     * Charge la configuration à partir de sources injectées (testable sans modifier l'environnement système).
     *
     * @param env         variables d'environnement (peut être null)
     * @param systemProps propriétés système {@code -D} (peut être null)
     * @return configuration validée
     * @throws IllegalStateException si {@code APP_ENV} est inconnu ou si un paramètre obligatoire manque
     */
    public static ConfigurationTaskFlow charger(Map<String, String> env, Properties systemProps) {
        String environnement = resoudreEnvironnement(env, systemProps);

        Properties propsBase = chargerPropertiesClasspath(FICHIER_BASE);
        Properties propsEnv = chargerPropertiesClasspath("application-" + environnement + ".properties");

        String cheminDonnees = resoudreValeur(CLE_DONNEES, ENV_DONNEES, systemProps, env, propsEnv, propsBase);
        String dossierExports = resoudreValeur(CLE_EXPORTS, ENV_EXPORTS, systemProps, env, propsEnv, propsBase);
        String rapportsUrl = resoudreValeur(CLE_RAPPORTS_URL, ENV_RAPPORTS_URL, systemProps, env, propsEnv, propsBase);
        String rapportsCle = resoudreSecret(CLE_RAPPORTS_CLE, ENV_RAPPORTS_CLE, systemProps, env);

        if (estVide(cheminDonnees)) {
            throw new IllegalStateException(
                "Configuration invalide : le paramètre '" + CLE_DONNEES
                    + "' (variable " + ENV_DONNEES + ") est manquant ou vide."
            );
        }
        if (estVide(dossierExports)) {
            throw new IllegalStateException(
                "Configuration invalide : le paramètre '" + CLE_EXPORTS
                    + "' (variable " + ENV_EXPORTS + ") est manquant ou vide."
            );
        }
        if (estVide(rapportsUrl)) {
            throw new IllegalStateException(
                "Configuration invalide : le paramètre '" + CLE_RAPPORTS_URL
                    + "' (variable " + ENV_RAPPORTS_URL + ") est manquant ou vide."
            );
        }
        if (estVide(rapportsCle)) {
            throw new IllegalStateException(
                "Configuration invalide : la clé secrète du service de rapports est absente. "
                    + "Veuillez définir la variable d'environnement " + ENV_RAPPORTS_CLE
                    + " (ou l'option -D" + CLE_RAPPORTS_CLE + ")."
            );
        }

        return new ConfigurationTaskFlow(environnement, cheminDonnees, dossierExports, rapportsUrl, rapportsCle);
    }

    private static String resoudreEnvironnement(Map<String, String> env, Properties systemProps) {
        String brut = lirePropriete(systemProps, PROP_APP_ENV);
        if (estVide(brut)) {
            brut = lireEnv(env, ENV_APP_ENV);
        }
        if (estVide(brut)) {
            return ENVIRONNEMENT_PAR_DEFAUT;
        }
        String normalise = brut.trim().toLowerCase();
        if (!ENVIRONNEMENTS_VALIDES.contains(normalise)) {
            throw new IllegalStateException(
                "Configuration invalide : environnement " + ENV_APP_ENV + "='" + brut.trim()
                    + "' inconnu. Valeurs autorisées : dev, test, prod."
            );
        }
        return normalise;
    }

    private static Properties chargerPropertiesClasspath(String nomRessource) {
        Properties properties = new Properties();
        try (InputStream flux = ConfigurationTaskFlow.class.getClassLoader().getResourceAsStream(nomRessource)) {
            if (flux == null) {
                throw new IllegalStateException(
                    "Fichier de configuration introuvable dans le classpath : " + nomRessource
                );
            }
            try (InputStreamReader lecteur = new InputStreamReader(flux, StandardCharsets.UTF_8)) {
                properties.load(lecteur);
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                "Impossible de lire le fichier de configuration : " + nomRessource, e
            );
        }
        return properties;
    }

    private static String resoudreValeur(
            String clePropriete,
            String nomVariableEnv,
            Properties systemProps,
            Map<String, String> env,
            Properties propsEnv,
            Properties propsBase) {
        String depuisSysteme = lirePropriete(systemProps, clePropriete);
        if (!estVide(depuisSysteme)) {
            return depuisSysteme.trim();
        }
        String depuisEnv = lireEnv(env, nomVariableEnv);
        if (!estVide(depuisEnv)) {
            return depuisEnv.trim();
        }
        String depuisFichierEnv = lirePropriete(propsEnv, clePropriete);
        if (!estVide(depuisFichierEnv)) {
            return depuisFichierEnv.trim();
        }
        String depuisFichierBase = lirePropriete(propsBase, clePropriete);
        if (!estVide(depuisFichierBase)) {
            return depuisFichierBase.trim();
        }
        return null;
    }

    private static String resoudreSecret(
            String clePropriete,
            String nomVariableEnv,
            Properties systemProps,
            Map<String, String> env) {
        String depuisSysteme = lirePropriete(systemProps, clePropriete);
        if (!estVide(depuisSysteme)) {
            return depuisSysteme.trim();
        }
        String depuisEnv = lireEnv(env, nomVariableEnv);
        if (!estVide(depuisEnv)) {
            return depuisEnv.trim();
        }
        return null;
    }

    private static String lirePropriete(Properties props, String cle) {
        return (props != null) ? props.getProperty(cle) : null;
    }

    private static String lireEnv(Map<String, String> env, String cle) {
        return (env != null) ? env.get(cle) : null;
    }

    private static boolean estVide(String valeur) {
        return valeur == null || valeur.trim().isEmpty();
    }

    public String getEnvironnement() {
        return environnement;
    }

    public String getCheminDonnees() {
        return cheminDonnees;
    }

    public String getDossierExports() {
        return dossierExports;
    }

    public String getCheminExportExcelParDefaut() {
        return new File(dossierExports, ExporteurExcel.NOM_FICHIER_PAR_DEFAUT).getPath();
    }

    public String getRapportsUrl() {
        return rapportsUrl;
    }

    public String getRapportsCle() {
        return rapportsCle;
    }

    public String getRapportsCleMasquee() {
        return ServiceRapports.masquerCle(rapportsCle);
    }

    @Override
    public String toString() {
        return "ConfigurationTaskFlow{"
            + "environnement='" + environnement + '\''
            + ", cheminDonnees='" + cheminDonnees + '\''
            + ", dossierExports='" + dossierExports + '\''
            + ", rapportsUrl='" + rapportsUrl + '\''
            + ", rapportsCle='" + getRapportsCleMasquee() + '\''
            + '}';
    }
}
