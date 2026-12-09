package ma.eniad.app.service;

/** Refus métier : la quantité demandée dépasse le stock disponible. */
public class StockInsuffisantException extends RegleMetierException {

    public StockInsuffisantException(String nomProduit, int stockDisponible, int quantiteDemandee) {
        super("Stock insuffisant pour « " + nomProduit + " » : " + quantiteDemandee
                + " demandé(s), " + stockDisponible + " disponible(s).");
    }
}
