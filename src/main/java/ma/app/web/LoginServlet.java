package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VUE = "/WEB-INF/views/login.jsp";

    // GET : afficher le formulaire
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VUE).forward(req, resp);
    }

    // POST : vérifier les identifiants
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if ("admin".equals(username) && "password".equals(password)) {
            HttpSession session = req.getSession();
            session.setAttribute("user", username);
            session.setMaxInactiveInterval(30 * 60); // 30 min

            // Bonus : revenir à la page demandée avant la connexion
            String url = (String) session.getAttribute("urlApresLogin");
            session.removeAttribute("urlApresLogin");
            if (url == null) {
                url = req.getContextPath() + "/dashboard";
            }
            resp.sendRedirect(url);                       // succès -> REDIRECT
        } else {
            req.setAttribute("erreur", "Nom d'utilisateur ou mot de passe incorrect.");
            req.setAttribute("login", username);          // on conserve le login saisi
            req.getRequestDispatcher(VUE).forward(req, resp); // échec -> FORWARD
        }
    }
}
