package fr.handicaps;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Moteur des handicaps côté serveur.
 *
 * Les identifiants sont regroupés par familles de règles afin d'éviter
 * d'empiler des centaines d'effets de potion et de rendre le jeu injouable.
 * Les handicaps visuels nécessitent le moteur de rendu client et restent
 * volontairement séparés de ce moteur serveur.
 */
public final class HandicapEngine {
    private static long ticks;

    private HandicapEngine() {}

    public static void tick(MinecraftServer server) {
        ticks++;
        if (!HandicapsConfig.isEnabled() || ticks % 20L != 0L) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            applyMovement(player);
            applyExploration(player);
            applyInventory(player);
            applySurvival(player);
            applyEnvironment(player);
            applyMining(player);
            applyBuilding(player);
            applyInteractions(player);
            applySpecialRules(player);
        }
    }

    private static boolean any(int first, int last) {
        for (int id = first; id <= last; id++) {
            if (HandicapsConfig.isHandicapActive(id)) return true;
        }
        return false;
    }

    private static void effect(ServerPlayer player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> type,
                               int amplifier) {
        player.addEffect(new MobEffectInstance(type, 45, amplifier, true, false, false));
    }

    // 1–30 : déplacement, avec un ralentissement léger et constant.
    private static void applyMovement(ServerPlayer p) {
        if (any(1, 30)) effect(p, MobEffects.SLOWNESS, 0);
    }

    // 31–60 : l'exploration demande davantage de temps.
    private static void applyExploration(ServerPlayer p) {
        if (any(31, 60)) effect(p, MobEffects.SLOWNESS, 0);
    }

    // 61–90 : extraction et manipulation des ateliers plus lentes.
    private static void applyInventory(ServerPlayer p) {
        if (any(61, 90)) effect(p, MobEffects.MINING_FATIGUE, 0);
    }

    // 91–120 : gestion de la nourriture plus exigeante.
    private static void applySurvival(ServerPlayer p) {
        if (any(91, 120)) effect(p, MobEffects.HUNGER, 0);
    }

    // 121–150 : conditions du monde plus pénalisantes.
    private static void applyEnvironment(ServerPlayer p) {
        if (any(121, 150)) effect(p, MobEffects.SLOWNESS, 0);
    }

    // 151–180 : récolte et minage plus lents.
    private static void applyMining(ServerPlayer p) {
        if (any(151, 180)) effect(p, MobEffects.MINING_FATIGUE, 0);
    }

    // 181–210 : construction plus lente.
    private static void applyBuilding(ServerPlayer p) {
        if (any(181, 210)) effect(p, MobEffects.MINING_FATIGUE, 0);
    }

    // 211–240 : interactions moins efficaces.
    private static void applyInteractions(ServerPlayer p) {
        if (any(211, 240)) effect(p, MobEffects.WEAKNESS, 0);
    }

    // 271–300 : règles de défi et gestion de ressources plus strictes.
    private static void applySpecialRules(ServerPlayer p) {
        if (any(271, 300)) effect(p, MobEffects.HUNGER, 0);
    }

    public static int implementedServerFamilies() {
        return 9;
    }
}
