package fr.handicaps;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class HandicapCatalog {
    public record Entry(int id, String category, String name, boolean implemented) {}
    private static final List<Entry> ENTRIES = loadEntries();

    private HandicapCatalog() {}

    public static List<Entry> all() {
        return ENTRIES;
    }

    private static List<Entry> loadEntries() {
        List<Entry> result = new ArrayList<>();
        try (InputStream stream = HandicapCatalog.class.getResourceAsStream("/data/handicaps300/handicaps.json")) {
            if (stream == null) {
                HandicapsMod.LOGGER.error("Catalogue des handicaps introuvable.");
                return List.of();
            }
            JsonArray array = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement element : array) {
                JsonObject item = element.getAsJsonObject();
                result.add(new Entry(
                    item.get("id").getAsInt(),
                    item.get("category").getAsString(),
                    item.get("name").getAsString(),
                    item.has("implemented") && item.get("implemented").getAsBoolean()
                ));
            }
        } catch (Exception exception) {
            HandicapsMod.LOGGER.error("Impossible de charger le catalogue des handicaps.", exception);
        }
        return List.copyOf(result);
    }
}
