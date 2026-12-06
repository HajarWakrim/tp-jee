package ma.app.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.eniad.app.dao.ProduitDaoJdbc;
import ma.eniad.app.dao.VenteDaoJdbc;

/** Crée les DAO une seule fois au démarrage et les range dans le ServletContext. */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext application = sce.getServletContext();

        // TP 3 : application.setAttribute("produitDao", new ma.eniad.app.dao.ProduitDaoMemoire());
        application.setAttribute("produitDao", new ProduitDaoJdbc());   // TP 4 : seule ligne changée
        application.setAttribute("venteDao", new VenteDaoJdbc());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // rien à libérer : chaque méthode du DAO ferme sa connexion
    }
}
