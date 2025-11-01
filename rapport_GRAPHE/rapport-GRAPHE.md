---
title: SAE S2.02 -- Rapport graphes
subtitle: Équipe E7
author: Sewan Hamida, Isac Renaut, Aurélien Dochy, 
date: 2025
---

# Version 1

## Choix pour la modélisation
![Tableau exemple affinité](img/v1/T1_V1_GRAPHE.png) 

### Forte affinité
La paire H1 / V1 forme une paire à forte affinité :
- Ils ont les mêmes passe-temps
- Préférences de genre correspondes
- Un écart d'âge faible ( inférieur à 1,5 ans)

### Faible affinité
La paire H2/V2 forme une paire à faible affinité :
- Un passe-temps en commun sur 2
- Préférences de genre non satisfaites
- Un écart d'âge élevé ( supérieur à 1,5 ans)

### Arbitrage entre les critères d'affinité
-	(H3, V2) → passe-temps en commun + pas de préférence genre exprimée.
-	(H4, V3) → passe-temps en commun + pas de préférence genre exprimée.
-	(H5, V4) → hobbies + préférences de genre compatibles.

## Exemple complet

![Tableau exemple complet](img/v1/T2_V1_GRAPHE.png)

## Score d'affinité

```
double score_affinité_1(hôte, visiteur){
  double score = 0.0;
  score += 10 * NbHobbieIdendentique(hôte,visiteur) // NbHobbieIdentique(hote,visiteur) retourn un int correspondant au nombre de hobbies en commun
  if(hôte.PAIR_GENDER == visiteur.GENDER){
    score +=15;
  }
  if(hôte.GENDER == visiteur.PAIR_GENDER){
    score +=15;
  }
  if(ageDiff(hôte,visiteur)<1.5){ //ageDiff(hôte,visiteur) retourn un double correspondant à l'écart d'age entre l'hote et le visiteur
    score+=10;
  }
  return score;
}
```

## Retour sur l'exemple

Voici une matrice d'adjacence qui représente le poids entre toutes les paires possibles 

![Matrice d'adjacence](img/v1/T3_V1_GRAPHE.png)

# Version 2

_Ci-dessous, vous définirez des hôtes ayant des noms A1, A2, B1, B2, etc., et des visiteurs ayant des noms W1, W2, X1, X2, etc. Pour chacun et chacune d'entre iels, vous devrez donner :_

- _la valeur pour la coronne NAME parmi A1, A2, B1, ..., W1, W2, X1, ... ;_
- _des valeurs pour les colonnes HOBBIES, GENDER, PAIR_GENDER, BIRTH_DATE pour tout le monde ;_
- _des valeurs pour les colonnes HOST_HAS_ANIMAL, HOST_FOOD pour les hôtes ;_
- _des valeurs pour les colonnes GUEST_ANIMAL_ALLERGY, GUEST_FOOD_CONSTRAINT pour les visiteurs._

## Exemple avec appariement total

_Donnez un exemple de quatre hôtes A1, B1, C1, D1 et quatre visiteurs W1, X1, Y1, Z1 pour lesquels il existe des incompatibilités entre certains hôtes et certains visiteurs, mais il est possible de trouver un appariement qui respecte les contraintes rédhibitoires._

_Donnez également l'appariement que vous considérez le meilleur pour cet exemple. Expliquez pourquoi._

## Exemple sans appariement total

_Donnez un exemple de quatre hôtes A2, B2, C2, D2 et quatre visiteurs W2, X2, Y2, Z2 pour lesquels il n'est pas possible de former quatre paires hôte-visiteur à cause d'incompatibilités._

_Pour cet exemple, quel est le plus grand nombre de paires qu'on peut former ?_

_Donnez l'appariement que vous considérez le meilleur. Expliquez pourquoi._

## Score d'affinité

_Donner le pseudo-code de la fonction `score_affinité_2(hôte, visiteur)` qui retourne un nombre représentant le degré d'affinité entre un hôte et un visiteur. Vous pouvez réutiliser la fonction `score_affinité_1` (l'appeler ou copier du code)._

```
double score_affinité_2(hôte, visiteur) 
  // compléter le code ici
  // ...
  // ...
```

## Retour sur l'exemple

_Donnez les matrices d'adjacence pour les deux exemples de la Version 2 (A1,B1,C1,D1/W1,X1,Y1,Z1 et A2,B2,C2,D2/W2,X2,Y2,Z2). Les poids des arêtes sont déterminés par la fonction `score_affinité_2`. Pensez à nommer les lignes et les colonnes._

_Calculez l'appariement de poids minimal pour chacun des graphes. Obtenez-vous l'appariement que vous aviez identifié comme le meilleur ?_

## Robustesse de la modélisation (question difficile)

_Est-ce que votre fonction `score_affinité_2` garantit que les contraintes rédhibitoires seront toujours respectées, quel que soit le jeu de données ? Justifiez votre réponse._

_**Indications** : Cherchez un exemple de **grande taille** pour lequel la fonction `score_affinité_2` pourrait ne pas garantir le respect des contraintes. Dans cet exemple, vous auriez beaucoup d'adolescents compatibles sans affinité, et quelques adolescents incompatibles avec beaucoup d'affinité._

_Il est possible que votre fonction garantisse le respect des contraintes quel que soit l'exemple. Si vous pensez que c'est le cas, donnez des arguments pour convaincre._ 



# Version 3

_Ci-dessous, H1, H2, etc. désignent des noms d'hôtes et V1, V2, etc désignent des noms de visiteurs. Pour chacun et chacune d'entre iels, vous devrez donner des valeurs pour toutes les colonnes pertinentes en fonction de leur rôle, hôte ou visiteur._

## Équilibrage entre affinité / incompatibilité

_Donnez au moins quatre paires hôte-visiteur (H1, V1), (H2, V2), (H3, V3), (H4, V4), ... que vous considérez quasi équivalents pour l'affectation. Certaines de ces paires doivent ne pas respecter les contraintes considérées rédhibitoires dans la Version 2, d'autres doivent les respecter. Ces exemples doivent illustrer l'équilibrage que vous faites entre l'incompatibilité d'une part et l'affinité d'autre part : combien et quel type d'affinité permet de compenser combien et quel type d'incompatibilité. Les exemples seront accompagnés de commentaires expliquant vos choix._

## Score d'affinité

_Donner le pseudo-code de la fonction `score_affinité_3(hôte, visiteur)` qui retourne un nombre représentant le degré d'affinité entre un hôte et un visiteur. Vous pouvez réutiliser les fonctions `score_affinité_1` et `score_affinité_2`._

```
double score_affinité_3(hôte, visiteur) 
  // compléter le code ici
  // ...
  // ...
```

## Retour sur l'exemple

_Donnez le résultat de la fonction `score_affinité_3` pour les exemples d'équilibrage (H1, V1), (H2, V2), etc. ci-dessus. Est-ce que vous obtenez des scores proches ?_ 

_**Remarque**: Deux scores ne sont pas proches ou éloignés dans l'absolu ; cela dépend de la valeur minimale et la valeur maximale que peut prendre le score. Par exemple, les nombres 10 et 20 sont "proches" à l'échelle de l'intervalle de 0 à 1000, mais ne sont pas "proches" à l'échelle de l'intervalle 0 à 30._


