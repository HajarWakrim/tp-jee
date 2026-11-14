package ma.app.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.app.model.ProduitDAO;

/** Crée UN SEUL DAO au démarrage de l'application et le range dans le ServletContext. */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        sce.getServletContext().setAttribute("produitDAO", new ProduitDAO());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // rien à libérer pour un DAO en mémoire
    }
}
