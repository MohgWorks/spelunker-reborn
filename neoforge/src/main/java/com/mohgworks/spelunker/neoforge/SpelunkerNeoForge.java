package com.mohgworks.spelunker.neoforge;

import com.mohgworks.spelunker.Spelunker;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Spelunker.MOD_ID)
public class SpelunkerNeoForge {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, Spelunker.MOD_ID);
    private static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, Spelunker.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Spelunker.MOD_ID);

    public SpelunkerNeoForge(IEventBus modBus) {
        Spelunker.init(FMLPaths.CONFIGDIR.get());
        DeferredHolder<MobEffect, MobEffect> effect = EFFECTS.register("spelunker", Spelunker::createEffect);
        Spelunker.EFFECT = effect;
        Spelunker.POTION = POTIONS.register("spelunker", () -> Spelunker.createPotion(effect, false));
        Spelunker.LONG_POTION = POTIONS.register("long_spelunker", () -> Spelunker.createPotion(effect, true));
        DeferredItem<Item> dust = ITEMS.registerSimpleItem("amethyst_dust");
        EFFECTS.register(modBus);
        POTIONS.register(modBus);
        ITEMS.register(modBus);

        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) {
                event.accept(dust.get());
            }
        });
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> Spelunker.AMETHYST_DUST = dust.get());
        NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) ->
                Spelunker.extraPool(event.getKey(), event.getRegistries()).ifPresent(pool -> event.getTable().addPool(pool)));
    }
}
