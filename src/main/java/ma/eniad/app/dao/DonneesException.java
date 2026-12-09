package ma.eniad.app.dao;

import jakarta.ejb.ApplicationException;

/**
 * Erreur d'accès aux données. Non vérifiée.
 * TP 5 : @ApplicationException pour que la servlet la reçoive telle quelle (et pas enveloppée
 * dans une EJBException) : la page erreur-bd.jsp reste affichée. rollback = true : la transaction est annulée.
 */
@ApplicationException(rollback = true)
public class DonneesException extends RuntimeException {

    public DonneesException(String message) {
        super(message);
    }

    public DonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}
