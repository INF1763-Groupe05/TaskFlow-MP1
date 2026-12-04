## Issue #19 - Tests unitaires

Fichier teste : TestFonctionnalites.java

| Test | Resultat attendu | Resultat observe | Conclusion |
|---|---|---|---|
| Modifier la priorité | La priorité est modifiée | OK | Réussi |
| Priorité null refusée | La priorité invalide est refusée | OK | Réussi |
| Priorité : identifiant inexistant | Retourne false | OK | Réussi |
| Terminer une tâche | Le statut devient TERMINEE | OK | Réussi |
| Terminer une seule tâche | L'autre tâche reste A_FAIRE | OK | Réussi |
| Tâche déjà terminée | Le statut reste TERMINEE | OK | Réussi |
| Terminer une tâche inexistante | Retourne false | OK | Réussi |
| Priorité sans modifier les autres champs | Les autres champs sont conservés | OK | Réussi |

**Résultat final : 8 tests réussis sur 8.**


---

## MP2 — Volet A : Filet de sécurité

### Objectif

Mettre en place des scénarios rejouables permettant de vérifier que les opérations de refactoring ne modifient pas le comportement initial de TaskFlow.

**Version de référence :** v1.0.0

**Commit de référence :** 789d125

### Scénarios de non-régression

| Scénario | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 01-ajout | Titre, priorité élevée, échéance | Création correcte de la tâche | Sortie identique à la référence | Réussi |
| 02-liste | Deux tâches | Affichage des deux tâches | Sortie identique à la référence | Réussi |
| 03-priorite | Tâche ID 1, priorité basse puis élevée | Modification de la priorité | Sortie identique à la référence | Réussi |
| 04-echeance | Tâche ID 1, modification de date puis suppression | Modification et suppression de l'échéance | Sortie identique à la référence | Réussi |
| 05-statut | Tâche ID 1 | Passage au statut Terminée | Sortie identique à la référence | Réussi |
| 06-sauvegarde | Deux tâches dont une terminée | Sauvegarde des tâches | Sortie identique à la référence | Réussi |
| 06-rechargement | Données précédemment sauvegardées et nouvelle tâche | Rechargement des tâches et conservation des identifiants existants | Sortie identique à la référence | Réussi |
| 07-erreur | Saisies invalides, titre vide, date invalide, identifiant inexistant | Affichage des messages d'erreur | Sortie identique à la référence | Réussi |

### État initial des données

Chaque scénario est exécuté dans un répertoire temporaire isolé, sans fichier de données initial.

Le scénario de rechargement utilise les données produites par le scénario de sauvegarde.

Les dates utilisées sont fixes afin de garantir la reproductibilité des vérifications.

### Organisation des fichiers

- `verification/scenarios/` : fichiers de saisies.
- `verification/references/` : sorties de référence générées avec la version v1.0.0.
- `verification/donnees/` : documentation de l'état initial des données.
- `verification/rejouer.sh` : script de vérification automatique.

### Exécution des vérifications

Depuis la racine du projet, exécuter dans Git Bash :

`bash verification/rejouer.sh`

Le script compile le programme, exécute les scénarios et compare les sorties obtenues aux références à l'aide de la commande `diff`.

### Résultat final

- Nombre de scénarios exécutés : 8
- Nombre de scénarios réussis : 8
- Nombre de scénarios échoués : 0

Aucune différence de comportement n'a été détectée par rapport aux sorties de référence.

Les scénarios devront être rejoués après chaque étape de refactoring. Les fichiers de référence ne doivent pas être modifiés lors d'un refactoring.

---

## MP2 — Volet B : Migration Maven, compatibilité et reproductibilité

### Objectif

Vérifier que la migration du projet vers Maven conserve le comportement initial de TaskFlow, permet le rechargement des données du mini-projet 1 et garantit la construction de l'application depuis un clone neuf.

### Issues concernées

- #38 — B1 : Réorganiser le projet selon la structure Maven.
- #39 — B2 : Configurer Maven et Maven Wrapper.
- #40 — B3 : Vérifier la compatibilité et la reproductibilité du build.

### Environnement de vérification

| Élément | Valeur |
|---|---|
| Date | 30 novembre 2026 |
| Système d'exploitation | Windows |
| Terminaux | PowerShell et Git Bash |
| JDK | OpenJDK 21.0.9 |
| Version Maven configurée | 3.9.11 |
| Version de référence | v1.0.0 |
| Commit de référence | 789d1256208004991f54eb2c2a86c7082d68fcd6 |
| Version testée | 1.1.0-SNAPSHOT |
| Commit du code testé | fdfab85 |

### 1. Vérification de la compatibilité des données

#### Génération du fichier de référence

Le tag `v1.0.0` a été récupéré dans un répertoire de travail Git indépendant à l'aide de la commande :

```powershell
git worktree add --detach ../TaskFlow-v1.0.0 v1.0.0
```

Les sources de cette version ont été compilées avec Java 21 :

```powershell
javac -encoding UTF-8 -d out taskflow/Main.java taskflow/GestionnaireTaches.java taskflow/ModeleTache.java taskflow/SauvegardeTaches.java
```

L'application a ensuite été exécutée :

```powershell
java "-Dfile.encoding=UTF-8" -cp out taskflow.Main
```

Trois tâches ont été créées avec différentes priorités, échéances et différents statuts.

Un premier essai a révélé un problème d'encodage des caractères accentués dans le terminal Windows. La configuration du terminal en UTF-8 a permis de générer correctement les données, sans modification du code source.

Le fichier de sauvegarde a été copié dans :

`verification/donnees/taches-v1.0.0.txt`

Les titres ont été décodés depuis leur représentation Base64 afin de vérifier la conservation des caractères accentués.

#### Données utilisées

| ID | Titre | Priorité | Échéance | Statut |
|---|---|---|---|---|
| 1 | Préparer le rapport MP1 | ELEVEE | 2030-12-15 | A_FAIRE |
| 2 | Réviser le cours Java | NORMALE | Aucune | TERMINEE |
| 3 | Vérifier la sauvegarde | BASSE | 2030-12-20 | A_FAIRE |

#### Procédure de vérification

Depuis la racine du projet, sous PowerShell :

```powershell
.\mvnw.cmd clean package

$Classes = (Resolve-Path target/classes).Path
$Reference = (Resolve-Path verification/donnees/taches-v1.0.0.txt).Path

$Test = Join-Path $env:TEMP ("TaskFlow-compatibilite-" + [guid]::NewGuid().ToString())

New-Item -ItemType Directory -Path "$Test\data" -Force
Copy-Item $Reference "$Test\data\taches.txt"

$HashAvant = (Get-FileHash "$Test\data\taches.txt" -Algorithm SHA256).Hash

Push-Location $Test

java "-Dfile.encoding=UTF-8" -cp "$Classes" taskflow.Main
```

Dans le menu de TaskFlow :

1. Sélectionner l'option 2 pour afficher les tâches.
2. Vérifier les identifiants, titres, priorités, échéances et statuts.
3. Sélectionner l'option 6 pour sauvegarder les données sans les modifier.
4. Sélectionner l'option 0 pour quitter.

Comparer ensuite les empreintes des fichiers :

```powershell
$HashApres = (Get-FileHash data/taches.txt -Algorithm SHA256).Hash

$HashAvant -eq $HashApres

(Get-FileHash $Reference -Algorithm SHA256).Hash -eq $HashAvant

Pop-Location
```

#### Résultats obtenus

| Vérification | Résultat |
|---|---|
| Compilation Maven | BUILD SUCCESS |
| Nombre de tâches chargées | 3 sur 3 |
| Conservation des identifiants | Réussie |
| Conservation des titres accentués | Réussie |
| Conservation des priorités | Réussie |
| Conservation des échéances | Réussie |
| Conservation des statuts | Réussie |
| Nouvelle sauvegarde | Réussie |
| Comparaison SHA-256 avant/après | True |
| Intégrité du fichier de référence | Confirmée |

Empreinte SHA-256 avant et après la sauvegarde :

```text
6CED6E37EC8E86BA89BFC8E30F1DF0EFAD2AB9C2A44EA1532A16B4A20AC8E66F
```

**Conclusion :** les trois tâches issues de la version `v1.0.0` ont été rechargées et sauvegardées par la version `1.1.0-SNAPSHOT` sans perte de données. Les fichiers avant et après la sauvegarde sont identiques.

### 2. Construction depuis un clone neuf

#### Procédure

Le dépôt GitHub a été cloné dans un nouveau répertoire temporaire indépendant du projet de développement.

```powershell
$Clone = Join-Path $env:TEMP ("TaskFlow-clone-" + [guid]::NewGuid().ToString())

git clone --branch main --single-branch https://github.com/INF1763-Groupe05/TaskFlow-MP1.git "$Clone"

Set-Location $Clone
```

Avant la compilation, les vérifications suivantes ont été effectuées :

- Absence du dossier `target/`.
- Absence du dossier `out/`.
- Absence du dossier `logs/`.
- Absence de fichiers `.class`.
- Présence du fichier `pom.xml` et des fichiers Maven Wrapper.
- État Git propre.

Les chemins de l'installation manuelle de Maven ont été retirés temporairement du PATH, en conservant les chemins nécessaires à PowerShell, Git et Java.

Un nouveau répertoire temporaire a été utilisé pour isoler le cache Maven.

```powershell
$CacheMaven = Join-Path $env:TEMP ("TaskFlow-maven-" + [guid]::NewGuid().ToString())

New-Item -ItemType Directory -Path $CacheMaven

$env:MAVEN_USER_HOME = $CacheMaven

.\mvnw.cmd "-Dmaven.repo.local=$CacheMaven\repository" clean package
```

L'application a ensuite été exécutée avec les classes produites par Maven :

```powershell
java "-Dfile.encoding=UTF-8" -cp target/classes taskflow.Main
```

L'option 2 a permis de vérifier que la liste était initialement vide, puis l'option 0 a permis de quitter l'application.

#### Résultats obtenus

| Vérification | Résultat |
|---|---|
| Clonage du dépôt | Réussi |
| Commit cloné | fdfab85 |
| Téléchargement des plugins et dépendances de construction | Réussi |
| Compilation des sources principales | 4 fichiers compilés |
| Compilation des sources de test | 6 fichiers compilés |
| Construction Maven | BUILD SUCCESS |
| Code de sortie | 0 |
| Temps de construction | 15,270 secondes |
| Fichier généré | target/taskflow-1.1.0-SNAPSHOT.jar |
| Taille du JAR | 16 661 octets |
| Démarrage de l'application | Réussi |
| Nombre initial de tâches | 0 |
| Affichage de la liste vide | Conforme |
| Fermeture de l'application | Réussie |
| État Git après compilation | Propre |

**Conclusion :** la construction de TaskFlow depuis un clone neuf est fonctionnelle sous Windows avec Java 21 et Maven Wrapper.

### 3. Vérification de la non-régression

Les huit scénarios du volet A ont été rejoués après la migration Maven, depuis la branche `feature/B3-verification-build`.

Commande exécutée dans Git Bash :

```bash
bash verification/rejouer.sh
```

| Scénario | Résultat |
|---|---|
| 01-ajout | Comportement identique |
| 02-liste | Comportement identique |
| 03-priorite | Comportement identique |
| 04-echeance | Comportement identique |
| 05-statut | Comportement identique |
| 06-sauvegarde | Comportement identique |
| 06-rechargement | Comportement identique |
| 07-erreur | Comportement identique |

Bilan :

- Scénarios exécutés : 8.
- Scénarios réussis : 8.
- Scénarios échoués : 0.
- Code de sortie du script : 0.

**Conclusion :** aucune différence de comportement n'a été détectée pour les huit scénarios par rapport aux sorties de référence de la version `v1.0.0`.

### 4. Emplacement des données

Le fichier utilisé par TaskFlow est `data/taches.txt`.

Ce chemin est relatif au répertoire de travail de l'application et non à l'emplacement du code source ou des classes compilées.

La migration vers la structure Maven ne modifie pas ce chemin.

Le fichier historique conservé dans `verification/donnees/taches-v1.0.0.txt` est uniquement destiné aux vérifications de compatibilité.

### 5. Limites des vérifications

- Les vérifications B3 ont été réalisées sous Windows. Linux et macOS n'ont pas été directement testés.
- Les anciennes classes de test sont compilées, mais Maven Surefire indique zéro test exécuté automatiquement.
- Le chemin de la distribution Maven utilisée lors du test avec cache isolé reste à confirmer.
- Les vérifications concernent la version intermédiaire `1.1.0-SNAPSHOT` au commit `fdfab85`, et non la future version finale `v1.1.0`.
- Le JAR produit à cette étape n'est pas encore l'artefact autonome prévu pour le volet D.

### 6. Conclusion du volet B

La migration vers Maven a été vérifiée avec succès.

Les anciennes données sont compatibles avec la nouvelle structure du projet, la construction depuis un clone neuf fonctionne et les huit scénarios de non-régression présentent des résultats identiques aux références.

Aucun changement de comportement n'a été détecté dans les vérifications réalisées.