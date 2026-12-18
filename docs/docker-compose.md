# Exécution de TaskFlow avec Docker Compose

## 1. Objectif

Cette documentation présente la configuration Docker Compose de TaskFlow réalisée dans le cadre du mini-projet 3 du cours INF1763, issue C4 (#83).

Docker Compose permet de centraliser la construction de l'image, la configuration de l'environnement, le lancement interactif de l'application, la persistance des données et la récupération des exports Excel.

Cette configuration réutilise les fonctionnalités développées dans les issues C1, C2 et C3.

## 2. Prérequis

- Git.
- Java 21.
- Maven Wrapper fourni dans le dépôt.
- Docker Desktop ou Docker Engine avec Docker Compose.
- Un fichier `.env` local correctement configuré.

Les versions utilisées pendant les tests sont :

| Outil | Version |
|---|---|
| TaskFlow | 1.1.0 |
| Java local | 21.0.9 |
| Java dans le conteneur | 21.0.13.1 |
| Maven | 3.9.11 |
| Docker | 29.7.2 |
| Docker Compose | 5.4.0 |

## 3. Configuration Docker Compose

Le fichier `compose.yaml`, situé à la racine du projet, définit le service `taskflow`.

Ce service utilise le Dockerfile existant pour construire l'image locale `taskflow:local`.

Les options `stdin_open` et `tty` permettent l'utilisation interactive du menu de TaskFlow.

Deux montages sont configurés :

| Type | Source | Destination |
|---|---|---|
| Volume nommé | taskflow-data | /app/data |
| Bind mount | ./exports | /app/exports |

Le volume nommé assure la persistance des tâches indépendamment du cycle de vie des conteneurs.

Le bind mount permet de récupérer les fichiers Excel directement sur la machine hôte.

## 4. Configuration des variables d'environnement

Créer un fichier `.env` à partir du modèle fourni :

```powershell
Copy-Item .env.example .env
```

Cette commande doit uniquement être utilisée si le fichier `.env` n'existe pas déjà.

Adapter ensuite les valeurs à l'environnement local.

Les variables utilisées sont :

| Variable | Description |
|---|---|
| APP_ENV | Environnement d'exécution |
| TASKFLOW_DONNEES | Chemin du fichier de sauvegarde |
| TASKFLOW_EXPORTS | Dossier des exports Excel |
| RAPPORTS_URL | Adresse du service de rapports |
| RAPPORTS_CLE | Clé du service de rapports |

Docker Compose charge le fichier `.env` avec la directive `env_file`.

Les chemins suivants sont définis directement dans la section `environment` du service :

```yaml
environment:
  TASKFLOW_DONNEES: /app/data/taches.txt
  TASKFLOW_EXPORTS: /app/exports
```

Ces valeurs ont priorité sur les chemins éventuellement définis dans `.env`.

Le fichier `.env` est exclu du dépôt Git et du contexte de construction Docker.

Aucune véritable clé secrète ne doit être ajoutée au dépôt.

## 5. Compilation du projet

Sous Windows, depuis la racine du projet :

```powershell
.\mvnw.cmd clean package
```

Sous Linux ou Git Bash :

```bash
./mvnw clean package
```

Le Dockerfile utilise le JAR exécutable généré par Maven.

La version actuelle attendue par défaut est :

```text
target/taskflow-1.1.0.jar
```

Lors d'un changement de version du projet, le chemin du JAR attendu par le Dockerfile devra être adapté.

## 6. Validation de la configuration

Vérifier la syntaxe du fichier Compose :

```bash
docker compose config --quiet
```

Vérifier les services, volumes et images :

```bash
docker compose config --services
docker compose config --volumes
docker compose config --images
```

L'utilisation de l'option `--quiet` évite d'afficher la configuration complète susceptible de contenir des informations sensibles.

## 7. Construction de l'image

```bash
docker compose build taskflow
```

L'image construite peut être vérifiée avec :

```bash
docker images taskflow
```

L'image locale attendue est `taskflow:local`.

## 8. Lancement interactif

Pour démarrer TaskFlow :

```bash
docker compose run --rm taskflow
```

Le menu interactif permet notamment de créer, afficher, modifier, sauvegarder et exporter les tâches.

L'option `--rm` supprime automatiquement le conteneur après son arrêt, sans supprimer le volume nommé.

Il est nécessaire de sauvegarder les modifications avec l'option 6 du menu avant de quitter l'application.

## 9. Tests dans un projet Compose isolé

Les tests de validation ont été réalisés avec un nom de projet spécifique afin de préserver les ressources Docker existantes.

```bash
docker compose -p taskflow-c4-test run --rm taskflow
```

Le volume créé automatiquement est :

```text
taskflow-c4-test_taskflow-data
```

Le réseau associé est :

```text
taskflow-c4-test_default
```

Cette isolation permet de tester le cycle de vie des ressources sans utiliser le volume de démonstration créé dans C2.

## 10. Vérification des variables d'environnement

```bash
docker compose -p taskflow-c4-test run --rm --entrypoint printenv taskflow APP_ENV TASKFLOW_DONNEES TASKFLOW_EXPORTS
```

Résultat obtenu pendant les tests :

```text
prod
/app/data/taches.txt
/app/exports
```

Seules les variables non sensibles sont affichées.

## 11. Vérification de la persistance des données

Lors du premier lancement, trois tâches de démonstration ont été créées :

| ID | Titre | Priorité | Statut |
|---|---|---|---|
| 1 | Tester Docker Compose | Élevée | Terminée |
| 2 | Vérifier le volume nommé | Normale | À faire |
| 3 | Valider les exports Excel | Basse | À faire |

Les tâches ont été sauvegardées avec l'option 6.

Après avoir quitté l'application, un nouveau conteneur a été créé avec la même commande Compose.

Les trois tâches ont été récupérées avec leurs priorités et leurs statuts d'origine.

Le fichier de sauvegarde peut être inspecté en lecture seule, lorsque le volume de test existe :

```bash
docker run --rm --mount type=volume,source=taskflow-c4-test_taskflow-data,target=/app/data,readonly --entrypoint sha256sum taskflow:local /app/data/taches.txt
```

L'empreinte SHA-256 obtenue avant et après la recréation du conteneur était identique :

```text
f9d790c1b7b6896505c1a0d77d8aa4f991548ebfaf0a341cb8988ecf5c98bb36
```

La persistance et l'intégrité du fichier de sauvegarde sont ainsi confirmées.

## 12. Vérification des exports Excel

Depuis le menu TaskFlow, sélectionner l'option 7 et saisir :

```text
rapport-c4-compose.xlsx
```

Le fichier est généré dans le conteneur à l'emplacement :

```text
/app/exports/rapport-c4-compose.xlsx
```

Grâce au bind mount, il est accessible sur la machine hôte :

```text
exports/rapport-c4-compose.xlsx
```

Sous Windows, vérifier sa présence :

```powershell
Get-ChildItem exports -Filter *.xlsx
```

Le fichier généré pendant les tests possède une taille de 3 621 octets.

Son empreinte SHA-256 est :

```text
4E6A2A789BEC1251BAAAA791247A76C0B48D1FB2C0209C40B7AEDCFD2D2B5E20
```

Le dossier `exports/` est exclu du dépôt Git.

## 13. Nettoyage des ressources Docker Compose

Pour supprimer les ressources du projet de test tout en conservant ses données persistantes :

```bash
docker compose -p taskflow-c4-test down
```

**Attention :** l'ajout de l'option `-v` supprime définitivement le volume nommé et les tâches qu'il contient.

La commande suivante a été utilisée uniquement pour supprimer les données de démonstration du projet de test C4 :

```bash
docker compose -p taskflow-c4-test down -v
```

Le résultat a confirmé la suppression du volume et du réseau du projet de test.

Les éléments suivants ont été conservés :

- Le volume de démonstration C2.
- Les quatre images locales TaskFlow.
- Les trois fichiers Excel présents sur la machine hôte.
- Les autres projets Docker actifs.

L'empreinte SHA-256 du fichier Excel C4 est restée identique après le nettoyage.

Les opérations globales de nettoyage Docker ne sont pas nécessaires pour utiliser ou arrêter TaskFlow.

## 14. Résultats de validation

| Test | Résultat |
|---|---|
| Compilation Maven | Réussi |
| Tests automatisés | 42 réussis, 0 échec, 0 erreur |
| Validation du fichier Compose | Réussi |
| Construction de l'image | Réussi |
| Chargement des variables d'environnement | Réussi |
| Lancement interactif | Réussi |
| Création du volume nommé | Réussi |
| Persistance des trois tâches | Réussi |
| Intégrité SHA-256 des données | Réussi |
| Export Excel sur la machine hôte | Réussi |
| Suppression automatique des conteneurs | Réussi |
| Nettoyage ciblé du volume et du réseau | Réussi |
| Conservation des exports après nettoyage | Réussi |
| Conservation des données C2 | Réussi |
| Exclusion des fichiers sensibles et générés de Git | Réussi |

## 15. Conclusion

Docker Compose simplifie le lancement de TaskFlow en regroupant les paramètres nécessaires dans un fichier unique.

La configuration permet de construire l'image, de charger les variables d'environnement, d'utiliser le menu interactif, de conserver les tâches entre plusieurs exécutions et de récupérer les exports Excel sur la machine hôte.

Les tests réalisés valident les fonctionnalités techniques attendues pour l'issue C4 (#83).
