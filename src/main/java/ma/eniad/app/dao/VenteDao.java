package ma.eniad.app.dao;

public interface VenteDao {

    /** Diminue le stock et enregistre la vente, dans une seule transaction. */
    void vendre(long produitId, int quantite);
}
