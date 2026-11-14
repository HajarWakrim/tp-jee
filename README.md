# TP 3 : Du Servlet au MVC

Mini-site de gestion de produits (suite du TP 2), restructuré selon le pattern **MVC** (Modèle – Vue – Contrôleur).

**Technologies :** Java 17 · Jakarta EE (Servlet 6.0, JSP, JSTL 3) · Apache Tomcat 10.1 · Maven

## Fonctionnalités

- Connexion / déconnexion avec session (`admin` / `password`)
- Tableau de bord protégé
- CRUD des produits : liste, ajout, modification, suppression
- Validation du formulaire avec erreurs affichées sous chaque champ
- Message flash après chaque action réussie
- Filtre d'authentification (`AuthFilter`) qui protège toutes les pages
- Bonus : thème clair / sombre (cookie), recherche par nom, retour à la page demandée après connexion

## Architecture

```
src/main/
├── java/ma/app/
│   ├── model/        Produit (entité), ProduitDAO (données en mémoire)
│   ├── web/          LoginServlet, LogoutServlet, DashboardServlet, ProduitServlet, ThemeServlet
│   ├── filter/       AuthFilter (contrôle d'accès)
│   └── listener/     AppInitListener (crée le DAO au démarrage)
└── webapp/
    ├── css/style.css
    └── WEB-INF/views/   login.jsp, dashboard.jsp, header.jsp, footer.jsp,
                         produits/list.jsp, produits/form.jsp
```

- **Modèle** : `Produit` et `ProduitDAO`, sans aucune classe `jakarta.servlet`.
- **Vue** : JSP sous `WEB-INF/views`, uniquement EL et JSTL (aucun scriptlet).
- **Contrôleur** : les servlets lisent la requête, appellent le DAO et font un *forward* vers la vue.

## Lancer le projet

1. Eclipse : `File > Import > Maven > Existing Maven Projects`
2. Clic droit sur le projet → `Maven > Update Project`
3. `Run As > Run on Server` → Tomcat v10.1
4. Ouvrir `http://localhost:8080/tp3/` et se connecter avec **admin / password**

## Réponses aux questions

Voir le fichier [REPONSES.md](REPONSES.md).

## Auteur

**Hajar Wakrim**, GINF2, ENSIAD Berkane
Module JEE, Pr. Hayat OUADI