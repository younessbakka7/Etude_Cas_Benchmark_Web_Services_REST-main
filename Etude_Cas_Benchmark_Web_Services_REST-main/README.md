# Étude de cas — Benchmark de performances des Web Services REST

Mini-catalogue identique exposé en trois modes pour comparer Jersey/JAX-RS + Hibernate (A), Spring MVC `@RestController` (C) et Spring Data REST (D). Les résultats ne sont pas préremplis : les chiffres doivent provenir des runs sur la machine de mesure.

## Modèle et routes

`Category` possède un `code` unique et un nom. `Item` contient `sku`, `name`, `price`, `stock` et `category_id`. Le schéma PostgreSQL et les index de catégorie et de date sont créés par JPA.

| Opération | A (Jersey) / C (Spring MVC) | D (Spring Data REST) |
|---|---|---|
| Liste / détail catégories | `/categories?page=0&size=50`, `/categories/{id}` | `/data/categories?page=0&size=50`, `/data/categories/{id}` |
| CRUD catégories | POST, PUT, DELETE `/categories[/{id}]` | POST, PUT, DELETE `/data/categories[/{id}]` |
| Liste / détail items | `/items?page=0&size=50`, `/items/{id}` | `/data/items?page=0&size=50`, `/data/items/{id}` |
| Filtre catégorie | `/items?categoryId=1&page=0&size=50` | `/data/items/search/findByCategoryId?categoryId=1&page=0&size=50` |
| Items d’une catégorie | `/categories/{id}/items?page=0&size=50` | relation exposée dans HAL sous `/data/categories/{id}/items` |

Spring Data REST utilise son mécanisme de repository et HAL; ses URL de recherche ne sont pas identiques aux routes manuelles. Pour la comparaison, gardez le même jeu de requêtes, les mêmes données, la même taille de page et notez la différence de payload (JSON contre HAL). Chaque mode s’exécute séparément, sans faire tourner deux profils simultanément.

## Démarrage

Prérequis : Java 21, Maven 3.9+, Docker Compose et JMeter 5.6+. Lancez PostgreSQL et l’application :

```powershell
docker compose up --build -d
# mode manuel C, port hôte 8081 par défaut
```

Pour tester A ou D, arrêtez l’application et relancez-la avec `APP_PROFILE=jersey` ou `APP_PROFILE=data-rest`; conservez la même base. Sous PowerShell :

```powershell
$env:APP_PROFILE='jersey'; docker compose up --build -d --force-recreate app
# puis : $env:APP_PROFILE='data-rest'; docker compose up --build -d --force-recreate app
```

Dans A/C, l’API est à `http://localhost:8081`; l’actuator est à `/actuator/health` et `/actuator/prometheus`. D expose ses ressources sous `/data`. Si une route relationnelle HAL n’est pas exposée par la version Spring Data REST, utilisez le lien de relation contenu dans la représentation HAL et documentez-le dans les observations.

## JMeter — scénarios demandés

Créer un plan par scénario en paramétrant `BASE_URL` (A/C : `http://localhost:8081`; D : même host avec chemin `/data`). Les CSV d’exemple sont dans `jmeter/data/`; remplacez-les par des identifiants existants après génération de données. Désactivez View Results Tree pendant les runs. Ajouter un Backend Listener InfluxDB v2 (bucket `jmeter`, org `perf`) si disponible.

| Scénario | Mix | Paliers | Ramp-up | Durée/palier | Corps |
|---|---|---:|---:|---:|---:|
| READ-heavy relationnel | 50% liste items, 20% filtre catégorie, 20% items catégorie, 10% catégories | 50/100/200 | 60 s | 10 min | — |
| JOIN-filter | 70% filtre catégorie, 30% détail item | 60/120 | 60 s | 8 min | — |
| MIXED | 40% GET items, 20% POST items, 10% PUT items, 10% DELETE items, 10% POST catégories, 10% PUT catégories | 50/100 | 60 s | 10 min | 1 KB |
| HEAVY-body | 50% POST items, 50% PUT items | 30/60 | 60 s | 8 min | 5 KB |

Toutes les variantes doivent partir d’un jeu réinitialisé équivalent pour les scénarios d’écriture. Consignez dans JTL/CSV les RPS, p50, p95, p99 et taux d’erreurs. La génération des 2 000 catégories et 100 000 items est à faire avant mesure avec un script reproductible; les cinq identifiants CSV présents sont des exemples, pas le dataset final.

## Collecte T0–T7

| Tableau | Données à renseigner |
|---|---|
| T0 Environnement | CPU/cœurs/RAM, OS, Java, Docker, PostgreSQL, JMeter, outils de monitoring, flags JVM, HikariCP |
| T1 Scénarios | mix, paliers, ramp-up, durée, taille payload |
| T2 Résultats | pour chaque scénario et A/C/D : RPS, p50/p95/p99, erreurs % |
| T3 JVM | CPU moyen/pic, heap moyen/pic, GC ms/s, threads actifs, Hikari actifs/max |
| T4 JOIN-filter | RPS, p95, erreurs et observations JOIN/N+1/projection par route/variante |
| T5 MIXED | RPS, p95, erreurs et observations par endpoint/variante |
| T6 Incidents | run, variante, erreur, %, cause probable, correction |
| T7 Synthèse | meilleure variante selon débit, p95, stabilité, ressources et simplicité relationnelle |

Les résultats n’ont pas été mesurés dans cet environnement : Docker Engine n’est pas disponible ici. Ne renseignez les tableaux qu’avec les exports réels.
