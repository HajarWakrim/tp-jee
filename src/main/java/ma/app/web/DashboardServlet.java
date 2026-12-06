package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import ma.eniad.app.dao.ProduitDao;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 1. récupérer "user" sans créer de session (le filtre garantit qu'il existe)
        HttpSession session = req.getSession(false);
        String user = (String) session.getAttribute("user");

        // 2. le placer dans la requête
        req.setAttribute("user", user);

        // (en plus) nombre de produits pour le tableau de bord
        ProduitDao dao = (ProduitDao) getServletContext().getAttribute("produitDao");
        req.setAttribute("nbProduits", dao.trouverTous().size());

        // 3. forward vers la vue
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
