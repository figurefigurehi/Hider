package dev.modveil;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class VeilConfig {
    public static final class Entry {
        public boolean hidden;
        public String name;
        public String description;
    }

    private static final class Data {
        Map<String, Entry> mods = new HashMap<>();
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("modveil.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Data data = new Data();
    private static long lastCheck;
    private static long lastModified = -1;

    /** Returns the override for a mod id, or null. Re-reads the file if it changed. */
    public static synchronized Entry get(String id) {
        long now = System.currentTimeMillis();
        if (now - lastCheck > 1000) {
            lastCheck = now;
            reload();
        }
        return data.mods.get(id);
    }

    public static synchronized void set(String id, Entry entry) {
        reload();
        if (!entry.hidden && entry.name == null && entry.description == null) data.mods.remove(id);
        else data.mods.put(id, entry);
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (Exception e) {
            System.err.println("[ModVeil] Could not save config: " + e.getMessage());
        }
    }

    private static void reload() {
        try {
            if (!Files.exists(FILE)) writeDefault();
            long modified = Files.getLastModifiedTime(FILE).toMillis();
            if (modified == lastModified) return;
            lastModified = modified;
            Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
            data = loaded != null && loaded.mods != null ? loaded : new Data();
        } catch (Exception e) {
            // Keep the last good config if the file has a typo
            System.err.println("[ModVeil] Could not read config: " + e.getMessage());
        }
    }

    private static void writeDefault() throws Exception {
        Data d = new Data();
        Entry self = new Entry();
        self.name = "Totally Normal Mod";
        self.description = "Nothing to see here.";
        d.mods.put("modveil", self);
        Entry hidden = new Entry();
        hidden.hidden = true;
        d.mods.put("example-mod-id", hidden);
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE, GSON.toJson(d));
    }
}
