# Revue en roleplay et allègement — Sillon (janvier 2027)

## Personas joués

1. **Débutant au printemps (1re ouverture)** : veut savoir en moins d'une minute quoi semer sur son balcon sans connaître sa date de gelée.
2. **Jardinier dehors en plein soleil, mains sales** : cherche une interface plate, contrastée, sans relief décoratif ni jargon agronomique, avec de grandes zones tactiles.
3. **Utilisateur hors réseau au fond du jardin** : vérifie une feuille abîmée sans 4G et veut comprendre la limite de l'aide locale (et savoir que seule la sauvegarde en fichier local fonctionne).

## Constats (statique, à valider sur captures)

| Fichier | Constat | Effet / risque | Action retenue |
| --- | --- | --- | --- |
| `shared/.../ui/theme/Theme.kt` | `SillonShapes` en `12/16/22/28/36.dp` | Aspect « tuile jouet », contraire à la règle Pilmil (`<= 4.dp`, `0.dp` sur conteneurs) | Passé à `4.dp` (petits/moyens contrôles) et `0.dp` (grands conteneurs) |
| `shared/.../ui/components/SillonComponents.kt` | Effet `ledge` en relief de `5–6 dp`, `RoundedCornerShape(18–22.dp)`, bordures `2.dp` | Ajoute de la lourdeur visuelle et du faux volume | Modificateur `ledge` neutralisé (plat), coins à `4.dp`, bordure `1.dp`, élévations nulles |
| `shared/.../ui/dashboard/DashboardScreen.kt` | `Brush.verticalGradient(...)` en fond d'écran | Dégradé non conforme à la charte Carnet de terrain | Remplacé par `MaterialTheme.colorScheme.background` uni |
| `shared/.../ui/SillonApp.kt:724` | `tonalElevation = 2.dp` sur `NavigationBar` | Élévation tonale non nulle | Passé à `0.dp` |
| `docs/marketing/manifest.json` | Formules vagues (« calendrier agronomique », « Compagnonnage végétal vivant », « synergies naturelles », « Encyclopédie potagère », « Soins bio ») | Ton promotionnel peu concret, freine la lisibilité | Remplacé par des bénéfices simples et vérifiables (73 fiches, 21 maladies, gelées locales, sauvegarde manuelle) |
| `app/.../feedback/ReviewPrompt.kt` | Absent de `main` | Aucune règle locale sobre pour les avis Play Store | Cherry-pick du commit `9a8fd71` (jamais avant 5 jours distincts + jalon atteint, Play Store uniquement) |

## Ce qui reste à vérifier ou à arbitrer

- Réduire encore les sous-écrans secondaires de `DashboardScreen.kt` (954 lignes) et vérifier les coins `> 4.dp` restants dans `GardenScreen.kt` et `SettingsScreen.kt`.
- Exécuter `./gradlew testDebugUnitTest :app:lintDebug --no-daemon` dès que le créneau Gradle sera libre, puis vérifier les captures Paparazzi clair/sombre et `fontScale = 2f`.
- Vérifier sur appareil réel au soleil (contrastes, cibles 48 dp, TalkBack).
