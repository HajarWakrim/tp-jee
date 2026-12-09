package ma.eniad.app.service;

import jakarta.ejb.ApplicationException;

/**
 * Refus métier (produit déjà vendu, stock insuffisant, quantité invalide...).
 * Non vérifiée. rollback = true : le conteneur annule la transaction,
 * et l'exception arrive telle quelle dans la servlet.
 */
@ApplicationException(rollback = true)
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
