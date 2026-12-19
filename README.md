# Minecraft — 300 Handicaps

Mod Fabric pour **Minecraft Java 26.4.1**.

## Fonctionnalités

- Catalogue de 300 handicaps répartis en 10 catégories.
- `/handicaps` et `/handicaps <page>` : 15 entrées par page.
- `/handicaps status`, `on`, `off`, `enable <id>`, `disable <id>`, `reset` et `reload`.
- Configuration persistante dans `config/handicaps300.json`.
- Moteur serveur appelé à chaque seconde, avec règles par familles d'identifiants.

## État honnête de l'implémentation

Les identifiants **1–240 et 271–300** sont raccordés au moteur serveur. Ils activent des pénalités regroupées par famille : ralentissement pour les déplacements/exploration/environnement, fatigue minière pour inventaire/minage/construction, faim pour survie/règles spéciales et faiblesse pour les interactions. Les effets sont renouvelés périodiquement et restent configurables individuellement.

Important : cela ne signifie pas que ces 270 entrées possèdent déjà chacune un comportement unique. Plusieurs handicaps d'une même catégorie partagent actuellement une règle commune. Les **30 effets visuels (241–270)** ne sont pas encore codés : ils nécessitent une partie cliente et un système de rendu. Les comportements contextuels détaillés (bateau, inventaire, four, biomes, etc.) restent à affiner pour correspondre précisément à chaque intitulé.

Le défi doit rester jouable : pas de commandes inversées, d'écran retourné, de perte définitive d'objets ni de blocage permanent des actions essentielles.

## Compilation et installation

GitHub Actions compile le projet à chaque push. Après un build réussi, le JAR apparaît dans les artefacts du workflow. Place-le dans `.minecraft/mods` avec Fabric Loader et Fabric API compatibles avec Minecraft 26.4.1.
