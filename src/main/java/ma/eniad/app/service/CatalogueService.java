package ma.eniad.app.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;
import ma.app.model.Produit;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;

/** Règles métier du catalogue. Chaque méthode s'exécute dans une transaction gérée par le conteneur. */
@Stateless
public class CatalogueService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public List<Produit> lister(String motCle, String tri) {
        return produitDao.rechercher(motCle, tri);
    }

    public Optional<Produit> trouver(long id) {
        return produitDao.trouverParId(id);
    }

    /** Création si l'id est null, modification sinon. */
    public Produit enregistrer(Produit produit) {
        if (produit.getId() == null) {
            return produitDao.creer(produit);
        }
        if (produitDao.trouverParId(produit.getId()).isEmpty()) {
            throw new RegleMetierException("Le produit " + produit.getId() + " n'existe pas.");
        }
        produitDao.modifier(produit);
        return produit;
    }

    /** Refusé si le produit a déjà été vendu (on vérifie AVANT de supprimer). */
    public void supprimer(long id) {
        Produit produit = produitDao.trouverParId(id)
                .orElseThrow(() -> new RegleMetierException("Le produit " + id + " n'existe pas."));

        if (venteDao.compterPourProduit(id) > 0) {
            throw new RegleMetierException("Impossible de supprimer « " + produit.getNom()
                    + " » : ce produit a déjà été vendu.");
        }
        produitDao.supprimer(id);
    }
}
