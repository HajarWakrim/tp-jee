package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ma.app.model.Produit;
import ma.app.model.ProduitDAO;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private static final String VUE_LISTE = "/WEB-INF/views/produits/list.jsp";
    private static final String VUE_FORM = "/WEB-INF/views/produits/form.jsp";

    private ProduitDAO dao;

    @Override
    public void init() {
        dao = (ProduitDAO) getServletContext().getAttribute("produitDAO");
    }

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
            Produit p = dao.findById(lireId(req.getParameter("id")));
            if (p == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit introuvable");
                return;
            }
            req.setAttribute("produit", p);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);

        } else {
            // Liste (avec recherche facultative : /produits?q=lap)
            String q = req.getParameter("q");
            List<Produit> produits = (q == null || q.isBlank()) ? dao.findAll() : dao.findByNom(q);
            req.setAttribute("produits", produits);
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
            Produit p = dao.findById(lireId(req.getParameter("id")));
            if (p != null) {
                dao.delete(p.getId());
                session.setAttribute("flash", "Produit « " + p.getNom() + " » supprimé.");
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
            id = lireId(idStr);
            if (id == null || dao.findById(id) == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit introuvable");
                return;
            }
        }

        // ---- Validation ----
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

        // ---- Erreurs : ré-afficher le formulaire (FORWARD) ----
        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", produit);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            return;
        }

        // ---- Succès : enregistrer, message flash, REDIRECT (pattern PRG) ----
        dao.save(produit);
        session.setAttribute("flash", "Produit « " + produit.getNom() + " » enregistré.");
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    // ======================= Utilitaires =======================
    private static Long lireId(String s) {
        try {
            return s == null ? null : Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String nettoyer(String s) {
        return s == null ? "" : s.trim();
    }
}
