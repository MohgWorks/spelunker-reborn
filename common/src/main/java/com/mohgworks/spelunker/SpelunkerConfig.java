package com.mohgworks.spelunker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** JSON config in config/spelunker.json. */
public final class SpelunkerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static SpelunkerConfig instance = new SpelunkerConfig();

    /** Shrink outlines smoothly as ores get further away. */
    public boolean blockTransition = true;
    /** Seconds. */
    public int shortPotionDuration = 45;
    public int longPotionDuration = 90;
    /** Percent chance that an amethyst cluster drops amethyst dust (not with Silk Touch). */
    public int amethystDustChance = 10;
    /** Outline line width. */
    public float lineWidth = 2.5F;
    public List<LootEntry> lootTables = new ArrayList<>(List.of(new LootEntry("minecraft:chests/abandoned_mineshaft", 1, 1, 10, 25)));
    public List<OreEntry> ores = new ArrayList<>(List.of(
            new OreEntry(List.of("minecraft:coal_ore", "minecraft:deepslate_coal_ore"), "#505050", 16),
            new OreEntry(List.of("minecraft:iron_ore", "minecraft:deepslate_iron_ore"), "#FFD1BD", 8),
            new OreEntry(List.of("minecraft:copper_ore", "minecraft:deepslate_copper_ore"), "#EB5E34", 12),
            new OreEntry(List.of("minecraft:gold_ore", "minecraft:deepslate_gold_ore", "minecraft:nether_gold_ore"), "#FFF52E", 8),
            new OreEntry(List.of("minecraft:diamond_ore", "minecraft:deepslate_diamond_ore"), "#2EE0FF", 5),
            new OreEntry(List.of("minecraft:emerald_ore", "minecraft:deepslate_emerald_ore"), "#2EFF35", 7),
            new OreEntry(List.of("minecraft:lapis_ore", "minecraft:deepslate_lapis_ore"), "#312EFF", 8),
            new OreEntry(List.of("minecraft:redstone_ore", "minecraft:deepslate_redstone_ore"), "#FF2E2E", 8),
            new OreEntry(List.of("minecraft:nether_quartz_ore"), "#FFFFFF", 14),
            new OreEntry(List.of("minecraft:ancient_debris"), "#A0522D", 5)
    ));

    public static final class LootEntry {
        public String table;
        public int minRolls;
        public int maxRolls;
        public int shortPotionWeight;
        public int longPotionWeight;

        public LootEntry(String table, int minRolls, int maxRolls, int shortPotionWeight, int longPotionWeight) {
            this.table = table;
            this.minRolls = minRolls;
            this.maxRolls = maxRolls;
            this.shortPotionWeight = shortPotionWeight;
            this.longPotionWeight = longPotionWeight;
        }
    }

    public static final class OreEntry {
        /** Block ids, or block tags starting with #. */
        public List<String> blocks;
        public String color;
        /** How many blocks away the outline shows. */
        public int radius;
        public boolean transition = true;

        public OreEntry(List<String> blocks, String color, int radius) {
            this.blocks = blocks;
            this.color = color;
            this.radius = radius;
        }
    }

    public static SpelunkerConfig get() {
        return instance;
    }

    public static void load(Path file) {
        try {
            if (Files.isRegularFile(file)) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    SpelunkerConfig loaded = GSON.fromJson(reader, SpelunkerConfig.class);
                    if (loaded != null) instance = loaded;
                }
            }
            if (instance.ores == null) instance.ores = new ArrayList<>();
            if (instance.lootTables == null) instance.lootTables = new ArrayList<>();
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(instance, writer);
            }
        } catch (Exception e) {
            Spelunker.LOGGER.error("[Spelunker] Could not read or write {}, using defaults", file, e);
        }
    }
}
