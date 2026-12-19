# Minecraft — 300 Handicaps

Mod Fabric pour **Minecraft Java 26.4.1**.

## État du projet

Le dépôt contient le premier socle technique :
- chargement Fabric ;
- commande `/handicaps` ;
- premiers effets de défi renouvelés périodiquement ;
- compilation automatique avec GitHub Actions.

La version actuelle est une **base de développement**, pas encore la version finale avec les 300 handicaps. Les prochaines étapes sont l'ajout des catégories, du menu de consultation, de la sauvegarde des paramètres et des effets visuels réglables.

## Compilation

Le workflow GitHub Actions construit le mod à chaque push. Le fichier JAR sera disponible dans l'onglet **Actions**, dans les artefacts du build réussi.

## Installation

Le JAR final se place dans le dossier `.minecraft/mods`, avec Fabric Loader et Fabric API compatibles avec Minecraft 26.4.1.
