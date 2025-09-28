# Bomberman

Jeu à but éducatif, développer sur Microsoft OpenJDK 21.0.7 (ms-21).

## Fonctionnement

### Ojectif

- Faire exploser les ennemies,
- Ne pas mourir (3 vies disponibles à chaque stage),
- Avancer dans les stages (niveau),
- Faire le plus grand score!

### Stage (niveau)

- Vous commencerez au stage 1,
- Pour passer au stage suivant, vous devez tuer tous les ennemis.
- À chaque niveau supérieur :
  - la Map s'agrandira de 2 case,
  - Vous récupèrerez vos 3 vies,
  - Vous récupèrerez le minimum de bombe.
  - Le nombre d'ennemis augmentera.

### Ennemies

- Toucher un ennemi vous fait perdre une vie,
- Chaque ennemi se déplace à intervale régulier, mais unique,
- Les ennemis "fort" sont plus rares et se déplacent plus vite,
- Pour tuer un ennemi, vous devez le faire exploser,
- Les ennemies ne se déplaceront pas dans une explosion.

### Bombe

- Différent type de bombe :
    - Normal (around) : explose en "croix" 1 case autour (illimité : 3 max en simultané sur la Map),
    - Ligne (row) : explose sur une ligne de 5 case (nombre : 2 minimum),
    - Colonne (column) : explose sur une colonne de 5 case (nombre : 2 minimum),
    - Large (large) : explose en "crois" 2 case autour (nombre : 1 minimum).
- Obstacle (n'explose pas la case derrière la tuile) :
  - Mur de brique,
  - Mur solide.
- Temps avant explosion : 2 secondes,
- Temps de l'explosion : 1 seconde,
- Se déplacer dans une explosion (1s) vous tue.

### Coffre (bonus)

- Un coffre à 1 chance sur 3 d'apparaître derrière un mur de brique une fois explosé.
- Récompense possible :
    
    | Récompense                | Probalités |
    |---------------------------|------------|
    | +1 Bombe Ligne (row)      | 30%        |
    | +1 Bombe Colonne (column) | 30%        |
    | +1 Bombe Large (large)    | 10%        |
    | +1 Vie                    | 10%        |
    | Aucune (coffre vide)      | 20%        |


## Contrôles (Touches du jeu)

Touche adaptée pour clavier qwerty & azerty.

| Action                                     | Touche par défaut |
|--------------------------------------------|-------------------|
| Déplacement vers le haut                   | UP, Z ~ W         |
| Déplacement vers le bas                    | DOWN, S           |
| Déplacement vers la gauche                 | LEFT, Q ~ A       |
| Déplacement vers la droite                 | RIGHT, D          |
| * Ouvrir l'inventaire                      | ESPACE            |
| * Poser bombe (dernier type choisi)        | E                 |
| * Poser bombe normal (around : par défaut) | & ~ 1             |
| * Poser bombe ligne (row)                  | é ~ 2             |
| * Poser bombe colonne (column)             | " ~ 3             |
| * Poser bombe large (large)                | ' ~ 4             |

- \* = facultatif, contrôles via l'interface,
- ~ = équivalent en qwerty,
- UP = flèche du haut,
- DOWN = flèche du bas,
- LEFT = flèche de gauche,
- RIGHT = flèche de droite.