package ma.eniad.app.dao;

/** Une contrainte de la base est violée (ex. supprimer un produit déjà vendu : clé étrangère). */
public class ContrainteException extends DonneesException {

    public ContrainteException(String message, Throwable cause) {
        super(message, cause);
    }
}
