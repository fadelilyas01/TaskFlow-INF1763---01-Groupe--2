package ca.inf1763.taskflow;

/**
 * Exception levée lorsqu'un fichier de données est corrompu, mal formé ou illisible (US-11).
 */
public class FichierCorrompuException extends Exception {

    public FichierCorrompuException(String message) {
        super(message);
    }

    public FichierCorrompuException(String message, Throwable cause) {
        super(message, cause);
    }
}
