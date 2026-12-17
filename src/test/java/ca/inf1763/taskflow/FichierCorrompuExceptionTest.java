package ca.inf1763.taskflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.IOException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests unitaires de FichierCorrompuException")
class FichierCorrompuExceptionTest {

    @Test
    @DisplayName("Construire l'exception avec un message seulement")
    void construireAvecMessageSeulement() {
        // Arrange
        String message = "Fichier de données corrompu";

        // Act
        FichierCorrompuException exception = new FichierCorrompuException(message);

        // Assert
        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    @DisplayName("Construire l'exception avec un message et une cause")
    void construireAvecMessageEtCause() {
        // Arrange
        String message = "Fichier de données corrompu";
        IOException cause = new IOException("Erreur de lecture");

        // Act
        FichierCorrompuException exception = new FichierCorrompuException(message, cause);

        // Assert
        assertEquals(message, exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
