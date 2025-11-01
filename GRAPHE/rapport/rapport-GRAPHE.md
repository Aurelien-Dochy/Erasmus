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

![Arbritrage](img/v1/t4_V1_GRAPHE.png)

## Exemple complet

![Tableau exemple complet](img/v1/T2_V1_GRAPHE.png)

## Score d'affinité

```
double score_affinité_1(hôte, visiteur){
  double score = 0.0;

  // Ajoute 10 pts par Hobbie similaire
  score += 10 * NbHobbieIdendentique(hôte,visiteur)

  // Ajout de 15 pts si le Genre du visiteur est le bon
  if(hôte.PAIR_GENDER == visiteur.GENDER){
    score +=15;
  }

  // Ajout de 15 pts si le Genre de l'hôte est le bon
  if(hôte.GENDER == visiteur.PAIR_GENDER){
    score +=15;
  }

  // Ajout de 10 pts si l'écart d'age est inférieure à 18 mois
  if(ageDiff(hôte,visiteur)<18){
    score+=10;
  }
  return score;
}
```

## Retour sur l'exemple

Voici une matrice d'adjacence qui représente le poids entre toutes les paires possibles 

![Matrice d'adjacence](img/v1/T3_V1_GRAPHE.png)

# Version 2

![Définition des exmples](img/v2/T1_V2_GRAPHE.png)

## Exemple avec appariement total

Contraintes vérifiées :
-	Khargol → compatible avec Zelma (accepte nonuts, pas d’animal)
-	Adonia → compatible avec Argob et Zelma (pas d’animaux)
-	Bellatrix → compatible avec Bellatrix et Zelma (accepte vegetarian)
-	Lior → compatible avec Adonia et Argob

Appariement proposé :
-	Khargol – Zelma
-	Adonia – Argob
-	Bellatrix – Bellatrix
-	Lior – Adonia

## Exemple sans appariement total

Analyse des contraintes :
-	Adonia (visiteuse) est allergique → incompatible avec tous les hôtes (tous ont un animal)
-	Khargol est allergique + a une contrainte alimentaire → également incompatible avec tous
-	Seules Bellatrix et Lior peuvent être appariés

Appariement possible (2 paires sur 4) :
-	Bellatrix (visiteuse) – Argob (hôte)
-	Lior – Bellatrix (hôte)

Le meilleur appariement partiel forme 2 paires,
car deux visiteurs (Adonia et Khargol) sont inappairables à cause des contraintes rédhibitoires (présence d’animaux).

## Score d'affinité

double score_affinité_2(hôte, visiteur)
    si !compatibles(hôte, visiteur)
        return Infidni // interdiction de les appairer

    score = 0
    hobbies_communs = intersection(hôte.HOBBIES, visiteur.HOBBIES)
    score += 10 * taille(hobbies_communs)

    si hôte.PAIR_GENDER == visiteur.GENDER
        score += 15
    si visiteur.PAIR_GENDER == hôte.GENDER
        score += 15

    si abs(hôte.BIRTH_DATE - visiteur.BIRTH_DATE) <= 1.5 ans
        score += 10

    return -score

## Retour sur l'exemple

### Matrice sur exemple 1
![Matrice sur exemple 1](img/v2/T2_V2_GRAPHE.png)

On peut donc en conclure que l'appariement optimal est :
- Argob & Adonia
-	Bellatrix & Bellatrix
-	Adonia & Lior
-	Zelma & Khargol

### Matrice sur exemple 2
![Matrice sur exemple 2](img/v2/T3_V3_GRAPHE.png)

On peut donc en conclure que l'appariement optimal est :
- Argob & Bellatrix (V) 
- Bellatrix(H) & Lior

## Robustesse de la modélisation (question difficile)

Oui, car la fonction retourne Infinie pour toute paire incompatible (ex. allergie non respectée, régime non pris en compte). Ainsi, un algorithme d’optimisation par coût minimal ne choisira jamais une telle paire.

Cependant, dans les cas où aucune solution compatible n’est possible pour tous les adolescents, le graphe n’est pas totalement appariable (Exemple sans appariement toal ). Le système est donc robuste mais réaliste : il ne force pas des appariements impossibles, et préserve la validité des contraintes.



# Version 3

![Exemple data](img/v3/T1_V3_GRAPHE.png)

## Équilibrage entre affinité / incompatibilité

Résultats :
- Zelma & Khargol : malgré un régime alimentaire non pris en compte, les affinités sont telles que la paire reste envisageable.
- Bellatrix & Adonia : malgré l’allergie (rédhibitoire en V2), on accepte ici un malus, car les affinités sont bonnes.
- Argob & Bellatrix et Adonia & Lior : paires compatibles sans contrainte enfreinte.

## Score d'affinité

double score_affinité_3(hôte, visiteur)
    score = 0

    // Hobbies
    hobbies_communs = intersection(hôte.HOBBIES, visiteur.HOBBIES)
    score += 10 * taille(hobbies_communs)

    // Préférences de genre
    si hôte.PAIR_GENDER == visiteur.GENDER
        score += 15
    si visiteur.PAIR_GENDER == hôte.GENDER
        score += 15

    // Écart d'âge
    si abs(hôte.BIRTH_DATE - visiteur.BIRTH_DATE) <= 1.5 ans
        score += 10

    // Contraintes ignorées → malus
    si visiteur.GUEST_ANIMAL_ALLERGY == "yes" et hôte.HOST_HAS_ANIMAL == "yes"
        score -= 50

    si visiteur.GUEST_FOOD_CONSTRAINT non inclus dans hôte.HOST_FOOD
        score -= 30

    return -score

## Retour sur l'exemple

![Matrice](img/v3/T2_V3_GRAPHE.png)

_**Remarque**: 
On peut conclure qu'une les paires avec forte affinité malgré une incompatibilité partielle peuvent avoir des scores comparables à celles sans incompatibilités mais peu d’affinités donc Cela permet de mieux répartir les appariements quand les contraintes sont trop restrictives.