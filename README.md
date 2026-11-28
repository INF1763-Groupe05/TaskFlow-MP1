# TaskFlow — Gestionnaire de tâches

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



## Prérequis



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

`target/taskflow-1.1.0-SNAPSHOT.jar`

### Exécuter l'application

Depuis la racine du projet :

```bash
java -cp target/classes taskflow.Main
```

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

L’application prévoit de sauvegarder les tâches dans un fichier afin de conserver les données entre deux exécutions.



## Tests

Des tests unitaires sont prévus pour vérifier le bon fonctionnement des fonctionnalités, notamment la gestion des tâches, la validation des données et la persistance des informations.


## Technologies utilisées

- **Langage :** Java
- **Gestion de versions :** GitHub
- **Tests :** tests unitaires Java


