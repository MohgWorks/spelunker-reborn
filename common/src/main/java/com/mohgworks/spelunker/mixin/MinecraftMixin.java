package com.mohgworks.spelunker.mixin;

import com.mohgworks.spelunker.client.OreHighlighter;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void spelunker$tick(CallbackInfo ci) {
        OreHighlighter.tick((Minecraft) (Object) this);
    }
}
