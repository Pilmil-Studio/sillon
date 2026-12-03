# AGENTS.md — Sillon

Compagnon de potager hors ligne : calendrier de semis selon la date des dernières gelées, plan des parcelles, rotation, aide au diagnostic des feuilles par photo sur l'appareil. Android et iOS (Kotlin Multiplatform, Compose Multiplatform).

## Structure

```
shared/      code KMP, données au format JSON (GardenCodec, champ schemaVersion) ; commonTest
app/         appli Android ; tests src/test
iosApp/      appli iOS
specs/       spécifications (vision, modèle de diagnostic)
docs/        site ; pages legume-*.html et semis-NN-*.html générées
scripts/     gen_site.py (docs/index.html, docs/confidentialite.html), fiches-web.py, calendrier-web.py
tools/ml/    outils Python du modèle de diagnostic (.venv local : ne pas le lire ni le committer)
```

## Vérification

```sh
./gradlew :shared:testDebugUnitTest                         # ciblé
./gradlew testDebugUnitTest :app:lintDebug --no-daemon        # comme la CI (android.yml)
```

Publication : étiquette `vX.Y.Z`, uniquement sur demande.

## Pièges

- Pages d'accueil, de confidentialité, de légumes et de départements : régénérer par les scripts, ne pas éditer le HTML à la main.
- Chaînes en six jeux (défaut, de, en, es, it, nl) à deux endroits : `app/src/main/res` et `shared/src/commonMain/composeResources`.
- Changement du format de jardin : incrémenter `schemaVersion` et garder la lecture des anciennes versions.
- `app/sillon-debug.keystore` est suivi volontairement (clé de debug) ; aucune autre clé dans git.
- La sauvegarde dans le compte Google n'est pas effective dans les versions publiées : ne pas la présenter comme une fonction.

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
