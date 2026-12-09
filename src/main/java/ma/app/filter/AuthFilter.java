package ma.app.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Contrôle d'accès centralisé : seules les personnes connectées passent. */
@WebFilter(urlPatterns = {"/dashboard", "/produits", "/produits/*", "/ventes", "/panier"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        boolean connecte = session != null && session.getAttribute("user") != null;

        if (connecte) {
            chain.doFilter(request, response);
            return;
        }

        // Bonus : mémoriser l'URL demandée (GET uniquement) pour y revenir après connexion
        if ("GET".equals(req.getMethod())) {
            String url = req.getRequestURI();
            if (req.getQueryString() != null) {
                url += "?" + req.getQueryString();
            }
            req.getSession().setAttribute("urlApresLogin", url);
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
