# Montage Docker des exports Excel — C3 #82

## 1. Objectif

Configurer un bind mount entre le conteneur Docker TaskFlow et un dossier local afin de rendre les fichiers Excel générés accessibles directement depuis la machine hôte.

La solution doit également fonctionner sous Windows avec PowerShell et Git Bash.

## 2. Prérequis

- Docker Desktop avec le moteur Docker démarré.
- JDK 21.
- Maven Wrapper.
- PowerShell ou Git Bash.
- Un fichier `.env` local créé à partir de `.env.example`.
- Le volume de démonstration `taskflow-data-c2` contenant les trois tâches sauvegardées pendant C2.

## 3. Modifications apportées

La classe `ExportExcel` accepte désormais un dossier d'export configurable.

Le constructeur historique est conservé afin de maintenir la compatibilité avec les usages et les tests existants.

La classe `Main` transmet le dossier défini dans la configuration :

```java
ExportExcel exportExcel = new ExportExcel(
        Paths.get(configuration.get("taskflow.exports")));
```

Le dossier de destination est créé automatiquement si nécessaire.

La variable d'environnement `TASKFLOW_EXPORTS` permet de définir le dossier utilisé pour les exports.

Un nouveau test unitaire vérifie la création du dossier, la génération du fichier Excel et la validité de son contenu.

## 4. Configuration

Le fichier `.env` local doit notamment contenir :

```ini
APP_ENV=prod
TASKFLOW_DONNEES=/app/data/taches-c2.txt
TASKFLOW_EXPORTS=/app/exports
```

Les autres variables obligatoires doivent être renseignées à partir de `.env.example`, avec des valeurs fictives pour les tests.

Le fichier `.env` ne doit pas être ajouté au dépôt Git.

## 5. Construction de l'image Docker

Depuis PowerShell, à la racine du projet :

```powershell
.\mvnw.cmd clean package
docker build -t taskflow:1.1.0-c3 .
```

La compilation complète a réussi avec 42 tests, sans échec ni erreur.

## 6. Création du dossier local

```powershell
New-Item -ItemType Directory -Force -Path exports
$DossierExports = (Resolve-Path .\exports).Path
```

Le dossier `exports/` est exclu du dépôt Git par la règle suivante dans `.gitignore` :

```gitignore
exports/
```

Il est également exclu du contexte de construction Docker.

## 7. Lancement depuis PowerShell

Utiliser des noms de conteneurs et de fichiers de test qui ne sont pas déjà employés.

```powershell
docker run -it --name taskflow-c3-1 --env-file .env --mount type=volume,source=taskflow-data-c2,target=/app/data,readonly --mount "type=bind,source=$DossierExports,target=/app/exports" taskflow:1.1.0-c3
```

Le volume nommé conserve les données de C2. Il est monté en lecture seule pour éviter leur modification pendant les tests d'exportation.

Le bind mount relie le dossier local `exports/` au dossier `/app/exports` du conteneur.

Dans le menu TaskFlow :

1. Sélectionner l'option 2 pour afficher les tâches.
2. Sélectionner l'option 7 pour exporter les tâches.
3. Saisir `rapport-c3.xlsx`.
4. Sélectionner l'option 0 pour quitter.

Ne pas utiliser l'option de sauvegarde des tâches lorsque le volume de données est monté en lecture seule.

Résultat observé :

```text
Fichier Excel créé ici : /app/exports/rapport-c3.xlsx
Export Excel effectué avec succès.
```

## 8. Vérification des montages

Avant de supprimer le conteneur :

```powershell
docker inspect taskflow-c3-1 --format '{{json .Mounts}}' |
ConvertFrom-Json |
Format-List Type, Name, Source, Destination, RW
```

Les deux montages attendus sont :

| Type | Destination | Accès |
|---|---|---|
| Volume nommé | `/app/data` | Lecture seule |
| Bind mount | `/app/exports` | Lecture et écriture |

## 9. Vérification du fichier sur Windows

```powershell
Test-Path .\exports\rapport-c3.xlsx
Get-Item .\exports\rapport-c3.xlsx
Get-FileHash .\exports\rapport-c3.xlsx -Algorithm SHA256
```

Le fichier généré pendant le test possède une taille de 3 635 octets.

Il est accessible directement sur la machine hôte sans utiliser la commande `docker cp`.

## 10. Conservation après suppression du conteneur

```powershell
docker rm taskflow-c3-1
Test-Path .\exports\rapport-c3.xlsx
Get-FileHash .\exports\rapport-c3.xlsx -Algorithm SHA256
```

L'empreinte SHA-256 observée avant et après la suppression du conteneur est identique :

```text
150CAD0018E48B0A9C62E3B6D093A381C08A9D1EC63AC6CDD5CCEAFE1B27A70F
```

Le fichier Excel reste disponible sur la machine hôte après la suppression du conteneur.

## 11. Compatibilité avec Git Bash

Depuis Git Bash, à la racine du projet :

```bash
mkdir -p exports
DOSSIER_EXPORTS="$(pwd -W)/exports"
```

Lancer TaskFlow :

```bash
MSYS_NO_PATHCONV=1 docker run -it --name taskflow-c3-bash --env-file .env --mount type=volume,source=taskflow-data-c2,target=/app/data,readonly --mount "type=bind,source=$DOSSIER_EXPORTS,target=/app/exports" taskflow:1.1.0-c3
```

La commande `pwd -W` fournit le chemin Windows du dossier courant.

La variable `MSYS_NO_PATHCONV=1` désactive la conversion automatique des chemins destinés au conteneur Docker.

Sélectionner l'option 7 et saisir `rapport-c3-gitbash.xlsx`, puis quitter avec l'option 0.

Vérifier le résultat :

```bash
ls -lh exports/
sha256sum exports/rapport-c3-gitbash.xlsx
docker rm taskflow-c3-bash
```

L'export depuis Git Bash a réussi. Le fichier généré possède également une taille de 3 635 octets.

## 12. Protection des fichiers générés

Depuis PowerShell :

```powershell
git check-ignore -v .env exports/rapport-c3.xlsx exports/rapport-c3-gitbash.xlsx
git ls-files exports/
```

Les deux fichiers Excel sont ignorés par Git et aucun fichier du dossier `exports/` n'est suivi.

## 13. Résultats de validation

| Vérification | Résultat |
|---|---|
| Tests Excel | 3 réussis |
| Tests Maven complets | 42 réussis |
| Échecs et erreurs | 0 |
| Construction Docker | Réussie |
| Chargement des tâches C2 | 3 tâches |
| Export PowerShell | Réussi |
| Export Git Bash | Réussi |
| Accessibilité des exports sur Windows | Confirmée |
| Conservation après suppression du conteneur | Confirmée |
| Intégrité SHA-256 du premier export | Confirmée |
| Codes de sortie des applications | 0 |
| Exclusion des exports par Git | Confirmée |

## 14. Limites et précautions

Les chemins absolus explicitement fournis restent autorisés pour préserver la compatibilité historique de la classe `ExportExcel`. Le dossier configurable ne constitue pas un mécanisme de confinement des chemins.

Les fichiers Excel générés sont des artefacts locaux et ne doivent pas être ajoutés au dépôt.

Le volume `taskflow-data-c2` est conservé pour les prochaines validations. Sa suppression entraînerait la perte des données de démonstration.

## 15. Conclusion

Le bind mount permet de récupérer directement les fichiers Excel générés dans Docker depuis la machine hôte.

Les tests réalisés avec PowerShell et Git Bash démontrent la compatibilité de la solution sous Windows.

Les fichiers exportés restent accessibles après la suppression des conteneurs, et leur exclusion du dépôt Git est assurée.

Les exigences techniques de l'issue C3 #82 ont été validées.