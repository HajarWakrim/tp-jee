package ma.eniad.app.dao;

import java.util.List;
import java.util.Optional;
import ma.app.model.Produit;

/** Contrat d'accès aux produits : le contrôleur ne connaît que cette interface. */
public interface ProduitDao {

    List<Produit> trouverTous();

    /** motCle et tri peuvent être null. tri : nom (défaut), prix, prix_desc, stock. */
    List<Produit> rechercher(String motCle, String tri);

    Optional<Produit> trouverParId(long id);

    /** Renvoie le produit avec son id. */
    Produit creer(Produit produit);

    void modifier(Produit produit);

    void supprimer(long id);

    /** TP 5 : diminue le stock ; renvoie false si le stock est insuffisant. */
    boolean diminuerStock(long id, int quantite);
}
