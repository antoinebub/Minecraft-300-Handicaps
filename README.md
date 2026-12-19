# Minecraft — 300 Handicaps

Mod Fabric pour **Minecraft Java 26.4.1**.

## Fonctionnalités présentes

- Catalogue de **300 handicaps** répartis en 10 catégories.
- Commande `/handicaps` et `/handicaps <page>` : affichage de 15 entrées par page.
- `/handicaps status` : état global, nombre de handicaps cochés et nombre d'effets réellement implémentés.
- `/handicaps on` et `/handicaps off` : activer ou suspendre le défi.
- `/handicaps enable <id>` et `/handicaps disable <id>` : cocher/décocher une entrée.
- `/handicaps reset` : réinitialiser les réglages.
- `/handicaps reload` : relire la configuration enregistrée.
- Configuration persistante dans `config/handicaps300.json`, conservée entre les sessions.
- Workflow GitHub Actions pour compiler automatiquement le projet.

## État réel de l'implémentation

Les **300 entrées sont présentes dans le catalogue**. Le moteur applique actuellement trois effets de jeu reliés aux entrées 1, 91 et 93 : déplacement ralenti, faim accrue et récupération/minage pénalisés. Les autres entrées sont répertoriées et peuvent être cochées ou décochées, mais leurs effets spécifiques ne sont pas encore codés. Le champ `implemented` dans le catalogue et la commande `/handicaps status` permettent de distinguer clairement ce qui fonctionne déjà de ce qui reste à développer.

Les effets visuels côté client et les règles plus spécialisées sont encore à réaliser. Le mod doit rester jouable : pas de commandes inversées, d'écran retourné, de perte définitive d'objets ni de blocage permanent des actions essentielles.

## Compilation et installation

Le workflow GitHub Actions construit le mod à chaque push. Après un build réussi, le JAR est disponible dans l'onglet **Actions**, dans les artefacts du workflow.

Le JAR se place dans le dossier `.minecraft/mods`, avec Fabric Loader et Fabric API compatibles avec Minecraft 26.4.1.
