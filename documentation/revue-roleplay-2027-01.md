# Revue en roleplay et allègement — Sillon (janvier 2027)

## Personas joués

1. **Débutant sur balcon au printemps (1re ouverture)** : ouvre l'appli avec un sachet de radis ou tomates cerises sans connaître la date de dernière gelée de sa région. Attend un repère clair en moins d'une minute, sans jargon agronomique ni inscription.
2. **Jardinier dehors au soleil, mains terreuses (un pouce)** : consulte ses carrés et coche les tâches de la quinzaine. A besoin de contrastes nets, d'une interface plate sans ombres ni relief décoratif, de cibles tactiles d'au moins 48 dp et d'aucun geste caché.
3. **Utilisateur hors réseau au fond du jardin (`fontScale = 2f` / TalkBack)** : vérifie une feuille abîmée sans 4G et veut comprendre immédiatement la limite du modèle embarqué (aide indicative, sans envoi ni conservation après analyse), et savoir que seule la sauvegarde manuelle en fichier local est active.

## Tableau d'élagage et de corrections

| Périmètre / fichier | Constat | Effet / risque | Statut |
| --- | --- | --- | --- |
| `shared/src/commonMain/kotlin/fr/pilmil/sillon/ui/theme/Theme.kt` | `SillonShapes` en `12/16/22/28/36.dp` | Aspect arrondi décoratif contraire à la charte Carnet de terrain (`<= 4.dp`, `0.dp` sur conteneurs) | Fait (`4.dp` contrôles, `0.dp` conteneurs) |
| `shared/src/commonMain/kotlin/fr/pilmil/sillon/ui/components/SillonComponents.kt:188,246,254,283` | Effet `ledge` de `5–6 dp`, bordures `2.dp`, badges à `50 %` et sélecteur à `12.dp` / `8.dp` | Lourdeur visuelle et faux volume | Fait (`ledge` plat, `1.dp`, badges et sélecteur à `4.dp`) |
| `shared/src/commonMain/kotlin/fr/pilmil/sillon/ui/catalog/CatalogScreen.kt:187,311–314` | Champ de recherche à `14.dp` et badges alignés en `Row` (retour à la ligne lettre par lettre sur `Tomate cerise`) | Non-conformité de rayon et badge vertical illisible | Fait (champ de recherche à `4.dp` et `FlowRow` pour passer les badges à la ligne entre eux) |
| `shared/src/commonMain/kotlin/fr/pilmil/sillon/ui/dashboard/DashboardScreen.kt` | `Brush.verticalGradient(...)` en fond d'écran | Dégradé non conforme | Fait (fond uni `MaterialTheme.colorScheme.background`) |
| `shared/src/commonMain/kotlin/fr/pilmil/sillon/ui/SillonApp.kt:724` | `tonalElevation = 2.dp` sur `NavigationBar` | Élévation tonale non nulle | Fait (`0.dp`) |
| `shared/src/commonMain/kotlin/fr/pilmil/sillon/data/EnumTranslationsI18n.kt:440-465` et `WeeklyActionPlanner.kt:209` | Cas `LocalWeather.HEATWAVE` absent sur `origin/main` | Compilation Kotlin cassée en CI | Fait (traductions DE/ES/IT/NL et traitement aligné sur `DRY_HOT`) |
| `docs/marketing/manifest.json` | Formules vagues (« calendrier agronomique », « synergies naturelles », « Encyclopédie potagère », « Soins bio ») | Ton promotionnel peu concret | Fait (bénéfices simples et vérifiables : 73 fiches, 21 maladies, gelées locales, sauvegarde manuelle) |
| `app/src/main/java/fr/pilmil/sillon/feedback/ReviewPrompt.kt` | Règle absente de `main` | Aucune base sobre pour une future invite Play Store | Fait (règle pure hors ligne + tests, **inactive** sans SDK Play Core tant qu'un renvoi hors ligne n'est pas branché) |
| `DashboardScreen.kt` (954 lignes) et coins résiduels dans `GardenScreen.kt` / `SettingsScreen.kt` | Densité de sections et éventuels arrondis restants | Charge de lecture à la première ouverture | Proposé pour validation produit |
| Données agronomiques, niveaux de preuve du compagnonnage et absence de permission `INTERNET` | Invariants métier et confiance | Toute suppression altérerait la fiabilité | Invariant à conserver |

## Ce qui reste à vérifier

- Exécuter la suite CI locale (`ktlintCheck`, `detekt`, `testDebugUnitTest`, `:app:lintDebug`, `:screenshots:verifyPaparazziDebug`) puis inspecter les captures clair/sombre et `fontScale = 2f`.
- Vérifier sur appareil réel au soleil (contrastes, cibles 48 dp, lecteur d'écran TalkBack).
- Arbitrer le branchement ultérieur (ou non) de `ReviewPrompt` sur un renvoi manuel vers Play Store.
