package github.gold_block.world.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class LichTowerYard {

    private static final BlockState WROUGHT_IRON_FENCE = wroughtIronFence();

    private static BlockState wroughtIronFence() {
        net.minecraft.world.level.block.Block block = ForgeRegistries.BLOCKS
                .getValue(new ResourceLocation("twilightforest", "wrought_iron_fence"));
        return block == null ? Blocks.IRON_BARS.defaultBlockState() : block.defaultBlockState();
    }

    private LichTowerYard() {
    }

    public static void process(WorldGenLevel level, BoundingBox clip, LichTowerJigsaw.Yard yard,
                               RandomSource random) {
        for (LichTowerJigsaw.YardPatch patch : yard.patches) {
            processPatch(level, clip, patch, random);
        }
        processLights(level, clip, yard, random);
        fillGraves(level, clip, yard.graves);
    }

    private static void processPatch(WorldGenLevel level, BoundingBox clip,
                                     LichTowerJigsaw.YardPatch patch, RandomSource random) {
        if (patch.scale == 0) {
            return;
        }
        BoundingBox box = intersect(patch.box, clip);
        if (box == null) {
            return;
        }
        BoundingBox fence = patch.motley ? patch.box : retract(patch.box, patch.direction, 4);
        for (int z = box.minZ(); z <= box.maxZ(); z++) {
            for (int x = box.minX(); x <= box.maxX(); x++) {
                processPos(level, patch, fence, x, z, random);
            }
        }
    }

    private static void processPos(WorldGenLevel level, LichTowerJigsaw.YardPatch patch,
                                   BoundingBox fence, int x, int z, RandomSource random) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        BlockPos placeAt = new BlockPos(x, y, z);
        if (!isDirt(level.getBlockState(placeAt))) {
            return;
        }
        BoundingBox box = patch.box;
        int xBorder = Math.min(x - box.minX(), box.maxX() - x);
        int zBorder = Math.min(z - box.minZ(), box.maxZ() - z);
        float borderDist = Math.min(xBorder, zBorder) + patch.offset;
        float feather = borderDist > patch.feather ? 1.0F
                : Math.max(0.0F, Math.min(1.0F, borderDist / Math.max(0.001F, patch.feather)));
        float value = noise(x * patch.scale, y * patch.scale, z * patch.scale) * 0.5F - 0.5F + feather;
        if (value < 0) {
            if (!patch.motley && inside(fence, x, z)) {
                float fenceNoise = noise(x * 0.15F, y * 0.15F - 1024.0F, z * 0.15F) * 0.5F;
                if (Math.abs(fenceNoise) > 0.15F) {
                    int rounded = Math.round(fenceNoise + 0.5F);
                    boolean edge = patch.direction.getAxis() == Direction.Axis.Z
                            ? x == box.minX() + rounded || x == box.maxX() - rounded
                            : z == box.minZ() + rounded || z == box.maxZ() - rounded;
                    if (edge) {
                        level.setBlock(placeAt.above(), Blocks.SPRUCE_FENCE.defaultBlockState(), 3);
                    }
                }
            }
            return;
        }
        BlockState ground = patch.motley ? pickDirt(patch.scale, x, y, z, random)
                : Blocks.DIRT_PATH.defaultBlockState();
        level.setBlock(placeAt, ground, 3);
        if (patch.motley && random.nextFloat() < 0.0125F) {
            level.setBlock(placeAt.above(), Blocks.DEAD_BUSH.defaultBlockState(), 3);
        } else {
            level.setBlock(placeAt.above(), Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(placeAt.above(2), Blocks.AIR.defaultBlockState(), 3);
    }

    private static BlockState pickDirt(float scale, int x, int y, int z, RandomSource random) {
        float s = scale * 2.5F;
        float chance = random.nextFloat();
        float value = chance < 0.25F ? chance * 4.0F
                : noise(x * s, y * s + 1024.0F, z * s) * 0.5F + 0.5F;
        if (value > 0.6F) {
            return Blocks.COARSE_DIRT.defaultBlockState();
        }
        if (value > 0.4F) {
            return Blocks.DIRT.defaultBlockState();
        }
        return Blocks.ROOTED_DIRT.defaultBlockState();
    }

    private static void processLights(WorldGenLevel level, BoundingBox clip, LichTowerJigsaw.Yard yard,
                                      RandomSource random) {
        BoundingBox box = intersect(yard.lightBox, shrink(clip, 1));
        if (box == null) {
            return;
        }
        BoundingBox bounds = yard.lightBox;
        for (int z = box.minZ(); z <= box.maxZ(); z++) {
            for (int x = box.minX(); x <= box.maxX(); x++) {
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                BlockPos at = new BlockPos(x, y, z);
                if (!level.getBlockState(at).isAir() || random.nextFloat() > 0.125F) {
                    continue;
                }
                if (!level.getBlockState(at.north()).isAir() || !level.getBlockState(at.south()).isAir()
                        || !level.getBlockState(at.east()).isAir() || !level.getBlockState(at.west()).isAir()) {
                    continue;
                }
                int edge = yard.lightAxis == Direction.Axis.Z
                        ? Math.min(x - bounds.minX(), bounds.maxX() - x)
                        : Math.min(z - bounds.minZ(), bounds.maxZ() - z);
                if (edge < 3) {
                    level.setBlock(at, WROUGHT_IRON_FENCE, 3);
                    level.setBlock(at.above(), Blocks.CANDLE.defaultBlockState()
                            .setValue(CandleBlock.LIT, true), 3);
                }
            }
        }
    }

    private static void fillGraves(WorldGenLevel level, BoundingBox clip, List<BoundingBox> graves) {
        for (BoundingBox grave : graves) {
            BoundingBox box = intersect(shrink(grave, 1), clip);
            if (box == null) {
                continue;
            }
            int yUnder = box.minY() - 1;
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int x = box.minX(); x <= box.maxX(); x++) {
                    int bottom = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
                    for (int y = yUnder; y >= bottom; y--) {
                        level.setBlock(new BlockPos(x, y, z), Blocks.DIRT.defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    private static boolean isDirt(BlockState state) {
        return state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL) || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.MYCELIUM);
    }

    private static boolean inside(BoundingBox box, int x, int z) {
        return x >= box.minX() && x <= box.maxX() && z >= box.minZ() && z <= box.maxZ();
    }

    private static BoundingBox intersect(BoundingBox first, BoundingBox second) {
        if (first == null || second == null) {
            return null;
        }
        int minX = Math.max(first.minX(), second.minX());
        int minY = Math.max(first.minY(), second.minY());
        int minZ = Math.max(first.minZ(), second.minZ());
        int maxX = Math.min(first.maxX(), second.maxX());
        int maxY = Math.min(first.maxY(), second.maxY());
        int maxZ = Math.min(first.maxZ(), second.maxZ());
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            return null;
        }
        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static BoundingBox shrink(BoundingBox box, int amount) {
        return new BoundingBox(box.minX() + amount, box.minY() + amount, box.minZ() + amount,
                box.maxX() - amount, box.maxY() - amount, box.maxZ() - amount);
    }

    private static BoundingBox retract(BoundingBox box, Direction direction, int amount) {
        return switch (direction) {
            case NORTH -> new BoundingBox(box.minX(), box.minY(), box.minZ() + amount,
                    box.maxX(), box.maxY(), box.maxZ());
            case SOUTH -> new BoundingBox(box.minX(), box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ() - amount);
            case WEST -> new BoundingBox(box.minX() + amount, box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ());
            case EAST -> new BoundingBox(box.minX(), box.minY(), box.minZ(),
                    box.maxX() - amount, box.maxY(), box.maxZ());
            default -> box;
        };
    }

    private static float noise(float x, float y, float z) {
        return (float) (Math.sin(x * 1.7D + Math.cos(z * 0.9D) * 1.3D + y * 0.4D) * 0.5D
                + Math.sin(z * 2.1D - Math.cos(y * 0.7D) * 1.1D + x * 0.3D) * 0.5D);
    }
}
