package ma.app.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import ma.app.model.Produit;
import ma.eniad.app.service.CatalogueService;
import ma.eniad.app.service.RegleMetierException;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private static final String VUE_LISTE = "/WEB-INF/views/produits/list.jsp";
    private static final String VUE_FORM = "/WEB-INF/views/produits/form.jsp";

    // TP 5 : la servlet n'utilise plus que le service métier, injecté par le conteneur
    @EJB
    private CatalogueService catalogue;

    // ======================= GET =======================
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("new".equals(action)) {
            req.setAttribute("produit", new Produit());
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);

        } else if ("edit".equals(action)) {
            Optional<Produit> p = chercher(req.getParameter("id"));
            if (p.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit introuvable");
                return;
            }
            req.setAttribute("produit", p.get());
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);

        } else {
            // Liste avec recherche (q) et tri (tri) facultatifs
            req.setAttribute("produits", catalogue.lister(req.getParameter("q"), req.getParameter("tri")));
            req.getRequestDispatcher(VUE_LISTE).forward(req, resp);
        }
    }

    // ======================= POST =======================
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();

        // ---- Suppression ----
        if ("delete".equals(req.getParameter("action"))) {
            Optional<Produit> p = chercher(req.getParameter("id"));
            if (p.isPresent()) {
                try {
                    catalogue.supprimer(p.get().getId());
                    session.setAttribute("flash", "Produit « " + p.get().getNom() + " » supprimé.");
                } catch (RegleMetierException e) {
                    // refus métier : le produit a déjà été vendu
                    session.setAttribute("flashErreur", e.getMessage());
                }
            }
            resp.sendRedirect(req.getContextPath() + "/produits");   // PRG
            return;
        }

        // ---- Lecture des champs ----
        String idStr = req.getParameter("id");
        String nom = nettoyer(req.getParameter("nom"));
        String description = nettoyer(req.getParameter("description"));
        String prixStr = nettoyer(req.getParameter("prix"));
        String stockStr = nettoyer(req.getParameter("stock"));

        Long id = null;
        if (idStr != null && !idStr.isBlank()) {
            Optional<Produit> existant = chercher(idStr);
            if (existant.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit introuvable");
                return;
            }
            id = existant.get().getId();
        }

        // ---- Validation (identique au TP 3) ----
        Map<String, String> erreurs = new HashMap<>();

        if (nom.isEmpty()) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else if (nom.length() < 2 || nom.length() > 50) {
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères.");
        }

        BigDecimal prix = null;
        if (prixStr.isEmpty()) {
            erreurs.put("prix", "Le prix est obligatoire.");
        } else {
            try {
                prix = new BigDecimal(prixStr.replace(',', '.'));
                if (prix.signum() <= 0) {
                    erreurs.put("prix", "Le prix doit être strictement positif.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("prix", "Le prix doit être un nombre (ex : 99.90).");
            }
        }

        int stock = 0;
        if (!stockStr.isEmpty()) {
            try {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) {
                    erreurs.put("stock", "Le stock ne peut pas être négatif.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("stock", "Le stock doit être un nombre entier.");
            }
        }

        if (description.length() > 255) {
            erreurs.put("description", "La description ne doit pas dépasser 255 caractères.");
        }

        Produit produit = new Produit(id, nom, description, prix, stock);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", produit);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            return;
        }

        // ---- Enregistrement : création ou modification ----
        boolean creation = (id == null);
        catalogue.enregistrer(produit);   // création si id null, modification sinon
        if (creation) {
            session.setAttribute("flash", "Produit « " + produit.getNom() + " » ajouté (id " + produit.getId() + ").");
        } else {
            session.setAttribute("flash", "Produit « " + produit.getNom() + " » modifié.");
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    // ======================= Utilitaires =======================
    private Optional<Produit> chercher(String idTexte) {
        try {
            return idTexte == null ? Optional.empty() : catalogue.trouver(Long.parseLong(idTexte.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static String nettoyer(String s) {
        return s == null ? "" : s.trim();
    }
}
