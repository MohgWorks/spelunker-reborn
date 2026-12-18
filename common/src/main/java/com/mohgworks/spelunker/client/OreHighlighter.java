package com.mohgworks.spelunker.client;

import com.mohgworks.spelunker.Spelunker;
import com.mohgworks.spelunker.SpelunkerConfig;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Client side of the Spelunker effect: finds configured ores near the player and outlines
 * them through walls with always-on-top gizmo cuboids.
 */
public final class OreHighlighter {
    private record Style(int argb, int radius, boolean transition) {}
    private record Ore(BlockPos pos, Style style) {}

    private static final int RESCAN_TICKS = 10;
    private static @Nullable ClientLevel styleLevel;
    private static Map<Block, Style> styles = Map.of();
    private static int maxRadius = 16;
    private static List<Ore> ores = List.of();
    private static int ticks;

    private OreHighlighter() {}

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || Spelunker.EFFECT == null || !mc.player.hasEffect(Spelunker.EFFECT)) {
            ores = List.of();
            ticks = 0;
            return;
        }
        if (styleLevel != mc.level) {
            buildStyles(mc.level);
            styleLevel = mc.level;
        }
        if (ticks++ % RESCAN_TICKS == 0) {
            ores = scan(mc.level, mc.player.blockPosition());
        }
    }

    private static void buildStyles(ClientLevel level) {
        Map<Block, Style> map = new IdentityHashMap<>();
        int max = 1;
        HolderLookup.RegistryLookup<Block> blocks = level.registryAccess().lookupOrThrow(Registries.BLOCK);
        for (SpelunkerConfig.OreEntry entry : SpelunkerConfig.get().ores) {
            if (entry == null || entry.blocks == null) continue;
            int rgb = TextColor.parseColor(entry.color == null ? "white" : entry.color).result().map(TextColor::getValue).orElse(0xFFFFFF);
            int radius = Math.max(1, Math.min(48, entry.radius));
            Style style = new Style(0xFF000000 | rgb, radius, entry.transition);
            for (String id : entry.blocks) {
                if (id.startsWith("#")) {
                    Identifier tag = Identifier.tryParse(id.substring(1));
                    if (tag == null) continue;
                    blocks.get(TagKey.create(Registries.BLOCK, tag)).ifPresent(set -> set.forEach(h -> map.put(h.value(), style)));
                } else {
                    Identifier blockId = Identifier.tryParse(id);
                    if (blockId == null) continue;
                    blocks.get(ResourceKey.create(Registries.BLOCK, blockId)).map(Holder::value).ifPresent(b -> map.put(b, style));
                }
            }
            max = Math.max(max, radius);
        }
        styles = map;
        maxRadius = max;
    }

    private static List<Ore> scan(ClientLevel level, BlockPos center) {
        if (styles.isEmpty()) return List.of();
        List<Ore> found = new ArrayList<>();
        int r = maxRadius;
        long r2 = (long) (r + 1) * (r + 1);
        int minSx = SectionPos.blockToSectionCoord(center.getX() - r);
        int maxSx = SectionPos.blockToSectionCoord(center.getX() + r);
        int minSy = Math.max(level.getMinSectionY(), SectionPos.blockToSectionCoord(center.getY() - r));
        int maxSy = Math.min(level.getMaxSectionY(), SectionPos.blockToSectionCoord(center.getY() + r));
        int minSz = SectionPos.blockToSectionCoord(center.getZ() - r);
        int maxSz = SectionPos.blockToSectionCoord(center.getZ() + r);
        for (int sx = minSx; sx <= maxSx; sx++) {
            for (int sz = minSz; sz <= maxSz; sz++) {
                if (!level.getChunkSource().hasChunk(sx, sz)) continue;
                LevelChunk chunk = level.getChunk(sx, sz);
                for (int sy = minSy; sy <= maxSy; sy++) {
                    LevelChunkSection section = chunk.getSection(level.getSectionIndexFromSectionY(sy));
                    if (section.hasOnlyAir() || !section.maybeHas(state -> styles.containsKey(state.getBlock()))) continue;
                    int bx = SectionPos.sectionToBlockCoord(sx);
                    int by = SectionPos.sectionToBlockCoord(sy);
                    int bz = SectionPos.sectionToBlockCoord(sz);
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            for (int x = 0; x < 16; x++) {
                                BlockState state = section.getBlockState(x, y, z);
                                Style style = styles.get(state.getBlock());
                                if (style == null) continue;
                                long dx = bx + x - center.getX();
                                long dy = by + y - center.getY();
                                long dz = bz + z - center.getZ();
                                if (dx * dx + dy * dy + dz * dz <= r2) {
                                    found.add(new Ore(new BlockPos(bx + x, by + y, bz + z), style));
                                }
                            }
                        }
                    }
                }
            }
        }
        return found;
    }

    /** Called while the level is extracted for rendering, inside the per-frame gizmo collection. */
    public static void emitGizmos(Vec3 camera) {
        if (ores.isEmpty()) return;
        boolean globalTransition = SpelunkerConfig.get().blockTransition;
        float width = SpelunkerConfig.get().lineWidth;
        for (Ore ore : ores) {
            Style style = ore.style();
            double cx = ore.pos().getX() + 0.5;
            double cy = ore.pos().getY() + 0.5;
            double cz = ore.pos().getZ() + 0.5;
            double dist = Math.sqrt(camera.distanceToSqr(cx, cy, cz));
            if (dist > style.radius()) continue;
            float scale = 1F;
            if (globalTransition && style.transition()) {
                float t = (float) (1 - dist / style.radius());
                scale = (float) Math.sqrt(1 - Math.pow(Math.min(1F, t) - 1, 2)); // ease out circ
                if (scale < 0.05F) continue;
            }
            double half = 0.5 * scale;
            AABB box = new AABB(cx - half, cy - half, cz - half, cx + half, cy + half, cz + half);
            Gizmos.cuboid(box, GizmoStyle.stroke(style.argb(), width)).setAlwaysOnTop();
        }
    }
}
