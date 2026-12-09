package ma.app.web;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import ma.eniad.app.service.RegleMetierException;
import ma.eniad.app.service.VenteService;

/** Vente directe d'un produit (POST /ventes). TP 5 : passe par VenteService. */
@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    @EJB
    private VenteService venteService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        long produitId;
        int quantite;

        // 1. Valider le format de la quantité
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
            // 2. Appeler le service + message flash (succès ou refus métier)
            try {
                venteService.vendre(produitId, quantite);
                session.setAttribute("flash", "Vente enregistrée : " + quantite + " unité(s).");
            } catch (RegleMetierException e) {   // dont StockInsuffisantException
                session.setAttribute("flashErreur", e.getMessage());
            }
        }

        // 3. Redirection vers la liste (PRG)
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
