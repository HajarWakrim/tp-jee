package ma.app.model;

import java.math.BigDecimal;
import java.util.Date;

/** Une ligne de l'historique des ventes (bonus). */
public class Vente {

    private Long id;
    private Long produitId;
    private String nomProduit;
    private int quantite;
    private BigDecimal prixUnitaire;
    private Date dateVente;

    /** ${vente.total} dans la JSP */
    public BigDecimal getTotal() {
        return prixUnitaire == null ? BigDecimal.ZERO : prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProduitId() { return produitId; }
    public void setProduitId(Long produitId) { this.produitId = produitId; }

    public String getNomProduit() { return nomProduit; }
    public void setNomProduit(String nomProduit) { this.nomProduit = nomProduit; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public Date getDateVente() { return dateVente; }
    public void setDateVente(Date dateVente) { this.dateVente = dateVente; }
}
