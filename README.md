# HautLesBas

Backend en Java pour gérer un inventaire de chaussettes et leurs ventes

Outils utilisés : JDK 25, Maven, HttpServer, Jackson, H2 et HikariCP

## Compiler et lancer le projet

```bash
mvn clean compile
mvn exec:java
```

Le serveur roule sur http://localhost:8000.

La base de données H2 se crée toute seule au premier lancement, dans le dossier `data/`. Ce dossier est dans le `.gitignore`, donc il n'est pas dans le dépôt

## Organisation du code

J'ai séparé le projet en 3 couches, comme dans le projet Hackathon vu en classe :

- `presentation` : la classe `App`, qui démarre le serveur et crée tous les objets, et les contrôleurs (`ChaussetteController`, `VenteController`)
- `metier` : les services (`ChaussetteService`, `VenteService`), qui valident les données, et les exceptions
- `donnees` : la connexion à la BD (`BaseDeDonneesUtil`), les DAO avec les requêtes SQL, et les modèles (`Chaussette`, `Vente`)

Les services lancent une exception dès qu'une donnée n'est pas valide, et ce sont les contrôleurs qui les attrapent pour renvoyer le bon code HTTP (400, 404 ou 409)

## Routes

| Méthode | Route |
|---|---|
| POST | /chaussettes |
| GET | /chaussettes (ou ?couleur=...&taille=...) |
| PUT | /chaussettes/{id} |
| DELETE | /chaussettes/{id} |
| POST | /ventes |
| GET | /ventes (ou ?from=...&to=...) |
| PATCH | /ventes/{id} |
| DELETE | /ventes/{id} |

Les messages d'erreur sont renvoyés en texte.

## Exemples de requêtes

Pour que les ids correspondent, il faut partir d'une base vide (supprimer le dossier `data/`), puis ajouter les chaussettes 1 et 2 de l'énoncé

### 1. Ajouter une 3e chaussette

POST `/chaussettes`

```json
{
  "taille": "petit",
  "couleur": "motif floral",
  "tissu": "96% coton, 4% spandex",
  "prix": 6.50
}
```

Réponse : 201

```json
{
  "id": 3,
  "taille": "petit",
  "couleur": "motif floral",
  "tissu": "96% coton, 4% spandex",
  "prix": 6.5
}
```

### 2. Chercher les chaussettes de taille grand

GET `/chaussettes?taille=grand`

Réponse : 200

```json
[
  {
    "id": 2,
    "taille": "grand",
    "couleur": "bleu",
    "tissu": "97% coton, 3% spandex",
    "prix": 4.25
  }
]
```

### 3. Prix négatif

POST `/chaussettes`

```json
{
  "taille": "medium",
  "couleur": "vert",
  "tissu": "laine",
  "prix": -3
}
```

Réponse : 400

```
Requête invalide : le prix doit être positif
```

### 4. Modifier une chaussette déjà vendue

D'abord, créer la vente 1 avec les chaussettes 1 et 2 (cas 6 de l'énoncé)

Ensuite :

PUT `/chaussettes/1`

```json
{
  "taille": "medium",
  "couleur": "beige",
  "tissu": "100% coton",
  "prix": 7.50
}
```

Réponse : 409

```
La chaussette 1 est déjà vendue
```

### 5. Vente avec une chaussette déjà vendue

POST `/ventes`

```json
{
  "client": "The Grinch",
  "chaussettes": [{ "id": 1 }, { "id": 3 }]
}
```

Réponse : 409

```
la chaussette 1 est déjà vendue
```

Toute la vente est refusée, donc la chaussette 3 reste disponible

### 6. Ventes entre deux dates (bonus)

GET `/ventes?from=2026-12-01&to=2026-12-31`

Réponse : 200, avec les ventes du mois triées par date. La date de la vente est celle du jour où elle a été créée

```json
[
  {
    "id": 1,
    "date": "2026-12-23",
    "client": "Mr. Bean",
    "total": 13.24,
    "chaussettes": [
      { "id": 1, "taille": "medium", "couleur": "rose", "tissu": "100% coton", "prix": 8.99 },
      { "id": 2, "taille": "grand", "couleur": "bleu", "tissu": "97% coton, 3% spandex", "prix": 4.25 }
    ]
  }
]
```

Si les dates sont inversées (`?from=2026-12-31&to=2026-12-01`), on reçoit un 400 :

```
Requête invalide : la date de fin doit être après la date de début
```

### 7. Annuler une vente

DELETE `/ventes/1`

Réponse : 200, sans corps. Les chaussettes 1 et 2 redeviennent disponibles

Si on refait le même DELETE, on reçoit un 404 :

```
la vente 1 est introuvable
```