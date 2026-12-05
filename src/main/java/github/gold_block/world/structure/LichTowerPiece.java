package github.gold_block.world.structure;

import com.mojang.logging.LogUtils;
import github.gold_block.registry.ModStructurePieces;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;

public class LichTowerPiece extends StructurePiece {

    private static final Logger LOGGER = LogUtils.getLogger();

    private final BlockPos origin;
    private final long seed;
    private List<LichTowerJigsaw.Placement> placements;
    private LichTowerJigsaw.Yard yard;
    private boolean logged;

    public LichTowerPiece(BlockPos origin, long seed) {
        super(ModStructurePieces.LICH_TOWER.get(), 0, bounds(origin));
        this.origin = origin;
        this.seed = seed;
    }

    public LichTowerPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        this(new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z")), tag.getLong("Seed"));
    }

    private static BoundingBox bounds(BlockPos origin) {
        return new BoundingBox(origin.getX() - 128, origin.getY() - 16, origin.getZ() - 128,
                origin.getX() + 128, origin.getY() + 160, origin.getZ() + 128);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("X", this.origin.getX());
        tag.putInt("Y", this.origin.getY());
        tag.putInt("Z", this.origin.getZ());
        tag.putLong("Seed", this.seed);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                            RandomSource random, BoundingBox clip, ChunkPos chunkPos, BlockPos pos) {
        StructureTemplateManager templates = level.getLevel().getStructureManager();
        if (this.placements == null) {
            ResourceManager resources = level.getLevel().getServer() == null
                    ? null : level.getLevel().getServer().getResourceManager();
            LichTowerJigsaw.Result result = LichTowerJigsaw.build(templates, resources, this.origin, this.seed);
            this.placements = result.placements;
            this.yard = result.yard;
            if (!this.logged) {
                this.logged = true;
                LOGGER.info("[TwilightDusk] lich tower origin={} pools={} placements={} maxDepth={} yard={}",
                        this.origin, result.poolCount, result.placements.size(), result.maxDepth,
                        this.yard == null ? 0 : this.yard.patches.size());
            }
        }
        int placed = 0;
        int skipped = 0;
        int missing = 0;
        boolean chestSide = (this.seed & 1L) == 0L;
        for (LichTowerJigsaw.Placement placement : this.placements) {
            if (clip != null && !clip.intersects(placement.box)) {
                skipped++;
                continue;
            }
            Optional<StructureTemplate> found = templates.get(placement.template);
            if (found.isEmpty()) {
                missing++;
                continue;
            }
            StructurePlaceSettings settings = LichTowerJigsaw.placement(placement, clip);
            boolean done = found.get().placeInWorld(level, placement.origin, BlockPos.ZERO, settings,
                    RandomSource.create(this.seed), 18);
            if (done) {
                long markerSeed = this.seed ^ ((long) placement.origin.hashCode() << 32)
                        ^ (long) placement.template.hashCode();
                LichTowerDataMarkers.process(level, found.get(), settings, placement.origin,
                        placement.template, clip, RandomSource.create(markerSeed), generator, chestSide);
            }
            placed++;
        }
        if (clip != null && this.yard != null) {
            LichTowerYard.process(level, clip, this.yard, RandomSource.create(this.seed ^ 0x5A5A5A5AL));
        }
        if (missing > 0 && !this.logged) {
            LOGGER.warn("[TwilightDusk] lich tower missing templates={}", missing);
        }
    }
}
