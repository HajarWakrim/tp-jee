package ma.eniad.app.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import ma.app.model.Produit;

/** Ancien ProduitDAO du TP 3 : données en mémoire, perdues au redémarrage. */
public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        creer(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String filtre = motCle == null ? "" : motCle.trim().toLowerCase();
        List<Produit> resultat = new ArrayList<>();
        for (Produit p : produits.values()) {
            if (p.getNom().toLowerCase().contains(filtre)) {
                resultat.add(p);
            }
        }
        resultat.sort(comparateur(tri));
        return resultat;
    }

    private static Comparator<Produit> comparateur(String tri) {
        if (tri == null) {
            tri = "nom";
        }
        switch (tri) {
            case "prix":      return Comparator.comparing(Produit::getPrix);
            case "prix_desc": return Comparator.comparing(Produit::getPrix).reversed();
            case "stock":     return Comparator.comparingInt(Produit::getStock);
            default:          return Comparator.comparing(p -> p.getNom().toLowerCase());
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        produits.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}
