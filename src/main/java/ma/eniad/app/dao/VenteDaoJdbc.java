package ma.eniad.app.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Ventes en JDBC : la vente = 2 écritures dans UNE transaction. */
public class VenteDaoJdbc implements VenteDao {

    // FOR UPDATE verrouille la ligne : deux ventes simultanées ne peuvent pas lire le même stock
    private static final String SQL_LIRE_PRODUIT =
            "SELECT nom, prix, stock FROM produit WHERE id = ? FOR UPDATE";
    private static final String SQL_DIMINUER_STOCK =
            "UPDATE produit SET stock = stock - ? WHERE id = ?";
    private static final String SQL_INSERER_VENTE =
            "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";

    @Override
    public void vendre(long produitId, int quantite) {
        try (Connection cn = FabriqueConnexion.getConnexion()) {
            cn.setAutoCommit(false);                       // début de la transaction
            try {
                String nom;
                BigDecimal prix;
                int stock;

                // 1. lire le produit (prix actuel et stock)
                try (PreparedStatement ps = cn.prepareStatement(SQL_LIRE_PRODUIT)) {
                    ps.setLong(1, produitId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new DonneesException("Le produit " + produitId + " n'existe pas");
                        }
                        nom = rs.getString("nom");
                        prix = rs.getBigDecimal("prix");
                        stock = rs.getInt("stock");
                    }
                }
                if (stock < quantite) {
                    throw new StockInsuffisantException(nom, stock, quantite);
                }

                // 2. diminuer le stock
                try (PreparedStatement ps = cn.prepareStatement(SQL_DIMINUER_STOCK)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.executeUpdate();
                }

                // 3. enregistrer la vente avec le prix du moment
                try (PreparedStatement ps = cn.prepareStatement(SQL_INSERER_VENTE)) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);
                    ps.executeUpdate();
                }

                cn.commit();                               // tout a réussi : on valide
            } catch (SQLException | RuntimeException e) {
                cn.rollback();                             // une erreur : on annule TOUT
                throw e;
            }
        } catch (SQLException e) {
            throw new DonneesException("La vente n'a pas pu être enregistrée", e);
        }
    }
}
