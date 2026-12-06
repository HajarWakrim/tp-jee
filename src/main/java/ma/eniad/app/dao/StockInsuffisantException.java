package ma.eniad.app.dao;

/** Exception métier : la quantité demandée dépasse le stock disponible. */
public class StockInsuffisantException extends RuntimeException {

    private final int stockDisponible;

    public StockInsuffisantException(String nomProduit, int stockDisponible, int quantiteDemandee) {
        super("Stock insuffisant pour « " + nomProduit + " » : " + quantiteDemandee
                + " demandé(s), " + stockDisponible + " disponible(s).");
        this.stockDisponible = stockDisponible;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }
}
