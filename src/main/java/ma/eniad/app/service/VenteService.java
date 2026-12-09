package ma.eniad.app.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ma.app.model.Produit;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;

/**
 * Vente d'un produit. Aucun commit ni rollback : la transaction est DÉCLARATIVE.
 * Par défaut (@TransactionAttribute REQUIRED), le conteneur démarre une transaction avant vendre()
 * (ou rejoint celle de l'appelant, ex. PanierService.commander), puis valide ou annule à la fin.
 */
@Stateless
public class VenteService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être strictement positive.");
        }
        Produit produit = produitDao.trouverParId(produitId)
                .orElseThrow(() -> new RegleMetierException("Le produit " + produitId + " n'existe pas."));

        // 1. diminuer le stock (false si stock insuffisant)
        if (!produitDao.diminuerStock(produitId, quantite)) {
            throw new StockInsuffisantException(produit.getNom(), produit.getStock(), quantite);
        }
        // 2. enregistrer la vente
        venteDao.enregistrer(produitId, quantite);
    }
}
