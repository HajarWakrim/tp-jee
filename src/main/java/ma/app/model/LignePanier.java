package ma.app.model;

import java.math.BigDecimal;

/** Une ligne du panier : produit, quantité et sous-total. */
public class LignePanier {

    private final Produit produit;
    private final int quantite;

    public LignePanier(Produit produit, int quantite) {
        this.produit = produit;
        this.quantite = quantite;
    }

    public Produit getProduit() {
        return produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getSousTotal() {
        return produit.getPrix().multiply(BigDecimal.valueOf(quantite));
    }
}
