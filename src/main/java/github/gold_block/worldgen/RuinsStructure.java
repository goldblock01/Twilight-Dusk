package github.gold_block.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import github.gold_block.registry.ModStructurePlacements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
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
        int minX = context.chunkPos().getMinBlockX();
        int minZ = context.chunkPos().getMinBlockZ();
        LevelHeightAccessor height = context.heightAccessor();
        int ground = context.chunkGenerator().getFirstOccupiedHeight(minX, minZ,
                Heightmap.Types.WORLD_SURFACE_WG, height, context.randomState()) + this.offset;
        int y = Mth.clamp(ground, height.getMinBuildHeight() + 1, height.getMaxBuildHeight() - 20);
        BlockPos origin = new BlockPos(minX - CourtyardLandmark.HALF_SPAN, y, minZ - CourtyardLandmark.HALF_SPAN);
        return JigsawPlacement.addPieces(context, pool, Optional.empty(), 1, origin, false,
                Optional.empty(), 32).flatMap(stub -> {
            StructurePiecesBuilder pieces = stub.getPiecesBuilder();
            if (pieces.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(new GenerationStub(stub.position(), Either.right(pieces)));
        });
    }

    @Override
    public StructureType<?> type() {
        return ModStructurePlacements.RUINS.get();
    }
}
