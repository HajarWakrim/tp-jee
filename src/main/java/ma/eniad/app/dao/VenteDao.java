package ma.eniad.app.dao;

public interface VenteDao {

    /** Enregistre une vente avec le prix actuel du produit. */
    void enregistrer(long produitId, int quantite);

    /** Nombre de ventes d'un produit (pour refuser sa suppression). */
    long compterPourProduit(long produitId);
}
