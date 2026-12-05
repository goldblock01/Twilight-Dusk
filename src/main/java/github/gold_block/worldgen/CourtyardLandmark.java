package github.gold_block.worldgen;

import net.minecraft.core.BlockPos;
import twilightforest.util.LegacyLandmarkPlacements;

import java.util.Random;

public final class CourtyardLandmark {

    public static final int HALF_SPAN = 34;
    public static final int TERRAIN_SIZE = 3;
    public static final int CHUNK_SPACING = 128;

    private CourtyardLandmark() {
    }

    public static boolean replaceNaga(int chunkX, int chunkZ, long seed) {
        return new Random(seed + chunkX * 25117L + chunkZ * 151121L).nextInt(5) == 0;
    }

    public static BlockPos nearestCenter(int chunkX, int chunkZ) {
        return LegacyLandmarkPlacements.getNearestCenterXZ(chunkX, chunkZ);
    }

    public static boolean isNearCenter(int chunkX, int chunkZ, BlockPos center) {
        int dx = center.getX() - (chunkX << 4);
        int dz = center.getZ() - (chunkZ << 4);
        return Math.abs(dx) <= 72 && Math.abs(dz) <= 72;
    }
}
