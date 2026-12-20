# Minecraft — 300 Handicaps

Mod Fabric pour **Minecraft Java 26.4.1**.

## Fonctionnalités

- Catalogue de 300 handicaps répartis en 10 catégories.
- `/handicaps` et `/handicaps <page>` : 15 entrées par page.
- `/handicaps status`, `on`, `off`, `enable <id>`, `disable <id>`, `reset` et `reload`.
- Configuration persistante dans `config/handicaps300.json`.
- Moteur serveur appelé à chaque tick (20 fois par seconde en conditions normales), avec règles par familles d'identifiants.

## État honnête de l'implémentation

**116 handicaps serveur** disposent maintenant d'une règle de jeu explicite : ralentissements conditionnels, sauts réduits, sprint intermittent, pénalités dans l'eau, la neige, le sable, le gravier, la boue, sur la glace et les escaliers, règles liées à la nuit, à la pluie, au Nether et à l'End, ainsi que plusieurs coûts d'endurance et de faim. Les règles supplémentaires couvrent désormais les traversées aquatiques, les zones sombres, les grottes, les terrains sableux ou boueux, les hauteurs et la gestion des provisions. Les handicaps d'inventaire pénalisent la gestion des menus et les inventaires chargés ; plusieurs conditions de construction ajoutent un coût d'endurance sous la pluie, dans l'obscurité, en bateau, sur la glace ou sous terre. Les règles sont vérifiées individuellement et restent configurables par identifiant.

Les **30 handicaps visuels (241–270)** sont raccordés à un rendu côté client : voiles de couleur discrets, pulsations légères, vignettage périphérique et bandes chromatiques. Les effets restent volontairement faibles pour ne pas masquer le centre de l'écran.

**État réel : 146/300 entrées ont un code associé (116 serveur + 30 visuels).** Les 154 autres entrées sont encore à programmer. Les effets visuels sont des approximations par superposition, pas un vrai flou optique ni un post-traitement de shader. Certaines entrées visuelles partagent une même technique de rendu.

Le défi doit rester jouable : pas de commandes inversées, d'écran retourné, de perte définitive d'objets ni de blocage permanent des actions essentielles.

## Compilation et installation

GitHub Actions compile le projet à chaque push. Après un build réussi, le JAR apparaît dans les artefacts du workflow. Place-le dans `.minecraft/mods` avec Fabric Loader et Fabric API compatibles avec Minecraft 26.4.1.
