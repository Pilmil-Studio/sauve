# AGENTS.md — Sauve

Premiers secours hors ligne, guidage vocal, visuel et haptique, FR et EN. Android et iOS (Kotlin Multiplatform, Compose Multiplatform).

## Structure

```
shared/        code KMP, dont FirstAidData (contenu des gestes) ; commonTest
app/           appli Android
screenshots/   captures Paparazzi
iosApp/        appli iOS
docs/          site (confidentialité, sources, en/)
```

## Vérification

```sh
./gradlew :shared:testReleaseUnitTest detekt                                         # ciblé
./gradlew testReleaseUnitTest :app:lintDebug detekt :shared:koverVerify --no-daemon    # comme la CI
```

Couverture minimale de `shared` : 12 % (`koverVerify`), ne pas la baisser. Publication : étiquette `vX.Y.Z`, uniquement sur demande.

## Pièges

- Contenu de secourisme : aucune modification d'un geste ou d'une consigne sans source officielle citée dans `docs/sources.html` et `docs/en/sources.html`.
- Le parcours d'urgence est couvert par des tests : les garder verts.
- `.gitignore` n'exclut pas les clés (`*.jks`, `*.keystore`) : vérifier avant tout commit. Seule `app/sauve-debug.keystore` est suivie volontairement.

## Règles du dépôt

- Hors ligne par principe : aucune permission réseau, aucun traceur, aucun compte, aucune bibliothèque qui en ajoute.
- Données de test fabriquées uniquement, jamais de données réelles d'utilisateur, ni dans les tests ni dans les captures.
- `pilmil-core/` est un sous-module (`git submodule update --init --recursive` avant tout Gradle). Ne pas le modifier depuis ce dépôt : changer `Pilmil-Studio/pilmil-core`, puis faire avancer le sous-module dans un commit dédié (`Sous-module pilmil-core : …`).
- Pas de build complet en local (la machine de dev chauffe) : lancer la tâche de test ciblée ci-dessus, sinon s'en remettre à la CI.
- Ce dépôt est développé avec l'aide d'agents, et c'est assumé ; l'auteur des commits reste le mainteneur : pas de ligne `Co-Authored-By` ni de signature d'outil dans les commits, le code ou les PR.
- Messages de commit en français : `Domaine : ce qui change`.
- Markdown : un paragraphe par ligne.

## Travail à plusieurs agents

- Une tâche = une branche = un worktree frère (`git worktree add ../<dépôt>-<tâche> -b <type>/<tâche>`). Jamais deux agents dans le même dossier ; personne n'écrit directement sur `main`.
- Si `../.orchestration/<dépôt>/TODO.md` existe (fichier hors git, partagé entre worktrees ; `<dépôt>` = nom du checkout principal), le lire avant de commencer, y réserver sa tâche et son périmètre de fichiers, et ne toucher qu'à ce périmètre.
- Une tâche se termine par la commande de vérification (résultat noté dans `TODO.md`) et un commit sur sa branche ; la fusion dans `main` se fait après relecture.
