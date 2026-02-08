package com.customcommands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List; // Added this import
import java.util.Map;

public class CommandMapper {
    // Key: Alias | Value: [0] = Real Command, [1] = Category
    public static Map<String, String[]> aliases = new HashMap<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("custom_commands.json").toFile();

    public static void addAlias(String alias, String realCommand, String category) {
        String cleanAlias = alias.startsWith("/") ? alias.substring(1) : alias;
        String cleanReal = realCommand.startsWith("/") ? realCommand.substring(1) : realCommand;
        String cleanCat = (category == null || category.trim().isEmpty()) ? "General" : category.trim();

        if (!cleanAlias.isEmpty() && !cleanReal.isEmpty()) {
            aliases.put(cleanAlias, new String[]{cleanReal, cleanCat});
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(aliases, writer);
        } catch (IOException e) {
            System.err.println("Custom Commands: Failed to save config: " + e.getMessage());
        }
    }

    public static void load() {
        if (!CONFIG_FILE.exists()) return;
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            // We load it as a generic Map first to check the format
            Map<String, Object> loadedRaw = GSON.fromJson(reader, new TypeToken<HashMap<String, Object>>(){}.getType());

            if (loadedRaw != null) {
                aliases.clear();
                for (Map.Entry<String, Object> entry : loadedRaw.entrySet()) {
                    Object value = entry.getValue();

                    if (value instanceof List) {
                        // New format: ["command", "category"]
                        List<?> list = (List<?>) value;
                        if (list.size() >= 2) {
                            aliases.put(entry.getKey(), new String[]{
                                    list.get(0).toString(),
                                    list.get(1).toString()
                            });
                        }
                    } else if (value != null) {
                        // Old format: "command" -> convert to ["command", "General"]
                        aliases.put(entry.getKey(), new String[]{
                                value.toString(),
                                "General"
                        });
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Custom Commands: Could not load config, resetting file: " + e.getMessage());
            aliases = new HashMap<>();
        }
    }
}