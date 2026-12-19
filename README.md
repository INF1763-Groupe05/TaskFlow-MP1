# TaskFlow — Gestionnaire de tâches
**Version : 1.2.0**

## Présentation du projet

**TaskFlow** est une application en ligne de commande développée dans le cadre du cours. Elle permet de gérer une liste de tâches et de faciliter le suivi de leur avancement.

Le projet est réalisé en équipe de cinq personnes.


## Fonctionnalités

Le projet prévoit les fonctionnalités suivantes :

- Création et ajout de tâches.
- Affichage de la liste des tâches.
- Modification de la priorité d’une tâche.
- Marquage d’une tâche comme terminée.
- Gestion des échéances.
- Attribution d’un identifiant unique à chaque tâche.
- Sauvegarde des tâches dans un fichier.
- Chargement des tâches au démarrage de l’application.
- Validation des données saisies.
- Gestion des erreurs liées aux fichiers.
- Tests unitaires.

## Améliorations du mini-projet 2

Le mini-projet 2 vise à améliorer la qualité, la maintenabilité et la fiabilité de TaskFlow.

Les améliorations réalisées ou en cours de validation sont les suivantes :

- Mise en place d'un filet de sécurité pour les tests de non-régression.
- Analyse de la qualité du code et identification des refactorings.
- Réalisation de huit refactorings pour améliorer la lisibilité et la maintenabilité du code.
- Migration du projet vers Maven avec Maven Wrapper.
- Gestion automatisée des dépendances.
- Ajout de la journalisation des événements et des erreurs avec SLF4J et Logback.
- Ajout de l'export des tâches au format Excel avec Apache POI.
- Vérification de la compatibilité avec les données de la version 1.0.0.
- Mise à jour de la documentation technique et de l'organisation du projet.





## Prérequis

- Java Development Kit (JDK) 21 ou supérieur compatible.
- Un terminal ou une invite de commandes.
- Git pour récupérer le dépôt et contribuer au projet.
- Une connexion Internet lors du premier build pour télécharger Maven et les dépendances nécessaires.

Aucune installation manuelle de Maven n'est nécessaire grâce au Maven Wrapper fourni avec le projet.



## Compilation et exécution

Le projet utilise Maven pour automatiser la compilation et la construction de l'application.

### Compiler et construire le projet

Sous Windows (PowerShell) :

```powershell
.\mvnw.cmd clean package
```

Sous Linux, macOS ou Git Bash :

```bash
./mvnw clean package
```

Le fichier JAR généré se trouve dans :

`target/taskflow-1.2.0.jar`

### Exécuter l'application

Depuis la racine du projet :

**Sous macOS ou Linux :**

```bash
RAPPORTS_CLE=TEST1234 java -jar target/taskflow-1.2.0.jar
```

**Sous Windows PowerShell :**

```powershell
$env:RAPPORTS_CLE="TEST1234"
java -jar target/taskflow-1.2.0.jar
```

La variable `RAPPORTS_CLE` est obligatoire pour démarrer l'application. Remplacer `TEST1234` par une valeur de configuration appropriée. Ne jamais publier une véritable clé d'accès dans le dépôt Git.

### Vérifier les scénarios de non-régression

Depuis Git Bash, Linux ou macOS :

```bash
bash verification/rejouer.sh
```



## Exemple d’utilisation

### Ajouter une tâche

L’utilisateur sélectionne l’option d’ajout dans le menu et saisit les informations demandées.

```text
Titre : Vérifier la sauvegarde du serveur
Priorité : Élevée
Échéance : 2026-10-25
```

### Afficher la liste des tâches

Exemple de présentation dans le terminal :

```text
========== TASKFLOW ==========

ID   TÂCHE                              PRIORITÉ    STATUT
------------------------------------------------------------
1    Vérifier la sauvegarde du serveur  Élevée      À faire
2    Mettre à jour le guide utilisateur Normale     À faire
3    Tester la validation des données   Faible      Terminée

------------------------------------------------------------
Nombre total de tâches : 3
```



## Sauvegarde et chargement des données

TaskFlow sauvegarde les tâches dans le fichier `data/taches.txt`, au format texte UTF-8.

Le fichier est chargé automatiquement au démarrage de l'application. Si le fichier n'existe pas, l'application démarre avec une liste de tâches vide.

La sauvegarde est effectuée lorsque l'utilisateur sélectionne l'option 6 du menu.

## Export Excel

TaskFlow permet d'exporter la liste des tâches dans un fichier Excel au format `.xlsx`.

- **Nom du fichier par défaut :** `taches.xlsx`.
- **Nom personnalisé :** l'utilisateur peut saisir un autre nom. L'extension `.xlsx` est ajoutée automatiquement si elle est absente.
- **Liste de tâches vide :** l'export crée un fichier Excel contenant les en-têtes, sans tâche.
- **Export réussi :** un message de confirmation est affiché et l'événement est enregistré dans les logs.
- **Échec de l'export :** un message d'erreur est affiché et l'erreur est enregistrée dans les logs.

### Emplacement du fichier de données

Le chemin `data/taches.txt` est relatif au répertoire de travail depuis lequel l'application est lancée.

Lorsque TaskFlow est exécuté depuis la racine du projet, les données sont enregistrées dans le dossier `data/` situé à cette racine.

Si l'application est lancée depuis un autre répertoire, elle recherche et enregistre le fichier de données relativement à ce répertoire.

La migration vers Maven ne modifie ni le format du fichier de sauvegarde ni son chemin relatif.

### Compatibilité avec la version 1.0.0

Un fichier de sauvegarde généré avec la version `v1.0.0` est conservé dans :

`verification/donnees/taches-v1.0.0.txt`

La compatibilité de ce fichier avec la version `1.2.0-SNAPSHOT` a été vérifiée par un rechargement suivi d'une nouvelle sauvegarde dans un répertoire temporaire isolé.

Les trois tâches ont été récupérées sans perte de données. Les empreintes SHA-256 des fichiers avant et après la sauvegarde sont identiques.

Les détails de cette vérification sont disponibles dans [docs/verification.md](docs/verification.md).



## Tests

Les classes de test héritées du mini-projet 1 sont conservées dans `src/test/java/taskflow/`.

Elles sont compilées lors de la construction Maven, mais leurs méthodes de test manuelles ne sont pas encore exécutées automatiquement par Maven Surefire.

La non-régression fonctionnelle est vérifiée à l'aide des scénarios rejouables situés dans `verification/scenarios/` et des sorties de référence situées dans `verification/references/`.

Pour exécuter ces vérifications depuis Git Bash, Linux ou macOS :

```bash
bash verification/rejouer.sh
```

Les résultats des vérifications sont documentés dans [docs/verification.md](docs/verification.md).


## Technologies utilisées

- **Langage :** Java 21
- **Gestion de versions :** Git et GitHub
- **Construction du projet :** Maven et Maven Wrapper
- **Journalisation :** SLF4J et Logback
- **Export Excel :** Apache POI
- **Tests :** classes de test Java et scénarios de non-régression
- **Gestion de projet :** GitHub Projects, Issues et Pull Requests

## Documentation du projet

La documentation complète de TaskFlow est disponible dans le document Word :

- [Documentation générale TaskFlow](docs/Documentation_TaskFlow.docx)

Documentation technique complémentaire :

- [Refactorings réalisés](docs/Refactoring.md)
- [Compilation et construction du projet](docs/build.md)
- [Vérifications et tests](docs/verification.md)
- [Organisation de l'équipe](docs/organisation.md)
- [Exécution avec Docker Compose](docs/docker-compose.md)
- [Montage Docker des exports Excel](docs/docker-exports.md)
- [Lancement Docker et persistance des données](docs/docker-persistance.md)

## Suivi du projet

- [Issues du projet](https://github.com/INF1763-Groupe05/TaskFlow-MP1/issues)
- [Pull Requests](https://github.com/INF1763-Groupe05/TaskFlow-MP1/pulls)
- [A3 – Refactorings](https://github.com/INF1763-Groupe05/TaskFlow-MP1/issues/37)
- [D3 – Vérifications finales](https://github.com/INF1763-Groupe05/TaskFlow-MP1/issues/47)
- [E1 – Documentation](https://github.com/INF1763-Groupe05/TaskFlow-MP1/issues/48)
