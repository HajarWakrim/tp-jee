# TP 5 : Couche métier avec EJB — Réponses aux questions

## Question 1 : `new CatalogueService()` au lieu de `@EJB`

Avec `new`, on obtient un **simple objet Java**, que le conteneur ne connaît pas :

- **aucune injection** : les champs `@Inject ProduitDao` et `@Inject VenteDao` restent à `null`.
  Le premier appel (`lister`, `trouver`…) provoque une **NullPointerException** ;
- **aucune transaction** : les méthodes ne sont plus exécutées dans une transaction gérée par le conteneur,
  donc plus de `commit`/`rollback` automatiques ;
- plus aucun des services du conteneur : pool d'instances, gestion des exceptions (`@ApplicationException`),
  sécurité, intercepteurs.

`@EJB` (ou `@Inject`) demande au **conteneur** de fournir un objet **géré** (en réalité un proxy) :
c'est ce proxy qui démarre la transaction, injecte les dépendances et applique les règles des exceptions.

## Question 2 : où sont passés `commit` et `rollback` ?

Dans `VenteDaoJdbc.vendre` du TP 4, on gérait tout à la main : `setAutoCommit(false)`, `commit()`, `rollback()`
dans un `try/catch`, et une seule connexion partagée entre les deux requêtes.

Dans `VenteService.vendre`, il n'y a **plus aucun code transactionnel** : la transaction est **déclarative**.
Un EJB `@Stateless` a par défaut l'attribut `@TransactionAttribute(REQUIRED)` :
- le **conteneur démarre** une transaction JTA avant d'entrer dans `vendre` (ou rejoint celle de l'appelant,
  par exemple `PanierService.commander`) ;
- si la méthode se termine normalement, il fait le **commit** ;
- si elle lève une exception système (`RuntimeException` non annotée) ou une exception annotée
  `@ApplicationException(rollback = true)`, il fait le **rollback**.

**Pourquoi les deux DAO, qui ouvrent chacun leur connexion, sont dans la même transaction :**
les connexions viennent de la **DataSource `jdbc/boutique` gérée par TomEE** (`JtaManaged = true`).
Quand un DAO appelle `dataSource.getConnection()` pendant une transaction JTA, le serveur **inscrit
(enrôle) la connexion dans la transaction en cours** du thread. Dans la même transaction, il redonne même
la **même connexion physique** à `ProduitDaoJdbc` puis à `VenteDaoJdbc`. Le `close()` du try-with-resources
ne la ferme pas vraiment : le commit ou le rollback final s'applique aux deux écritures ensemble.

C'est pour cela que `DriverManager` (et `FabriqueConnexion`) ne convenait plus : une connexion ouverte
directement par `DriverManager` est inconnue du gestionnaire de transactions et resterait en auto-commit.

## Question 3 : sans `@ApplicationException` sur `RegleMetierException`

**Ce que reçoit la servlet :** `RegleMetierException` est une `RuntimeException`. Sans l'annotation,
le conteneur la considère comme une **exception système** : il annule la transaction, détruit l'instance
de l'EJB, journalise l'erreur et l'**enveloppe dans une `jakarta.ejb.EJBException`**.
La servlet reçoit donc une **`EJBException`** (dont la cause est la `StockInsuffisantException`).
Son `catch (RegleMetierException e)` ne l'attrape plus : au lieu du message « stock insuffisant »,
l'utilisateur voit une **erreur 500**.

**Si `StockInsuffisantException` était une exception vérifiée (`extends Exception`) non annotée :**
une exception vérifiée est une **exception applicative** par défaut, **avec `rollback = false`**.
Le conteneur la transmet à l'appelant **sans annuler la transaction**, qui est ensuite **validée (commit)**.
Pour un panier de plusieurs produits, si la 3ᵉ ligne échoue, les ventes et les baisses de stock des
2 premières lignes seraient **enregistrées**, alors que la commande est annoncée comme refusée :
la base deviendrait **incohérente** (vente partielle).

**Conclusion :** une exception métier qui doit annuler l'opération doit être annotée
`@ApplicationException(rollback = true)` (ou il faut appeler `setRollbackOnly()`).
C'est le cas de `RegleMetierException`, et donc de sa sous-classe `StockInsuffisantException`.

## Question 4 : pourquoi ne pas injecter `PanierService` avec `@EJB` dans un champ de `PanierServlet` ?

Une servlet n'a **qu'une seule instance**, partagée par **tous les utilisateurs** (chaque requête est traitée
par un thread différent). Un champ `@EJB PanierService panier` serait injecté **une seule fois**, à la création
de la servlet : tous les utilisateurs utiliseraient **le même bean @Stateful**, donc **le même panier**.
Ce que l'un ajoute apparaîtrait chez l'autre, et la commande de l'un viderait le panier de l'autre.

**Vérification avec deux navigateurs :** avec un champ `@EJB`, si on ajoute 2 « Souris » dans Chrome,
elles apparaissent aussi dans le panier ouvert dans Firefox. Avec notre solution, chaque navigateur a **son
propre panier**.

**Solution utilisée :** `PanierServlet` fait une **recherche JNDI** (`java:module/PanierService`) qui crée
un **nouveau** bean @Stateful, **une seule fois par utilisateur**, puis le range dans **sa session HTTP**.
Chaque session (donc chaque utilisateur, chaque navigateur) a ainsi son propre panier. Après une commande
réussie, le bean est détruit (`@Remove`) et retiré de la session.
