package fr.handicaps;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HandicapsMod implements ModInitializer {
    public static final String MOD_ID = "handicaps300";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static long tickCounter = 0L;

    @Override
    public void onInitialize() {
        LOGGER.info("300 Handicaps chargé !");
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("handicaps")
                .executes(context -> {
                    context.getSource().sendSuccess(
                        () -> Component.literal("§6[300 Handicaps] §fLe défi est actif !"),
                        false
                    );
                    context.getSource().sendSuccess(
                        () -> Component.literal("§eVersion de départ : §f0.1.0 — §eHandicaps prévus : §f300"),
                        false
                    );
                    context.getSource().sendSuccess(
                        () -> Component.literal("§7Pas de commandes inversées ni d'écran retourné."),
                        false
                    );
                    return 1;
                })
            )
        );

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 200L != 0L) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 240, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 240, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 240, 0, true, false));
            }
        });
    }
}
