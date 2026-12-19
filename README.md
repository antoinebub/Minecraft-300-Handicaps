# Minecraft — 300 Handicaps

Mod Fabric pour **Minecraft Java 26.4.1**.

## Contenu présent dans le dépôt

- Catalogue de **300 handicaps** répartis en catégories de déplacement, inventaire/fabrication, survie, environnement, récolte/minage, construction, interactions, effets visuels et exploration.
- Commande `/handicaps` avec affichage paginé (15 entrées par page).
- Commande `/handicaps <page>` pour parcourir le catalogue.
- Commande `/handicaps status` pour voir l'état du défi.
- Trois effets de difficulté de base renouvelés régulièrement : déplacement ralenti, minage ralenti et faim accrue.
- Workflow GitHub Actions pour compiler automatiquement le projet.

## État du développement

Le catalogue de 300 entrées et le premier moteur de défi sont en place. **Les 300 handicaps ne sont pas encore tous implémentés comme effets de jeu distincts** : cette version est une base jouable en cours de développement. Les prochains travaux sont l'activation réelle des règles du catalogue, les réglages sauvegardés entre les sessions, et les effets visuels légers côté client.

Les handicaps doivent rester jouables : pas de commandes inversées, d'écran retourné, de perte définitive d'objets ni de blocage permanent des actions essentielles.

## Compilation et installation

Le workflow GitHub Actions construit le mod à chaque push. Après un build réussi, le JAR sera disponible dans l'onglet **Actions**, dans les artefacts du workflow.

Le JAR final se place dans le dossier `.minecraft/mods`, avec Fabric Loader et Fabric API compatibles avec Minecraft 26.4.1.
