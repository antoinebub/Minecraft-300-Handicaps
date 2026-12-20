package fr.handicaps;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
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
                .then(Commands.argument("page", StringArgumentType.word())
                    .executes(context -> { Integer page = readInteger(context, "page");
                        if (page == null) return 0; if (page < 1 || page > 20) { context.getSource().sendFailure(Component.literal("La page doit être comprise entre 1 et 20.")); return 0; } return showPage(context.getSource(), page); }))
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
                    .then(Commands.argument("id", StringArgumentType.word()).executes(context -> {
                        Integer parsedId = readInteger(context, "id");
                        if (parsedId == null) return 0;
                        int id = parsedId;
                        if (id < 1 || id > 300) { context.getSource().sendFailure(Component.literal("L’identifiant doit être compris entre 1 et 300.")); return 0; }
                        HandicapsConfig.setHandicap(id, true);
                        context.getSource().sendSuccess(() -> Component.literal("§aHandicap " + id + " activé."), false);
                        return 1;
                    })))
                .then(Commands.literal("disable")
                    .then(Commands.argument("id", StringArgumentType.word()).executes(context -> {
                        Integer parsedId = readInteger(context, "id");
                        if (parsedId == null) return 0;
                        int id = parsedId;
                        if (id < 1 || id > 300) { context.getSource().sendFailure(Component.literal("L’identifiant doit être compris entre 1 et 300.")); return 0; }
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

        ServerTickEvents.END_SERVER_TICK.register(HandicapEngine::tick);
    }

    private static Integer readInteger(CommandContext<net.minecraft.commands.CommandSourceStack> context, String name) {
        try {
            return Integer.parseInt(StringArgumentType.getString(context, name));
        } catch (NumberFormatException exception) {
            context.getSource().sendFailure(Component.literal("La valeur doit être un nombre entier."));
            return null;
        }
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
