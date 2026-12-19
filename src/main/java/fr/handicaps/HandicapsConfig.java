package fr.handicaps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public final class HandicapsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("handicaps300.json");
    private static boolean enabled = true;
    private static final Set<Integer> activeIds = new HashSet<>();

    private HandicapsConfig() {}

    public static synchronized void load() {
        if (!Files.exists(FILE)) {
            reset();
            return;
        }
        try (Reader reader = Files.newBufferedReader(FILE)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data == null) {
                reset();
                return;
            }
            enabled = data.enabled;
            activeIds.clear();
            if (data.activeIds != null) activeIds.addAll(data.activeIds);
        } catch (Exception exception) {
            HandicapsMod.LOGGER.error("Configuration illisible, retour aux valeurs par défaut.", exception);
            reset();
        }
    }

    public static synchronized void reset() {
        enabled = true;
        activeIds.clear();
        HandicapCatalog.all().forEach(entry -> activeIds.add(entry.id()));
        save();
    }

    public static synchronized void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    public static synchronized boolean isEnabled() {
        return enabled;
    }

    public static synchronized boolean isHandicapActive(int id) {
        return activeIds.contains(id);
    }

    public static synchronized void setHandicap(int id, boolean value) {
        if (value) activeIds.add(id);
        else activeIds.remove(id);
        save();
    }

    public static synchronized String status() {
        long mapped = HandicapCatalog.all().stream().filter(HandicapCatalog.Entry::implemented).count();
        return "§6[300 Handicaps] §fDéfi : " + (enabled ? "§aactivé" : "§7désactivé")
            + " §f| Cochés : " + activeIds.size() + "/300"
            + " §f| Entrées reliées à 9 règles génériques : " + mapped + "/300"
            + " §f| Comportements uniques : en cours"
            + " §f| Effets visuels reliés : 30/30 (superpositions légères)"
            + " §7| Configuration : config/handicaps300.json";
    }

    private static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            ConfigData data = new ConfigData();
            data.enabled = enabled;
            data.activeIds = activeIds.stream().sorted().collect(Collectors.toList());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(data, writer);
            }
        } catch (Exception exception) {
            HandicapsMod.LOGGER.error("Impossible d'enregistrer la configuration.", exception);
        }
    }

    private static final class ConfigData {
        boolean enabled = true;
        java.util.List<Integer> activeIds = new java.util.ArrayList<>();
    }
}
