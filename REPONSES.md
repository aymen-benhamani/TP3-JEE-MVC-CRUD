# TP 4 : Persistance JDBC

**Nom :** Aymen BENHAMANI  
**Filière :** GINF2

## Question 1

J'ai modifié la partie accès aux données en ajoutant `ProduitDao`, `ProduitDaoMemoire` et `ProduitDaoJdbc`. J'ai aussi créé `FabriqueConnexion` et adapté `AppInitListener` et `ProduitServlet`. Pour les ventes, j'ai ajouté `VenteDao`, `VenteDaoJdbc` et `VenteServlet`.

Les pages de connexion et le filtre `AuthFilter` sont restés presque identiques. Cela montre l'intérêt du MVC et de l'interface DAO : on peut changer le stockage des données sans modifier toute l'application.

## Question 2

On ne peut pas utiliser `ORDER BY ?` car le `?` remplace une valeur et non un nom de colonne.

Pour sécuriser le tri, j'accepte uniquement les valeurs `nom`, `prix`, `prix_desc` et `stock`. Les autres valeurs utilisent le tri par défaut.

La recherche `' OR '1'='1` est traitée comme du texte grâce à `PreparedStatement`. Elle ne permet donc pas de modifier la requête SQL.

## Question 3

**Avec la transaction :** si l'insertion échoue, `rollback()` annule aussi la diminution du stock. Le stock garde sa valeur initiale.

**Sans transaction :** la diminution du stock est déjà enregistrée. Si l'insertion échoue, le stock reste diminué sans qu'une vente soit créée.

La transaction permet donc de garantir que les deux opérations réussissent ou échouent ensemble.

## Question 4

On conserve le prix unitaire dans la table `vente` pour garder le prix exact au moment de l'achat. Si le prix du produit change plus tard, les anciennes ventes doivent garder leur ancien prix. Cela permet aussi de calculer correctement le total.

## Conclusion

Ce TP m'a permis de comprendre comment utiliser JDBC avec MySQL, organiser l'accès aux données avec DAO, protéger les requêtes SQL et utiliser les transactions pour éviter les incohérences.