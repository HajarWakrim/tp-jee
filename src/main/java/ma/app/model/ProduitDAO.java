package ma.app.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** DAO en mémoire, thread-safe (aucune classe jakarta.servlet ici). */
public class ProduitDAO {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDAO() {
        save(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        save(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
    }

    /** Tous les produits, triés par id. */
    public List<Produit> findAll() {
        List<Produit> liste = new ArrayList<>(produits.values());
        liste.sort(Comparator.comparing(Produit::getId));
        return liste;
    }

    /** Produits dont le nom contient q (sans tenir compte de la casse). */
    public List<Produit> findByNom(String q) {
        String motif = q.trim().toLowerCase();
        List<Produit> resultat = new ArrayList<>();
        for (Produit p : findAll()) {
            if (p.getNom() != null && p.getNom().toLowerCase().contains(motif)) {
                resultat.add(p);
            }
        }
        return resultat;
    }

    /** Le produit d'identifiant id, ou null s'il n'existe pas. */
    public Produit findById(Long id) {
        return id == null ? null : produits.get(id);
    }

    /** Crée (id attribué automatiquement) ou met à jour le produit. */
    public void save(Produit p) {
        if (p.getId() == null) {
            p.setId(sequence.incrementAndGet());
        }
        produits.put(p.getId(), p);
    }

    public void delete(Long id) {
        if (id != null) {
            produits.remove(id);
        }
    }
}
