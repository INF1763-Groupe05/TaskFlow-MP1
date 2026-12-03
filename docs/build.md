# Build et dépendances Maven

## 1. Dépendances

L'analyse des dépendances a été effectuée avec la commande :

`./mvnw dependency:tree`

Le projet contient 5 dépendances directes et 11 dépendances transitives.

### Dépendances directes

| Dépendance | Version | Scope |
|---|---|---|
| poi-ooxml | 5.5.1 | compile |
| log4j-api | 2.26.1 | compile |
| log4j-core | 2.26.1 | runtime |
| slf4j-api | 2.0.17 | compile |
| log4j-slf4j2-impl | 2.26.1 | runtime |

### Dépendances transitives

Elles sont récupérées automatiquement par Maven : poi, commons-codec, commons-math3, SparseBitSet, poi-ooxml-lite, xmlbeans, commons-compress, commons-lang3, commons-io, curvesapi et commons-collections4.

### Scopes utilisés

- `compile` : nécessaire à la compilation et à l'exécution.
- `runtime` : nécessaire uniquement à l'exécution.

## 2. Journalisation

Apache POI utilise `log4j-api`. L'ajout de `log4j-core` permet de fournir une implémentation de journalisation.

La classe `ExportExcel` utilise également SLF4J. La dépendance `log4j-slf4j2-impl` permet de rediriger ses messages vers Log4j.

Les composants Log4j utilisent la même version afin d'éviter les conflits de compatibilité.

Un test effectué avec JShell a permis de créer un classeur Excel sans avertissement Log4j ou SLF4J. L'export complet reste à vérifier après intégration.

## 3. Choix des versions

Les versions stables sont fixées dans le `pom.xml` afin de garantir une construction reproductible et de limiter les problèmes de compatibilité.

## 4. JAR exécutable

Le Maven Shade Plugin (3.6.1) permet de générer un JAR contenant les classes du projet et ses dépendances.

La classe principale est `taskflow.Main`.

Le plugin est exécuté pendant la phase `package`.

Commande de construction :

`./mvnw clean package`

Principales étapes :

- `clean` : suppression du dossier target.
- `compile` : compilation du code.
- `test` : exécution des tests configurés.
- `package` : génération du JAR et intégration des dépendances.

## 5. Taille du JAR

| JAR | Taille |
|---|---|
| JAR classique | 17 Ko |
| Fat JAR | 21 Mo |

L'augmentation de la taille est due à l'intégration des dépendances directes et transitives.

## 6. Vérification

Commande exécutée:

`java -jar target/taskflow-1.1.0-SNAPSHOT.jar`

- Génération du JAR : OK
- Exécution du JAR : OK
- Sauvegarde des tâches : OK
- Rechargement des tâches : OK
- Test indépendant de journalisation : OK

