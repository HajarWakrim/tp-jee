package ma.eniad.app.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

/**
 * Ventes en JDBC. TP 5 : plus aucun commit ni rollback ici,
 * c'est le conteneur EJB qui gère la transaction.
 */
@ApplicationScoped
public class VenteDaoJdbc implements VenteDao {

    // le prix unitaire est recopié depuis produit au moment de la vente
    private static final String SQL_ENREGISTRER =
            "INSERT INTO vente (produit_id, quantite, prix_unitaire) "
          + "SELECT id, ?, prix FROM produit WHERE id = ?";
    private static final String SQL_COMPTER =
            "SELECT COUNT(*) FROM vente WHERE produit_id = ?";

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public void enregistrer(long produitId, int quantite) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_ENREGISTRER)) {
            ps.setInt(1, quantite);
            ps.setLong(2, produitId);
            if (ps.executeUpdate() != 1) {
                throw new DonneesException("Le produit " + produitId + " n'existe pas");
            }
        } catch (SQLException e) {
            throw new DonneesException("La vente n'a pas pu être enregistrée", e);
        }
    }

    @Override
    public long compterPourProduit(long produitId) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_COMPTER)) {
            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de compter les ventes", e);
        }
    }
}
