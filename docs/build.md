# Construction du projet TaskFlow

## 1. Introduction

Dans le cadre du mini-projet 2, Maven est utilisé pour automatiser la construction du projet, gérer les dépendances et produire un JAR exécutable.

La version actuelle du projet est la version 1.1.0.

## 2. Structure du projet Maven

| Fichier ou répertoire | Rôle |
|---|---|
| `src/main/java/` | Code source de l'application |
| `src/test/java/` | Classes de test |
| `pom.xml` | Configuration Maven |
| `.mvn/` | Configuration du Maven Wrapper |
| `mvnw` | Script Maven pour Linux et macOS |
| `mvnw.cmd` | Script Maven pour Windows |
| `target/` | Fichiers générés lors de la construction |
| `docs/` | Documentation du projet |
| `verification/` | Scénarios et références de non-régression |

## 3. Configuration du fichier pom.xml

Le fichier `pom.xml` définit les caractéristiques du projet :

| Propriété | Valeur |
|---|---|
| GroupId | ca.inf1763.equipe05 |
| ArtifactId | taskflow |
| Version | 1.1.0 |
| Packaging | jar |
| Version Java | 21 |
| Encodage | UTF-8 |
| Classe principale | taskflow.Main |

Les plugins Maven utilisés sont :

| Plugin | Version | Rôle |
|---|---|---|
| maven-clean-plugin | 3.4.1 | Nettoyage des fichiers générés |
| maven-resources-plugin | 3.3.1 | Gestion des ressources |
| maven-compiler-plugin | 3.14.1 | Compilation du code Java |
| maven-surefire-plugin | 3.5.4 | Ex