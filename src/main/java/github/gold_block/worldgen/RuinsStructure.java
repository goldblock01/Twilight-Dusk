package github.gold_block.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import github.gold_block.registry.ModStructurePlacements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.Optional;

public final class RuinsStructure extends Structure {
    public static final Codec<RuinsStructure> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(settingsCodec(instance),
                    StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.pool),
                    Codec.INT.fieldOf("surface_offset").forGetter(s -> s.offset),
                    Codec.intRange(0, 32).fieldOf("max_relief").forGetter(s -> s.maxRelief)
            ).apply(instance, RuinsStructure::new));

    private final Holder<StructureTemplatePool> pool;
    private final int offset;
    private final int maxRelief;

    private RuinsStructure(StructureSettings settings, Holder<StructureTemplatePool> pool,
                           int offset, int maxRelief) {
        super(settings);
        this.pool = pool;
        this.offset = offset;
        this.maxRelief = maxRelief;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos origin = context.chunkPos().getBlockAt(0, offset, 0);
        return JigsawPlacement.addPieces(context, pool, Optional.empty(), 1, origin, false,
                Optional.of(Heightmap.Types.WORLD_SURFACE_WG), 32).flatMap(stub -> {
            StructurePiecesBuilder pieces = stub.getPiecesBuilder();
            if (pieces.isEmpty() || !fitsTerrain(context, pieces.getBoundingBox())) {
                return Optional.empty();
            }
            // Keep the exact rotation and pieces whose footprint was checked.
            return Optional.of(new GenerationStub(stub.position(), Either.right(pieces)));
        });
    }

    private boolean fitsTerrain(GenerationContext context, BoundingBox box) {
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        // Visit each noise-biome cell, clipping the final samples to the outer edges.
        for (int x = box.minX(); ; x = Math.min(x + 4, box.maxX())) {
            for (int z = box.minZ(); ; z = Math.min(z + 4, box.maxZ())) {
                int surface = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                        context.heightAccessor(), context.randomState());
                if (!this.biomes().contains(context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x),
                        QuartPos.fromBlock(surface - 1), QuartPos.fromBlock(z), context.randomState().sampler()))) {
                    return false;
                }
                int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG,
                        context.heightAccessor(), context.randomState());
                lowest = Math.min(lowest, floor);
                highest = Math.max(highest, floor);
                if (floor <= context.heightAccessor().getMinBuildHeight() || surface != floor
                        || highest - lowest > maxRelief) {
                    return false;
                }
                if (z == box.maxZ()) break;
            }
            if (x == box.maxX()) break;
        }
        return true;
    }

    @Override
    public StructureType<?> type() {
        return ModStructurePlacements.RUINS.get();
    }
}
