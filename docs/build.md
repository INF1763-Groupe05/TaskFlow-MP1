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

| Propriété | Valeur |
|---|---|
| GroupId | ca.inf1763.equipe05 |
| ArtifactId | taskflow |
| Version | 1.1.0 |
| Packaging | jar |
| Version Java | 21 |
| Encodage | UTF-8 |
| Classe principale | taskflow.Main |

### Plugins Maven

| Plugin | Version | Rôle |
|---|---|---|
| maven-clean-plugin | 3.4.1 | Nettoyage des fichiers générés |
| maven-resources-plugin | 3.3.1 | Gestion des ressources |
| maven-compiler-plugin | 3.14.1 | Compilation du code Java |
| maven-surefire-plugin | 3.5.4 | Exécution des tests compatibles |
| maven-jar-plugin | 3.4.2 | Construction du JAR |
| maven-shade-plugin | 3.6.1 | Production du Fat JAR exécutable |

## 4. Gestion des dépendances

### Dépendances directes

| Dépendance | Version | Scope | Utilisation |
|---|---|---|---|
| poi-ooxml | 5.5.1 | compile | Export Excel |
| log4j-api | 2.26.1 | compile | API de journalisation |
| log4j-core | 2.26.1 | runtime | Implémentation de journalisation |
| slf4j-api | 2.0.17 | compile | Interface de journalisation |
| log4j-slf4j2-impl | 2.26.1 | runtime | Liaison entre SLF4J et Log4j |

### Dépendances transitives

Les onze dépendances transitives identifiées sont récupérées automatiquement par Maven : poi, commons-codec, commons-math3, SparseBitSet, poi-ooxml-lite, xmlbeans, commons-compress, commons-lang3, commons-io, curvesapi et commons-collections4.

### Scopes utilisés

- `compile` : nécessaire à la compilation et à l'exécution.
- `runtime` : nécessaire à l'exécution.

### Choix des versions

Les versions sont fixées dans le fichier `pom.xml` afin de favoriser la reproductibilité de la construction et de limiter les problèmes de compatibilité.

## 5. Arbre des dépendances

Sous Windows :

`.\mvnw.cmd dependency:tree`

Sous Linux ou macOS :

`./mvnw dependency:tree`

L'analyse réalisée a permis d'identifier cinq dépendances directes et onze dépendances transitives.

## 6. Construction du projet

Le projet nécessite Java 21 et utilise Maven Wrapper. Aucune installation manuelle de Maven n'est nécessaire.

Sous Windows :

`.\mvnw.cmd clean package`

Sous Linux ou macOS :

`./mvnw clean package`

Principales étapes :

- `clean` : suppression du dossier target.
- `compile` : compilation du code.
- `test` : exécution des tests configurés.
- `package` : génération du JAR et intégration des dépendances.

## 7. Production du JAR exécutable

Le Maven Shade Plugin, version 3.6.1, est exécuté pendant la phase `package`.

Il permet de produire un Fat JAR contenant le code compilé et les dépendances nécessaires à l'exécution de l'application.

La classe principale `taskflow.Main` est déclarée dans le manifeste du JAR.

La configuration utilise également un transformateur pour regrouper les déclarations de services des dépendances.

### Taille des fichiers JAR

| JAR | Taille observée lors des vérifications précédentes |
|---|---|
| JAR classique | 17 Ko |
| Fat JAR | 21 Mo |

L'augmentation de la taille est due à l'intégration des dépendances directes et transitives.

### Exécution de la version 1.1.0

`java -jar target/taskflow-1.1.0.jar`

Cette exécution nécessite Java, mais ne nécessite ni Maven ni les fichiers sources.

## 8. Problème Log4j et solution retenue

Apache POI utilise `log4j-api`. L'ajout de `log4j-core` permet de fournir une implémentation de journalisation.

La classe `ExportExcel` utilise également SLF4J. La dépendance `log4j-slf4j2-impl` permet de rediriger ses messages vers Log4j 2.

Les composants Log4j utilisent la même version, 2.26.1, afin de limiter les conflits de compatibilité.

Un test effectué avec JShell a permis de créer un classeur Excel sans avertissement Log4j ou SLF4J.

L'export complet reste à vérifier lors des vérifications finales.

## 9. Résultats des vérifications précédentes

La commande suivante a été exécutée avec la version de développement :

`java -jar target/taskflow-1.1.0-SNAPSHOT.jar`

| Vérification | Résultat |
|---|---|
| Génération du JAR | OK |
| Exécution du JAR | OK |
| Sauvegarde des tâches | OK |
| Rechargement des tâches | OK |
| Test indépendant de journalisation | OK |

Ces résultats correspondent aux vérifications précédemment documentées.

Les vérifications finales de la version 1.1.0 seront réalisées dans le cadre de l'Issue D3.

## 10. Traçabilité

- [B1 – Structure Maven, Issue #38](https://github.com/INF1763-Groupe05/TaskFlow-MP1/issues/38)
- [B2 – Configuration Maven, Issue #39](https://github.com/INF1763-Groupe05/TaskFlow-MP1/issues/39)
- [B3 – Vérification du build, Issue #40](https://github.com/INF1763-Groupe05/TaskFlow-MP1/issues/40)
- [PR #51 – Structure Maven](https://github.com/INF1763-Groupe05/TaskFlow-MP1/pull/51)
- [PR #55 – Configuration Maven](https://github.com/INF1763-Groupe05/TaskFlow-MP1/pull/55)
- [PR #56 – Vérification du build](https://github.com/INF1763-Groupe05/TaskFlow-MP1/pull/56)
- [PR #60 – Correction des dépendances Maven](https://github.com/INF1763-Groupe05/TaskFlow-MP1/pull/60)
- [PR #61 – Version 1.1.0](https://github.com/INF1763-Groupe05/TaskFlow-MP1/pull/61)
- [D3 – Vérifications finales, Issue #47](https://github.com/INF1763-Groupe05/TaskFlow-MP1/issues/47)