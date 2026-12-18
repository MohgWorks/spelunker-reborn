package com.mohgworks.spelunker;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import org.slf4j.Logger;

public final class Spelunker {
    public static final String MOD_ID = "spelunker";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final ResourceKey<LootTable> AMETHYST_CLUSTER = ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("blocks/amethyst_cluster"));

    /** Set by the loader once registered. */
    public static Holder<MobEffect> EFFECT;
    public static Holder<Potion> POTION;
    public static Holder<Potion> LONG_POTION;
    public static Item AMETHYST_DUST;

    private Spelunker() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init(Path configDir) {
        SpelunkerConfig.load(configDir.resolve(MOD_ID + ".json"));
    }

    public static MobEffect createEffect() {
        return new SpelunkerEffect();
    }

    public static Potion createPotion(Holder<MobEffect> effect, boolean longer) {
        int seconds = longer ? SpelunkerConfig.get().longPotionDuration : SpelunkerConfig.get().shortPotionDuration;
        return new Potion(MOD_ID, new MobEffectInstance(effect, seconds * 20));
    }

    /** Extra loot pool for a vanilla loot table, or empty if the table is not one we touch. */
    public static Optional<LootPool> extraPool(ResourceKey<LootTable> table, HolderGetter.Provider registries) {
        SpelunkerConfig config = SpelunkerConfig.get();
        String json = null;
        if (table.equals(AMETHYST_CLUSTER) && config.amethystDustChance > 0) {
            json = String.format(Locale.ROOT, """
                    {"rolls":1,"entries":[{"type":"minecraft:item","name":"spelunker:amethyst_dust"}],
                     "condition":{"type":"minecraft:all_of","terms":[
                       {"type":"minecraft:inverted","term":"minecraft:tool/can_silk_touch"},
                       {"type":"minecraft:random_chance","chance":%s}]}}""",
                    config.amethystDustChance / 100.0);
        } else {
            for (SpelunkerConfig.LootEntry entry : config.lootTables) {
                if (!table.identifier().toString().equals(entry.table)) continue;
                int empty = Math.max(0, 100 - entry.shortPotionWeight - entry.longPotionWeight);
                json = String.format(Locale.ROOT, """
                        {"rolls":{"type":"minecraft:uniform","min":%d,"max":%d},"entries":[
                          {"type":"minecraft:item","name":"minecraft:potion","weight":%d,"modifier":[{"type":"minecraft:set_potion","id":"spelunker:spelunker"}]},
                          {"type":"minecraft:item","name":"minecraft:potion","weight":%d,"modifier":[{"type":"minecraft:set_potion","id":"spelunker:long_spelunker"}]},
                          {"type":"minecraft:empty","weight":%d}]}""",
                        entry.minRolls, Math.max(entry.minRolls, entry.maxRolls),
                        Math.max(0, entry.shortPotionWeight), Math.max(0, entry.longPotionWeight), Math.max(1, empty));
                break;
            }
        }
        if (json == null) return Optional.empty();
        JsonElement element = JsonParser.parseString(json);
        return LootPool.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), element)
                .resultOrPartial(error -> LOGGER.error("[Spelunker] Could not build the loot pool for {}: {}", table.identifier(), error));
    }

    private static final class SpelunkerEffect extends MobEffect {
        SpelunkerEffect() {
            super(MobEffectCategory.BENEFICIAL, 0xFFE32E);
        }
    }
}
