package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import ma.eniad.app.service.PanierService;
import ma.eniad.app.service.RegleMetierException;

/**
 * Panier (TP 5).
 * Le PanierService (@Stateful) n'est PAS injecté dans un champ : la servlet est partagée par tous
 * les utilisateurs. On le cherche par JNDI une fois par utilisateur et on le range dans SA session HTTP.
 */
@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private static final String ATTRIBUT_PANIER = "panier";

    // GET : afficher le panier
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PanierService panier = panier(req.getSession());
        req.setAttribute("lignes", panier.getLignes());
        req.setAttribute("total", panier.getTotal());
        req.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(req, resp);
    }

    // POST : action = ajouter | retirer | commander
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        PanierService panier = panier(session);
        String action = req.getParameter("action");
        // "Au panier" vient de la liste des produits : on y revient
        String retour = "ajouter".equals(action) ? "/produits" : "/panier";

        try {
            if ("ajouter".equals(action)) {
                long produitId = Long.parseLong(req.getParameter("produitId"));
                int quantite = Integer.parseInt(req.getParameter("quantite"));
                panier.ajouter(produitId, quantite);
                session.setAttribute("flash", quantite + " article(s) ajouté(s) au panier.");

            } else if ("retirer".equals(action)) {
                panier.retirer(Long.parseLong(req.getParameter("produitId")));
                session.setAttribute("flash", "Produit retiré du panier.");

            } else if ("commander".equals(action)) {
                panier.commander();                     // @Remove : le bean est détruit
                session.removeAttribute(ATTRIBUT_PANIER);
                session.setAttribute("flash", "Commande validée : merci !");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashErreur", "La quantité doit être un entier strictement positif.");
        } catch (RegleMetierException e) {
            // ex. stock insuffisant : transaction annulée, panier conservé (retainIfException)
            session.setAttribute("flashErreur", e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + retour);   // PRG
    }

    /** Le panier de CET utilisateur : recherche JNDI la première fois, puis rangé en session. */
    private PanierService panier(HttpSession session) throws ServletException {
        PanierService panier = (PanierService) session.getAttribute(ATTRIBUT_PANIER);
        if (panier == null) {
            try {
                panier = (PanierService) new InitialContext().lookup("java:module/PanierService");
            } catch (NamingException e) {
                throw new ServletException("Panier introuvable", e);
            }
            session.setAttribute(ATTRIBUT_PANIER, panier);
        }
        return panier;
    }
}
