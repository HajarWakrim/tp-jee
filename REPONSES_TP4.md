# TP 4 : Persistance JDBC — Réponses aux questions

## Question 1 : classes modifiées et classes inchangées depuis le TP 3

**Ajoutées (package `ma.eniad.app.dao`) :** `ProduitDao` (interface), `ProduitDaoMemoire` (ancien `ProduitDAO`),
`ProduitDaoJdbc`, `VenteDao`, `VenteDaoJdbc`, `FabriqueConnexion`, `DonneesException`, `ContrainteException`,
`StockInsuffisantException`. Plus `VenteServlet`, la vue `erreur-bd.jsp`, `db.properties` et le script `sql/boutique.sql`.

**Modifiées :**
- `AppInitListener` : une seule ligne change pour passer de `ProduitDaoMemoire` à `ProduitDaoJdbc` (+ création du `VenteDao`) ;
- `ProduitServlet` : utilise l'interface (`rechercher`, `trouverParId`, `creer`, `modifier`, `supprimer`) et
  transforme une `ContrainteException` en message flash ;
- `DashboardServlet` : utilise `ProduitDao` au lieu de `ProduitDAO` ;
- `AuthFilter` : `/ventes` ajouté dans `urlPatterns` ;
- `list.jsp` : liste de tri, formulaire « Vendre » et message d'erreur ;
- `web.xml` (`<error-page>`), `pom.xml` (pilote MySQL), `.gitignore` (`db.properties`).

**Inchangées :** `Produit`, `LoginServlet`, `LogoutServlet`, `ThemeServlet`, `login.jsp`, `dashboard.jsp`,
`form.jsp`, `header.jsp`, `footer.jsp`, `style.css`.

**Ce que cela montre :** on a remplacé complètement la façon de stocker les données (une `Map` → MySQL) en
touchant presque uniquement le **modèle**. Les vues et la logique HTTP ne savent pas d'où viennent les produits.
Comme le contrôleur dépend de l'**interface** `ProduitDao` et non d'une classe concrète, on peut changer
d'implémentation (mémoire, JDBC, plus tard JPA…) en modifiant une seule ligne dans `AppInitListener`.
C'est tout l'intérêt du découpage MVC et du pattern DAO : chaque couche peut évoluer sans casser les autres.

## Question 2 : `ORDER BY ?`, injection SQL par le tri et `' OR '1'='1`

**Pourquoi pas `ORDER BY ?` :** un `?` d'un `PreparedStatement` remplace une **valeur**, jamais un nom de colonne
ou un mot-clé SQL. Avec `ps.setString(1, "prix")`, MySQL recevrait `ORDER BY 'prix'` : on trierait sur une
chaîne constante (identique pour toutes les lignes), donc **aucun tri**. Et `ASC`/`DESC` ne peuvent pas être passés
non plus.

**Protection du paramètre `tri` :** la méthode `clauseTri(tri)` de `ProduitDaoJdbc` utilise une **liste blanche** :
un `switch` associe `nom`, `prix`, `prix_desc` et `stock` à des morceaux de SQL **écrits en dur dans le code**
(`"prix DESC, nom ASC"`…). Toute autre valeur donne le tri par défaut `nom ASC`. Le texte envoyé par
l'utilisateur n'est donc **jamais** collé dans la requête. Avec `/produits?tri=nom;DROP TABLE produit`,
la valeur n'est pas reconnue : la liste est simplement triée par nom et la table n'est pas touchée.

**Test `' OR '1'='1` dans la recherche :** le mot-clé est passé par `ps.setString(1, "%' OR '1'='1%")`.
Le pilote l'envoie comme **une simple valeur texte**, les apostrophes ne ferment pas la chaîne SQL.
MySQL cherche donc les produits dont le nom contient littéralement `' OR '1'='1` : **aucun résultat**.
Si on avait construit la requête par concaténation (`"... LIKE '%" + motCle + "%'"`), la condition
`OR '1'='1'` aurait été vraie pour toutes les lignes et **tous les produits** se seraient affichés :
c'est une injection SQL.

## Question 3 : faute dans l'INSERT (`ventes` au lieu de `vente`)

**(a) Avec la transaction (`setAutoCommit(false)`) :** l'`UPDATE` du stock s'exécute, puis l'`INSERT` échoue
(table inexistante). L'exception déclenche `rollback()` : l'`UPDATE` est **annulé**. Le stock est **inchangé**
et aucune vente n'est enregistrée. La page `erreur-bd.jsp` s'affiche.

**(b) Sans `setAutoCommit(false)` :** chaque requête est validée immédiatement (mode auto-commit).
L'`UPDATE` est donc **définitivement enregistré** avant que l'`INSERT` échoue. Le stock **a diminué**
alors qu'**aucune vente n'existe** : les données sont incohérentes, des produits ont « disparu ».
(De plus, l'appel à `rollback()` n'a plus d'effet en auto-commit.)

**Conclusion :** quand plusieurs écritures forment une seule opération métier, il faut les placer dans **une
transaction** (une seule connexion, `setAutoCommit(false)`, puis `commit()` ou `rollback()`). Ainsi, elles
réussissent toutes ou aucune n'est appliquée : c'est la propriété d'**atomicité** (le A de ACID).

## Question 4 : pourquoi recopier le prix unitaire dans `vente` ?

Le prix d'un produit **change avec le temps** (promotion, hausse…). Une vente doit garder le prix **réellement payé
au moment de la vente**. Si on relisait le prix dans `produit` pour afficher l'historique :
- toutes les ventes passées changeraient de montant dès qu'on modifie le prix du produit ;
- le chiffre d'affaires, les factures et la comptabilité deviendraient faux.

La table `vente` enregistre un **fait historique** qui ne doit plus bouger. Recopier `prix_unitaire` n'est donc pas
une duplication inutile : c'est une valeur différente (le prix *de cette vente*), figée au moment de la transaction.
