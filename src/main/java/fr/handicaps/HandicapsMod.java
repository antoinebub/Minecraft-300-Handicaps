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
        HandicapsConfig.load();
        LOGGER.info("300 Handicaps chargé : {} entrées dans le catalogue.", HandicapCatalog.all().size());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("handicaps")
                .executes(context -> showPage(context.getSource(), 1))
                .then(Commands.argument("page", IntegerArgumentType.integer(1, 20))
                    .executes(context -> showPage(context.getSource(), IntegerArgumentType.getInteger(context, "page"))))
                .then(Commands.literal("status").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(HandicapsConfig.status()), false);
                    return 1;
                }))
                .then(Commands.literal("on").executes(context -> {
                    HandicapsConfig.setEnabled(true);
                    context.getSource().sendSuccess(() -> Component.literal("§aDéfi activé. Les handicaps implémentés sont appliqués."), true);
                    return 1;
                }))
                .then(Commands.literal("off").executes(context -> {
                    HandicapsConfig.setEnabled(false);
                    context.getSource().sendSuccess(() -> Component.literal("§eDéfi désactivé."), true);
                    return 1;
                }))
                .then(Commands.literal("reset").executes(context -> {
                    HandicapsConfig.reset();
                    context.getSource().sendSuccess(() -> Component.literal("§aRéglages réinitialisés : tous les handicaps du catalogue sont cochés."), true);
                    return 1;
                }))
                .then(Commands.literal("enable")
                    .then(Commands.argument("id", IntegerArgumentType.integer(1, 300)).executes(context -> {
                        int id = IntegerArgumentType.getInteger(context, "id");
                        HandicapsConfig.setHandicap(id, true);
                        context.getSource().sendSuccess(() -> Component.literal("§aHandicap " + id + " activé."), false);
                        return 1;
                    })))
                .then(Commands.literal("disable")
                    .then(Commands.argument("id", IntegerArgumentType.integer(1, 300)).executes(context -> {
                        int id = IntegerArgumentType.getInteger(context, "id");
                        HandicapsConfig.setHandicap(id, false);
                        context.getSource().sendSuccess(() -> Component.literal("§eHandicap " + id + " désactivé."), false);
                        return 1;
                    })))
                .then(Commands.literal("reload").executes(context -> {
                    HandicapsConfig.load();
                    context.getSource().sendSuccess(() -> Component.literal("§aConfiguration rechargée depuis le disque."), false);
                    return 1;
                }))
            )
        );

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 20L != 0L || !HandicapsConfig.isEnabled()) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (HandicapsConfig.isHandicapActive(1)) {
                    player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0, true, false));
                }
                if (HandicapsConfig.isHandicapActive(91)) {
                    player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 40, 0, true, false));
                }
                if (HandicapsConfig.isHandicapActive(93)) {
                    player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 40, 0, true, false));
                }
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
            String state = HandicapsConfig.isHandicapActive(entry.id()) ? "§a[ON]" : "§7[OFF]";
            source.sendSuccess(() -> Component.literal(state + " §e" + entry.id() + ". §b[" + entry.category() + "] §f" + entry.name()), false);
        }
        source.sendSuccess(() -> Component.literal("§7/handicaps " + Math.min(safePage + 1, totalPages)
            + " | /handicaps status | /handicaps on | /handicaps off"), false);
        return end - start;
    }
}
