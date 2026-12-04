# État initial des données

Chaque scénario de vérification est exécuté dans un répertoire temporaire isolé.

Initialement, le fichier `data/taches.txt` est absent. L'application démarre donc avec une liste de tâches vide.

Le scénario `06-rechargement.txt` constitue une exception : il est exécuté dans le même répertoire temporaire que le scénario `06-sauvegarde.txt` afin de vérifier la persistance des données.

Cette stratégie garantit la reproductibilité des scénarios et évite de modifier les données réelles de l'utilisateur.

## Fichier de compatibilité avec la version 1.0.0

Le fichier `taches-v1.0.0.txt` est une sauvegarde générée directement par l'application TaskFlow à partir du tag `v1.0.0`.

- Version d'origine : `v1.0.0`
- Commit d'origine : `789d1256208004991f54eb2c2a86c7082d68fcd6`
- Date de génération : 30 novembre 2026
- Environnement : Windows, OpenJDK 21.0.9
- Format : `TASKFLOW_V1`
- Encodage : UTF-8
- Taille : 191 octets

### Contenu du fichier

Le fichier contient trois tâches fictives permettant de vérifier la conservation des différents champs.

| ID | Titre | Priorité | Échéance | Statut |
|---|---|---|---|---|
| 1 | Préparer le rapport MP1 | ELEVEE | 2030-12-15 | A_FAIRE |
| 2 | Réviser le cours Java | NORMALE | Aucune | TERMINEE |
| 3 | Vérifier la sauvegarde | BASSE | 2030-12-20 | A_FAIRE |

Les titres sont enregistrés en Base64 dans le fichier de sauvegarde.

### Intégrité du fichier

Empreinte SHA-256 :

```text
6CED6E37EC8E86BA89BFC8E30F1DF0EFAD2AB9C2A44EA1532A16B4A20AC8E66F
```

Le fichier de référence doit être conservé intact.

Pour effectuer un test de compatibilité, une copie doit être placée dans le fichier `data/taches.txt` d'un répertoire de travail temporaire.

Ce fichier est utilisé pour la vérification de compatibilité du volet B. Il ne modifie pas l'état initial des huit scénarios de non-régression du volet A.