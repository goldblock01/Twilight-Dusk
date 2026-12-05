package github.gold_block.world.structure.lich;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class UtilityPiece extends StructurePiece {
	public final boolean allowFeatures;

	public UtilityPiece(int genDepth, BoundingBox boundingBox) {
		this(genDepth, boundingBox, true);
	}

	public UtilityPiece(int genDepth, BoundingBox boundingBox, boolean allowFeatures) {
		super(LichPieceTypes.TFUtilityPiece.get(), genDepth, boundingBox);
		this.allowFeatures = allowFeatures;
	}

	public UtilityPiece(StructurePieceSerializationContext context, CompoundTag compoundTag) {
		super(LichPieceTypes.TFUtilityPiece.get(), compoundTag);
		this.allowFeatures = compoundTag.getBoolean("allow_features");
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		tag.putBoolean("allow_features", allowFeatures);
	}


	@Override
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {}
}
