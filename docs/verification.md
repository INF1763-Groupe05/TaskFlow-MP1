@'

### Résultats préliminaires D3 — 4 décembre 2026

Environnement : Windows 11, Java 21.0.12.1, Maven 3.9.11.

| Vérification | Résultat |
|---|---|
| Non-régression | 8/8 scénarios réussis |
| Compatibilité des anciennes données | SHA256 identiques, affichage à confirmer |
| Construction Maven | BUILD SUCCESS en 24,291 secondes |
| JAR autonome | Création, sauvegarde et rechargement réussis |
| Export Excel nominal | Réussi avec réserve sur les accents |
| Export Excel vide | Réussi |
| Échec export Excel | Erreur correctement gérée |
| Journalisation | Aucun fichier log généré |
| Messages Log4j | Aucun avertissement au démarrage |

Le script de non-régression a été adapté à Maven dans le PR #68.
Les fichiers de référence ont été conservés.

La Release v1.1.0, commit 4066155, fonctionne sans Maven ni code source.

La validation définitive reste à effectuer après intégration de tous les refactorings.

'@ | Add-Content -Path .\docs\verification.md -Encoding UTF8
### Résultats préliminaires D3 — 4 décembre 2026

Environnement : Windows 11, Java 21.0.12.1, Maven 3.9.11.

| Vérification | Résultat |
|---|---|
| Non-régression | 8/8 scénarios réussis |
| Compatibilité des anciennes données | SHA256 identiques, affichage à confirmer |
| Construction Maven | BUILD SUCCESS en 24,291 secondes |
| JAR autonome | Création, sauvegarde et rechargement réussis |
| Export Excel nominal | Réussi avec réserve sur les accents |
| Export Excel vide | Réussi |
| Échec export Excel | Erreur correctement gérée |
| Journalisation | Aucun fichier log généré |
| Messages Log4j | Aucun avertissement au démarrage |

Le script de non-régression a été adapté à Maven dans le PR #68.
Les fichiers de référence ont été conservés.

La Release v1.1.0, commit 4066155, fonctionne sans Maven ni code source.

La validation définitive reste à effectuer après intégration de tous les refactorings.

