package com.mohgworks.spelunker.mixin;

import com.mohgworks.spelunker.client.OreHighlighter;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    /** Add the ore outlines right before this frame's gizmos are handed to the renderer. */
    @Inject(method = "extract", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;extractGizmos()V"))
    private void spelunker$outlines(DeltaTracker deltaTracker, Camera camera, float partialTicks, CallbackInfo ci) {
        try {
            OreHighlighter.emitGizmos(camera.position());
        } catch (RuntimeException e) {
            // Never take the frame down for an outline.
        }
    }
}
