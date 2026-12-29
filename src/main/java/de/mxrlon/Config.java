package de.mxrlon;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Config {
    public static class Data {
        public Map<String, Float> dropped = new HashMap<>();
        public Map<String, Float> mainHand = new HashMap<>();
        public Map<String, Float> offHand = new HashMap<>();
        public Set<String> protectedItems = new HashSet<>();
        public Set<String> protectedGroups = new HashSet<>();
        public boolean protectAll = false;
        public boolean enabled = true;
        public boolean fast = true, fastShadows = true, fastSides = false, fast3d = true;
        public boolean invsee = true, effects = true;
        public Set<String> maceEffects = new HashSet<>(Set.of("Schockwelle"));
        public int theme = 0;
    }

    public static final List<String> GROUPS = List.of("sword", "pickaxe", "axe", "shovel", "hoe",
            "helmet", "chestplate", "leggings", "boots", "shulker_box");

    public static Data data = new Data();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Logger LOG = LoggerFactory.getLogger("7mxrlon");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("7mxrlon.json");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
            if (loaded != null) data = loaded;
        } catch (Exception e) {
            LOG.error("Config defekt, Sicherung wird angelegt", e);
            try {
                Files.copy(FILE, FILE.resolveSibling("7mxrlon.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception backup) {
                LOG.error("Sicherung fehlgeschlagen", backup);
            }
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (Exception e) {
            LOG.error("Config konnte nicht gespeichert werden", e);
        }
    }

    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static float scale(Map<String, Float> map, ItemStack stack) {
        if (!data.enabled || map.isEmpty() || stack.isEmpty()) return 1f;
        Float value = map.get(id(stack));
        return value == null ? 1f : Math.clamp(value, 0.1f, 5f);
    }

    public static boolean isProtected(ItemStack stack) {
        if (!data.enabled || stack.isEmpty()) return false;
        if (data.protectAll) return true;
        String id = id(stack);
        if (data.protectedItems.contains(id)) return true;
        for (String group : data.protectedGroups) {
            if (id.endsWith("_" + group) || id.endsWith(":" + group)) return true;
        }
        return false;
    }
}
