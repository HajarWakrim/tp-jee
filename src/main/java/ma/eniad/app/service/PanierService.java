package ma.eniad.app.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ma.app.model.LignePanier;
import ma.app.model.Produit;

/** Panier d'UN utilisateur : le conteneur garde une instance par client (état conversationnel). */
@Stateful
public class PanierService implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private CatalogueService catalogue;

    @EJB
    private VenteService venteService;

    /** id du produit -> quantité (ordre d'ajout conservé) */
    private final Map<Long, Integer> quantites = new LinkedHashMap<>();

    public void ajouter(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être strictement positive.");
        }
        catalogue.trouver(produitId)
                .orElseThrow(() -> new RegleMetierException("Le produit " + produitId + " n'existe pas."));
        quantites.merge(produitId, quantite, Integer::sum);
    }

    public void retirer(long produitId) {
        quantites.remove(produitId);
    }

    public List<LignePanier> getLignes() {
        List<LignePanier> lignes = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : quantites.entrySet()) {
            Produit produit = catalogue.trouver(e.getKey()).orElse(null);
            if (produit != null) {
                lignes.add(new LignePanier(produit, e.getValue()));
            }
        }
        return lignes;
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LignePanier ligne : getLignes()) {
            total = total.add(ligne.getSousTotal());
        }
        return total;
    }

    /**
     * Vend toutes les lignes dans UNE seule transaction : si une ligne échoue, rien n'est vendu.
     * @Remove : le bean est détruit après une commande réussie.
     * retainIfException = true : en cas d'erreur, il est conservé (le panier n'est pas perdu).
     */
    @Remove(retainIfException = true)
    public void commander() {
        if (quantites.isEmpty()) {
            throw new RegleMetierException("Le panier est vide.");
        }
        for (Map.Entry<Long, Integer> e : quantites.entrySet()) {
            venteService.vendre(e.getKey(), e.getValue());
        }
        quantites.clear();
    }
}
