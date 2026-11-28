# Bibliothèque · application desktop JavaFX + PostgreSQL

Projet de la séance « Interfaces graphiques et bases de données » (Programmation Orientée Objet II).
Application de bureau qui gère les livres d'une bibliothèque : **ajouter, afficher, rechercher,
modifier, supprimer** (CRUD), avec une base **PostgreSQL**.

![Capture de l'application](docs/capture.png)

## Prérequis

| Outil | Version | Rôle |
|---|---|---|
| JDK | 21 | compiler et exécuter Java |
| IntelliJ IDEA | 2025.3 ou plus récent (gratuit) | IDE ; Maven est intégré |
| PostgreSQL + pgAdmin 4 | 17 ou 18 | base de données + outil graphique |
| Scene Builder (facultatif) | dernière version | dessiner les écrans FXML à la souris |

JavaFX et le pilote PostgreSQL ne s'installent pas : **Maven les télécharge** (voir `pom.xml`).

## Démarrage rapide

1. Dans pgAdmin, créez la base `bibliotheque`, puis exécutez `sql/schema.sql` dans le Query Tool.
2. Ouvrez `src/main/resources/db.properties` et mettez **votre** mot de passe PostgreSQL.
3. Ouvrez le dossier du projet dans IntelliJ (File › Open), attendez la fin du chargement Maven.
4. Lancez `BibliothequeApplication` (flèche verte), ou dans l'onglet Maven : `Plugins › javafx › javafx:run`.

Le guide PDF pas à pas détaille chaque clic.

## Architecture

```
org.poo2.bibliotheque
├── BibliothequeApplication      point d'entrée JavaFX (charge la vue FXML)
├── controller/LivreController   relie l'écran au service (événements des boutons)
├── service/LivreService         règles métier et validation
├── dao/LivreDao                 contrat d'accès aux données (patron DAO)
├── dao/LivreDaoJdbc             implémentation JDBC (PreparedStatement)
├── dao/DaoException             erreur d'accès aux données
├── model/Livre                  l'objet métier (une ligne de la table livre)
└── util/ConnexionBD             ouvre les connexions à partir de db.properties

src/main/resources
├── db.properties                url, utilisateur, mot de passe
└── org/poo2/bibliotheque
    ├── livre-view.fxml          la vue (mise en page de l'écran)
    └── styles.css               le style
```

Flux d'un clic : **Vue (FXML) → Contrôleur → Service → DAO → JDBC → PostgreSQL**.

## Tests

`LivreServiceTest` teste le service **sans base de données**, grâce à un faux DAO en mémoire :
`mvn test` ou clic droit sur le dossier `src/test/java` › Run 'All Tests'.

## Pistes d'amélioration (pour aller plus loin)

- Ajouter une table `emprunt` (qui a emprunté quel livre, et quand).
- Exécuter les requêtes dans un `Task` pour ne pas bloquer l'interface.
- Exporter la liste en CSV.
