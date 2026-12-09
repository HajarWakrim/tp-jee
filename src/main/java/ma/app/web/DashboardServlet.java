package ma.app.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import ma.eniad.app.service.CatalogueService;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @EJB
    private CatalogueService catalogue;   // TP 5

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 1. récupérer "user" sans créer de session (le filtre garantit qu'il existe)
        HttpSession session = req.getSession(false);
        String user = (String) session.getAttribute("user");

        // 2. le placer dans la requête
        req.setAttribute("user", user);

        // (en plus) nombre de produits pour le tableau de bord
        req.setAttribute("nbProduits", catalogue.lister(null, null).size());

        // 3. forward vers la vue
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
