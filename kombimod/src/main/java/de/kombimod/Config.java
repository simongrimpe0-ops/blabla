package de.kombimod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    public static class Box { public float x, y, scale = 1f; }
    public static class Loot { public int mode; public float scale = 1f; }

    public boolean glow = true, totemEdit = true, hands = true, oldHit = false, loot = true;
    public boolean glowSelf = false, glowOnlyList = false;
    public float hue = 0.55f, sat = 1f, bright = 0.8f, range = 72f;
    public Map<String, Integer> names = new LinkedHashMap<>();
    public Box totem = new Box(), mainHand = new Box(), offHand = new Box();
    public Loot lootAll = new Loot();
    public Map<String, Loot> lootItems = new LinkedHashMap<>();
    public float menuHue = 0.75f;
    public int pattern = 0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("kombimod.json");
    public static Config get = load();

    private static Config load() {
        try {
            Config c = GSON.fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) { }
        return new Config();
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(get)); } catch (Exception e) { e.printStackTrace(); }
    }
}
