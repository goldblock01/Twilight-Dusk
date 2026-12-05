package github.gold_block.world.structure.lich;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.common.world.PieceBeardifierModifier;
import github.gold_block.TwilightDusk;
import github.gold_block.world.structure.lich.JigsawPlaceContext;
import github.gold_block.world.structure.lich.JigsawRecord;

public final class LichTowerBaseTrim extends LichJigsawPiece implements PieceBeardifierModifier, SortablePiece {
	public LichTowerBaseTrim(StructurePieceSerializationContext ctx, CompoundTag compoundTag) {
		super(LichPieceTypes.LICH_TOWER_BASE_TRIM.get(), compoundTag, ctx, readSettings(compoundTag));

		LichTowerUtil.addDefaultProcessors(this.placeSettings);
	}

	public LichTowerBaseTrim(StructureTemplateManager structureManager, JigsawPlaceContext jigsawContext) {
		super(LichPieceTypes.LICH_TOWER_BASE_TRIM.get(), 1, structureManager, TwilightDusk.prefix("lich_tower/central_trim"), jigsawContext);

		LichTowerUtil.addDefaultProcessors(this.placeSettings);
	}

	@Override
	protected void processJigsaw(StructurePiece parent, StructurePieceAccessor pieceAccessor, RandomSource random, JigsawRecord connection, int jigsawIndex) {
	}

	@Override
	public BoundingBox getBeardifierBox() {
		return this.boundingBox;
	}

	@Override
	public TerrainAdjustment getTerrainAdjustment() {
		return TerrainAdjustment.BEARD_BOX;
	}

	@Override
	public int getGroundLevelDelta() {
		return 1;
	}

	@Override
	public int getSortKey() {
		return -2;
	}
}
