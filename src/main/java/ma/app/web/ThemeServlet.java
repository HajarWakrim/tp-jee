package ma.app.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Bonus : bascule le cookie "theme" (clair / dark) puis revient à la page précédente. */
@WebServlet("/theme")
public class ThemeServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String valeur = "dark".equals(req.getParameter("valeur")) ? "dark" : "light";

        Cookie cookie = new Cookie("theme", valeur);
        cookie.setMaxAge(30 * 24 * 60 * 60); // 30 jours
        cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        resp.addCookie(cookie);

        String retour = req.getParameter("retour");
        // on n'accepte qu'un chemin interne à l'application (pas de redirection vers un autre site)
        if (retour == null || !retour.startsWith(req.getContextPath() + "/") || retour.startsWith("//")) {
            retour = req.getContextPath() + "/dashboard";
        }
        resp.sendRedirect(retour);
    }
}
