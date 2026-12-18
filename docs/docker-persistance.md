# Lancement Docker et persistance des données — C2 #81

## 1. Objectif

Configurer le lancement interactif de TaskFlow dans Docker, charger les variables d'environnement depuis un fichier `.env` et assurer la persistance des tâches après la suppression et la recréation des conteneurs.

## 2. Prérequis

- Docker Desktop avec le moteur Docker démarré.
- JDK 21.
- Maven Wrapper.
- Un terminal PowerShell ouvert à la racine du projet.

## 3. Configuration de l'application

La classe `Main.java` utilise désormais la propriété `taskflow.donnees` fournie par la classe `Configuration`, plutôt qu'un chemin écrit en dur.

```java
Path cheminFichier = Paths.get(
        configuration.get("taskflow.donnees"));
```

Cette modification permet de définir l'emplacement du fichier de sauvegarde avec la variable d'environnement `TASKFLOW_DONNEES`.

Créer un fichier `.env` local à partir de `.env.example` et utiliser, pour les tests, les valeurs fictives suivantes :

```ini
APP_ENV=prod
TASKFLOW_DONNEES=/app/data/taches-c2.txt
TASKFLOW_EXPORTS=/app/exports
RAPPORTS_URL=https://example.invalid
RAPPORTS_CLE=TEST_C2_FICTIF
```

Le fichier `.env` est exclu du dépôt Git et du contexte de construction Docker. Les valeurs présentées ci-dessus sont uniquement destinées aux tests.

## 4. Construction de l'image

```powershell
.\mvnw.cmd clean package
docker build -t taskflow:1.1.0-c2 .
```

## 5. Lancement interactif

```powershell
docker run --rm -it --env-file .env taskflow:1.1.0-c2
```

L'option `-it` permet d'interagir avec le menu de TaskFlow. L'option `--env-file` transmet les variables d'environnement au conteneur.

## 6. Création du volume nommé

Utiliser un volume dédié et vide pour reproduire cette expérience.

```powershell
docker volume create taskflow-data-c2
docker volume inspect taskflow-data-c2
```

Le volume est monté dans `/app/data`, indépendamment du cycle de vie des conteneurs.

## 7. Premier conteneur

```powershell
docker run -it --name taskflow-c2-1 --env-file .env --mount type=volume,source=taskflow-data-c2,target=/app/data taskflow:1.1.0-c2
```

Créer les trois tâches suivantes, sans échéance :

| ID | Titre | Priorité | Statut |
|---|---|---|---|
| 1 | Préparer le mini-projet 3 | Élevée | Terminée |
| 2 | Vérifier la persistance Docker | Normale | À faire |
| 3 | Rédiger la documentation technique | Basse | À faire |

Sélectionner l'option 6 pour sauvegarder les données, puis l'option 0 pour quitter.

## 8. Vérification du fichier sauvegardé

```powershell
docker inspect taskflow-c2-1 --format '{{json .Mounts}}'
docker run --rm --mount type=volume,source=taskflow-data-c2,target=/app/data,readonly --entrypoint ls taskflow:1.1.0-c2 -lah /app/data
docker run --rm --mount type=volume,source=taskflow-data-c2,target=/app/data,readonly --entrypoint sha256sum taskflow:1.1.0-c2 /app/data/taches-c2.txt
```

Le fichier `taches-c2.txt` est présent dans le volume. Sa taille observée pendant le test est de 201 octets.

## 9. Suppression et recréation du conteneur

```powershell
docker rm taskflow-c2-1
docker volume ls --filter name=taskflow-data-c2
```

Le volume reste disponible après la suppression du conteneur.

Créer un deuxième conteneur en utilisant le même volume :

```powershell
docker run -it --name taskflow-c2-2 --env-file .env --mount type=volume,source=taskflow-data-c2,target=/app/data taskflow:1.1.0-c2
```

Les trois tâches sont automatiquement rechargées. Sélectionner l'option 2 pour vérifier leur contenu, puis l'option 0 pour quitter sans modifier les données.

Vérifier à nouveau l'empreinte :

```powershell
docker run --rm --mount type=volume,source=taskflow-data-c2,target=/app/data,readonly --entrypoint sha256sum taskflow:1.1.0-c2 /app/data/taches-c2.txt
```

## 10. Résultats de validation

| Vérification | Résultat |
|---|---|
| Compilation Maven | BUILD SUCCESS |
| Tests unitaires | 41 réussis, 0 échec, 0 erreur |
| Construction Docker | Réussie |
| Lancement interactif | Réussi |
| Chargement du fichier `.env` | Réussi |
| Nombre initial de tâches | 0 |
| Nombre de tâches sauvegardées | 3 |
| Nombre de tâches rechargées | 3 |
| Conservation des accents | Confirmée |
| Conservation des priorités et statuts | Confirmée |
| Intégrité SHA-256 | Confirmée |
| Code de sortie des conteneurs | 0 |

Empreinte SHA-256 observée avant et après la recréation :

```text
3ef7dc2d613d77f96a5eb64f011368b86dcae9839988769531593844f5d47091
```

## 11. Nettoyage

Après avoir quitté le deuxième conteneur :

```powershell
docker rm taskflow-c2-2
```

Le volume peut être conservé pour les prochains tests.

Attention : supprimer le volume avec `docker volume rm taskflow-data-c2` entraînerait la suppression des données qu'il contient. Cette opération n'est pas nécessaire pour terminer le test.

## 12. Conclusion

Le lancement interactif de TaskFlow avec Docker et le chargement des variables d'environnement sont fonctionnels.

Le volume Docker nommé garantit la conservation des tâches après la suppression et la recréation des conteneurs. Les trois tâches de démonstration ont été récupérées avec leurs informations d'origine, et les empreintes SHA-256 du fichier sauvegardé sont identiques.

Les exigences techniques de l'issue C2 #81 ont été validées.
