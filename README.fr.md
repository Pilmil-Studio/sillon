# Sillon

**Français** · [English](README.en.md)

[![Build](https://github.com/Pilmil-Studio/sillon/actions/workflows/android.yml/badge.svg)](https://github.com/Pilmil-Studio/sillon/actions/workflows/android.yml)
[![Licence : MPL 2.0](https://img.shields.io/badge/Licence-MPL_2.0-brightgreen.svg)](LICENSE)
[![Hors ligne](https://img.shields.io/badge/R%C3%A9seau-100%25%20Hors%20ligne-orange.svg)](app/src/main/AndroidManifest.xml)
[![Android](https://img.shields.io/badge/Android-8.0%2B-brightgreen.svg)](app/build.gradle.kts)

<p align="center">
  <img src="docs/marketing/out/fr/readme_banner.png" alt="Sillon — Compagnon de potager hors ligne." width="100%">
</p>

Sillon est un compagnon de potager libre et gratuit pour Android, sans compte, sans publicité et sans permission d'accès à Internet. Il indique quoi semer, repiquer ou récolter dans la quinzaine selon votre date de dernière gelée, organise vos carrés potagers ou vos pots de balcon, affiche le niveau de preuve de chaque association de plantes, suit la rotation des cultures sur 4 ans et aide à repérer les maladies des feuilles sur l'appareil.

**[Site web](https://sillon.pilmil.org/)** · **[Google Play](https://play.google.com/store/apps/details?id=fr.pilmil.sillon)** · **[Télécharger l'APK](https://github.com/Pilmil-Studio/sillon/releases/latest)** · [Sources et limites](https://sillon.pilmil.org/sources.html) · [Confidentialité](https://sillon.pilmil.org/confidentialite.html)

## Captures d'écran

<p align="center"><img src="docs/captures/s1.webp" width="150" alt="Travaux de la quinzaine"> <img src="docs/captures/s2.webp" width="150" alt="Plan du potager"> <img src="docs/captures/s3.webp" width="150" alt="Encyclopédie des plantes"> <img src="docs/captures/s4.webp" width="150" alt="Fiche d'une plante"> <img src="docs/captures/s5.webp" width="150" alt="Docteur du potager"> <img src="docs/captures/s6.webp" width="150" alt="Réglages"></p>

## Ce que fait Sillon

- **Calendrier calé sur la dernière gelée.** Les fenêtres de semis au chaud, semis directs, repiquages et récoltes s'ajustent à la date médiane de dernière gelée de votre département (104 territoires en métropole et outre-mer, climat tropical inclus) ou à votre propre date locale. Une date médiane reste un repère : elle se règle au jour près dans l'application.
- **Plan des parcelles, balcon et intérieur.** Carrés potagers, planches en lignes, pots et rebords de fenêtre, avec estimation de la lumière intérieure et trois modes de lecture : perspective, grille à plat et liste structurée accessible.
- **Compagnonnage sourcé.** 223 associations entre plantes (141 favorables, 82 à éviter) avec affichage explicite du niveau de preuve : étayé par des essais, plausible mais peu étudié, ou tradition de jardinage. Les associations contredites par les essais (comme l'idée générale de masquage olfactif par les aromatiques) ont été retirées. Détail dans [`docs/sources-compagnonnage.md`](docs/sources-compagnonnage.md).
- **Rotation des cultures sur 4 ans.** Alerte lorsqu'une même famille botanique revient trop tôt sur une parcelle ou qu'une maladie persistante (mildiou, alternariose) a été notée dans le journal du carré.
- **73 fiches de légumes, aromatiques et fleurs.** Densité au pied carré, espacements, température de germination, arrosage, exposition et conseils pratiques.
- **Diagnostic et suivi au jardin.** Clé de symptômes pour 21 maladies et ravageurs courants avec remèdes naturels, plus une analyse photo optionnelle exécutée sur le téléphone (aide indicative : la photo n'est jamais envoyée ni conservée, et l'appli signale son incertitude plutôt que de deviner). Suivi de l'évolution par carré avec rappels locaux.

## Langues et vie privée

- **6 langues :** français, anglais, allemand, espagnol, italien, néerlandais (catalogue des 73 légumes et 21 maladies entièrement disponible en français et en anglais).
- **Zéro permission Internet.** Seules l'appareil photo (facultatif) et les notifications (si vous activez les rappels) sont demandées.
- **Sauvegardes locales** en format chiffré `.pilmil` (AES-256-GCM), JSON réimportable et CSV.

## Compiler et tester

```sh
git submodule update --init --recursive
./gradlew testDebugUnitTest :app:lintDebug
```

Code source sous licence [MPL-2.0](LICENSE). Architecture : [`documentation/ARCHITECTURE.md`](documentation/ARCHITECTURE.md).
