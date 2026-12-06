package ma.eniad.app.dao;

/** Erreur d'accès aux données. Non vérifiée : le contrôleur n'est pas obligé de l'attraper. */
public class DonneesException extends RuntimeException {

    public DonneesException(String message) {
        super(message);
    }

    public DonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}
