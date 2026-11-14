# TP 3 : Du Servlet au MVC — Réponses aux questions

## Question 1 : forward quand le login échoue, redirect quand il réussit

**Échec → forward.** On veut ré-afficher le même formulaire avec un message d'erreur et le login déjà saisi.
Un forward se fait côté serveur, dans la **même requête** : les attributs `erreur` et `login` placés avec
`req.setAttribute(...)` sont donc encore disponibles dans `login.jsp`. Avec un redirect, le navigateur
ferait une nouvelle requête et ces attributs seraient perdus (il faudrait les passer dans l'URL, comme au TP 2).

**Succès → redirect.** La connexion modifie l'état du serveur (création de la session). On envoie le
navigateur vers une nouvelle URL (`/dashboard`) :
- l'URL affichée devient `/dashboard`, ce qui est cohérent avec la page affichée ;
- si l'utilisateur appuie sur F5, il recharge simplement le tableau de bord, au lieu de renvoyer le
  formulaire POST avec le mot de passe (le navigateur afficherait « Confirmer le renvoi du formulaire »).

## Question 2 : F5 juste après l'ajout d'un produit

**(a) doPost fait un forward vers la liste :** l'URL reste celle du POST. F5 renvoie **la même requête POST**
(le navigateur demande de confirmer le renvoi), donc le produit est **ajouté une deuxième fois** (doublon).

**(b) doPost fait un redirect :** le navigateur suit la redirection avec une requête **GET /produits**.
F5 ne fait que recharger la liste en GET : **aucun doublon**.

Ce pattern s'appelle **PRG : Post / Redirect / Get**.

## Question 3 : nom de produit `<script>alert('XSS')</script>`

- Avec **`${produit.nom}`** : l'EL n'échappe pas les caractères HTML. Le texte est inséré tel quel dans la page,
  le navigateur l'interprète comme une vraie balise `<script>` et **la boîte d'alerte s'affiche**
  à chaque affichage de la liste. C'est une faille **XSS stockée** : un attaquant pourrait voler les cookies
  de session des autres utilisateurs, modifier la page, etc.
- Avec **`<c:out value="${produit.nom}"/>`** (ou `${fn:escapeXml(produit.nom)}`) : les caractères spéciaux sont
  échappés (`<` devient `&lt;`, `>` devient `&gt;`, etc.). Le navigateur **affiche le texte**
  `<script>alert('XSS')</script>` au lieu de l'exécuter.

**Conclusion :** toute donnée saisie par un utilisateur doit être échappée à l'affichage avec `<c:out>`
ou `fn:escapeXml`. Ne jamais faire confiance aux données venant du client.

## Question 4 : intérêt du filtre et autres usages

**Avantages du filtre :**
- Le contrôle d'accès est écrit **une seule fois**, au lieu d'être recopié dans chaque servlet (pas de duplication).
- On ne peut plus **oublier** de protéger une nouvelle page : il suffit qu'elle corresponde à l'`urlPatterns`.
- Les servlets ne s'occupent que de leur métier (séparation des responsabilités) ; la règle de sécurité
  se modifie à un seul endroit.
- Le filtre s'exécute **avant** la servlet : une requête non autorisée n'atteint jamais le contrôleur.

**Autres usages classiques des filtres :**
- **Encodage** : forcer `request.setCharacterEncoding("UTF-8")` sur toutes les requêtes.
- **Journalisation (logs)** et mesure du temps de réponse de chaque requête.
- Autres exemples : compression GZIP des réponses, en-têtes de sécurité / CORS, cache, limitation du nombre de requêtes.
