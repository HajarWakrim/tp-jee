package ma.app.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import ma.eniad.app.dao.StockInsuffisantException;
import ma.eniad.app.dao.VenteDao;

/** TP 4 : vente d'un produit (POST /ventes). */
@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;

    @Override
    public void init() {
        venteDao = (VenteDao) getServletContext().getAttribute("venteDao");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        long produitId;
        int quantite;

        // 1. Valider la quantité
        try {
            produitId = Long.parseLong(req.getParameter("produitId"));
            quantite = Integer.parseInt(req.getParameter("quantite"));
        } catch (NumberFormatException | NullPointerException e) {
            produitId = -1;
            quantite = 0;
        }

        if (produitId <= 0 || quantite <= 0) {
            session.setAttribute("flashErreur", "La quantité doit être un entier strictement positif.");
        } else {
            // 2. Appeler le DAO + message flash (succès ou stock insuffisant)
            try {
                venteDao.vendre(produitId, quantite);
                session.setAttribute("flash", "Vente enregistrée : " + quantite + " unité(s).");
            } catch (StockInsuffisantException e) {
                session.setAttribute("flashErreur", e.getMessage());
            }
        }

        // 3. Redirection vers la liste (PRG)
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
