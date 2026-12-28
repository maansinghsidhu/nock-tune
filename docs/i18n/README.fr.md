# NockTune — Atelier Balistique de Tir à l'Arc Hors Ligne

**NockTune** (`com.northfield.nocktune`) est une application Android professionnelle conçue pour le calcul du FOC de flèche, l'accord de spine dynamique, le traçage de groupement sur cible et l'impression 1:1 de bandes de visée.

## Fonctionnalités Principales
- **Calculateur FOC &amp; Spine** : formule exacte `%FOC = 100 * ((BalancePoint - L/2) / L)`, énergie cinétique `KE = mv^2 / 450240`, quantité de mouvement et fléau interactif en Compose Canvas.
- **Traceur Cible Pan/Zoom** : blasons WA 10 zones, NFAA 5-Spot et Vegas 3-Spot avec anneau de rayon moyen, CEP 50% et correction virtuelle en clics.
- **Studio Bande de Visée 1:1** : interpolation quadratique 2 points et export PDF 72 DPI avec règle physique de vérification 50 mm / 2,00 po.
- **Coach IA Test Papier (Pro)** : analyse Gemini 2.5 Flash avec repli balistique hors ligne.

## Compilation
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
