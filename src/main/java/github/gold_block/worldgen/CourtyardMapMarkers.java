package github.gold_block.worldgen;

import github.gold_block.TwilightDusk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;
import twilightforest.TFMagicMapData;
import twilightforest.init.TFLandmark;
import twilightforest.util.LegacyLandmarkPlacements;

public final class CourtyardMapMarkers {

    public static final int FEATURE_ID = 20;

    private static final int BLOCKS_PER_PIXEL = 16;
    private static final int SCAN_RADIUS = 1024;
    private static final int SCAN_INTERVAL = 40;

    private CourtyardMapMarkers() {
    }

    public static void addMarkers(ServerLevel level, TFMagicMapData data) {
        if (level.getGameTime() % SCAN_INTERVAL != 0L) return;

        Registry<Structure> structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Structure courtyard = structures.get(TwilightDusk.prefix("wildmancer_courtyard"));
        if (courtyard == null) return;

        int minCX = Math.floorDiv((data.centerX - SCAN_RADIUS) >> 4, 16) * 16;
        int minCZ = Math.floorDiv((data.centerZ - SCAN_RADIUS) >> 4, 16) * 16;
        int maxCX = (data.centerX + SCAN_RADIUS) >> 4;
        int maxCZ = (data.centerZ + SCAN_RADIUS) >> 4;

        for (int cx = minCX; cx <= maxCX; cx += 16) {
            for (int cz = minCZ; cz <= maxCZ; cz += 16) {
                if (LegacyLandmarkPlacements.pickLandmarkForChunk(cx, cz, level) != TFLandmark.QUEST_ISLAND) continue;
                if (level.getChunkSource().getChunkNow(cx, cz) == null) continue;

                BlockPos center = CourtyardLandmark.nearestCenter(cx, cz);
                if (!LegacyLandmarkPlacements.blockIsInLandmarkCenter(center.getX(), center.getZ())) continue;
                if (!courtyard.biomes().contains(level.getBiome(center))) continue;

                byte mapX = (byte) ((center.getX() - data.centerX) / (float) BLOCKS_PER_PIXEL * 2.0F);
                byte mapZ = (byte) ((center.getZ() - data.centerZ) / (float) BLOCKS_PER_PIXEL * 2.0F);
                data.tfDecorations.add(new TFMagicMapData.TFMapDecoration(FEATURE_ID, mapX, mapZ, (byte) 8));
            }
        }
    }
}
