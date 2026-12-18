package com.mohgworks.spelunker.fabric;

import com.mohgworks.spelunker.Spelunker;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class SpelunkerFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Spelunker.init(FabricLoader.getInstance().getConfigDir());

        Spelunker.EFFECT = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Spelunker.id("spelunker"), Spelunker.createEffect());
        Spelunker.POTION = Registry.registerForHolder(BuiltInRegistries.POTION, Spelunker.id("spelunker"), Spelunker.createPotion(Spelunker.EFFECT, false));
        Spelunker.LONG_POTION = Registry.registerForHolder(BuiltInRegistries.POTION, Spelunker.id("long_spelunker"), Spelunker.createPotion(Spelunker.EFFECT, true));
        ResourceKey<Item> dustKey = ResourceKey.create(Registries.ITEM, Spelunker.id("amethyst_dust"));
        Spelunker.AMETHYST_DUST = Registry.register(BuiltInRegistries.ITEM, dustKey, new Item(new Item.Properties().setId(dustKey)));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> output.accept(Spelunker.AMETHYST_DUST));
        LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
            if (source.isBuiltin()) {
                Spelunker.extraPool(key, registries).ifPresent(builder::pool);
            }
        });
    }
}
