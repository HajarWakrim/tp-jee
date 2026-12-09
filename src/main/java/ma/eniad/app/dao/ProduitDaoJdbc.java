package ma.eniad.app.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import ma.app.model.Produit;

/** Accès aux produits dans MySQL avec JDBC. TP 5 : bean CDI, la DataSource vient du serveur (JTA). */
@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    private static final String COLONNES = "id, nom, description, prix, stock";

    private static final String SQL_PAR_ID =
            "SELECT " + COLONNES + " FROM produit WHERE id = ?";
    private static final String SQL_RECHERCHE =
            "SELECT " + COLONNES + " FROM produit WHERE nom LIKE ? ORDER BY ";
    private static final String SQL_INSERT =
            "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM produit WHERE id = ?";
    private static final String SQL_DIMINUER_STOCK =
            "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        // Le nom de colonne ne peut pas être un "?" : on le choisit dans une liste fermée (liste blanche)
        String sql = SQL_RECHERCHE + clauseTri(tri);
        String motif = "%" + (motCle == null ? "" : motCle.trim()) + "%";

        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, motif);
            try (ResultSet rs = ps.executeQuery()) {
                List<Produit> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(versProduit(rs));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de lire les produits", e);
        }
    }

    /** Seules ces valeurs fixes peuvent arriver dans le SQL : toute autre valeur donne le tri par nom. */
    private static String clauseTri(String tri) {
        if (tri == null) {
            return "nom ASC";
        }
        switch (tri) {
            case "prix":      return "prix ASC, nom ASC";
            case "prix_desc": return "prix DESC, nom ASC";
            case "stock":     return "stock ASC, nom ASC";
            default:          return "nom ASC";
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_PAR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versProduit(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de lire le produit " + id, e);
        }
    }

    @Override
    public Produit creer(Produit produit) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, produit);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    produit.setId(cles.getLong(1));   // id généré par AUTO_INCREMENT
                }
            }
            return produit;
        } catch (SQLException e) {
            throw traduire("Impossible d'ajouter le produit", e);
        }
    }

    @Override
    public void modifier(Produit produit) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_UPDATE)) {
            remplir(ps, produit);
            ps.setLong(5, produit.getId());
            if (ps.executeUpdate() == 0) {
                throw new DonneesException("Le produit " + produit.getId() + " n'existe plus");
            }
        } catch (SQLException e) {
            throw traduire("Impossible de modifier le produit", e);
        }
    }

    @Override
    public void supprimer(long id) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduire("Impossible de supprimer le produit", e);
        }
    }

    /** TP 5 : la condition "stock >= ?" empêche le stock de devenir négatif. */
    @Override
    public boolean diminuerStock(long id, int quantite) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_DIMINUER_STOCK)) {
            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traduire("Impossible de modifier le stock", e);
        }
    }

    // ------------------------------------------------------------------

    private static void remplir(PreparedStatement ps, Produit p) throws SQLException {
        ps.setString(1, p.getNom());
        ps.setString(2, p.getDescription());
        ps.setBigDecimal(3, p.getPrix());
        ps.setInt(4, p.getStock());
    }

    private static Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock"));
    }

    /** Violation de contrainte (clé étrangère, CHECK…) -> ContrainteException ; le reste -> DonneesException. */
    private static DonneesException traduire(String message, SQLException e) {
        boolean contrainte = e instanceof SQLIntegrityConstraintViolationException
                || (e.getSQLState() != null && e.getSQLState().startsWith("23"));
        return contrainte ? new ContrainteException(message, e) : new DonneesException(message, e);
    }
}
