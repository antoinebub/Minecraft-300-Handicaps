package fr.handicaps;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class HandicapsMod implements ModInitializer {
    public static final String MOD_ID = "handicaps300";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static long tickCounter = 0L;
    private static final int PAGE_SIZE = 15;

    @Override
    public void onInitialize() {
        LOGGER.info("300 Handicaps chargé : {} entrées dans le catalogue.", HandicapCatalog.all().size());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("handicaps")
                .executes(context -> showPage(context.getSource(), 1))
                .then(Commands.argument("page", IntegerArgumentType.integer(1, 20))
                    .executes(context -> showPage(context.getSource(), IntegerArgumentType.getInteger(context, "page"))))
                .then(Commands.literal("status")
                    .executes(context -> {
                        context.getSource().sendSuccess(
                            () -> Component.literal("§6[300 Handicaps] §fCatalogue : " + HandicapCatalog.all().size()
                                + " entrées. §eEffets de base : ralentissement léger, minage ralenti et faim accrue."),
                            false
                        );
                        return 1;
                    }))
            )
        );

        // Effets de départ renouvelés : pénalisants mais les commandes et déplacements restent utilisables.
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

    private static int showPage(net.minecraft.commands.CommandSourceStack source, int page) {
        List<HandicapCatalog.Entry> entries = HandicapCatalog.all();
        int totalPages = Math.max(1, (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int safePage = Math.min(page, totalPages);
        source.sendSuccess(() -> Component.literal("§6§l300 HANDICAPS §7— Page " + safePage + "/" + totalPages
            + " (" + entries.size() + " entrées)"), false);
        int start = (safePage - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, entries.size());
        for (int i = start; i < end; i++) {
            HandicapCatalog.Entry entry = entries.get(i);
            source.sendSuccess(() -> Component.literal("§e" + entry.id() + ". §b[" + entry.category() + "] §f" + entry.name()), false);
        }
        source.sendSuccess(() -> Component.literal("§7Tape /handicaps " + Math.min(safePage + 1, totalPages)
            + " pour la page suivante. /handicaps status pour l'état du défi."), false);
        return end - start;
    }
}
