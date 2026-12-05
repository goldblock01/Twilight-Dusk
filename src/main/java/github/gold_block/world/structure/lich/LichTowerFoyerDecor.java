package github.gold_block.world.structure.lich;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.common.world.PieceBeardifierModifier;
import github.gold_block.TwilightDusk;
import twilightforest.block.CandelabraBlock;
import twilightforest.block.LightableBlock;
import twilightforest.block.SkullCandleBlock;
import twilightforest.init.TFBlocks;
import twilightforest.loot.TFLootTables;
import github.gold_block.world.structure.lich.JigsawPlaceContext;
import github.gold_block.world.structure.lich.JigsawRecord;

import java.util.List;

public class LichTowerFoyerDecor extends LichJigsawPiece implements PieceBeardifierModifier {
	public LichTowerFoyerDecor(StructurePieceSerializationContext ctx, CompoundTag compoundTag) {
		super(LichPieceTypes.LICH_FOYER_DECORATION.get(), compoundTag, ctx, readSettings(compoundTag));

		LichTowerUtil.addDefaultProcessors(this.placeSettings);
	}

	public LichTowerFoyerDecor(int genDepth, StructureTemplateManager structureManager, JigsawPlaceContext jigsawContext) {
		super(LichPieceTypes.LICH_FOYER_DECORATION.get(), genDepth, structureManager, TwilightDusk.prefix("lich_tower/foyer_decor"), jigsawContext);

		LichTowerUtil.addDefaultProcessors(this.placeSettings);
	}

	@Override
	public BoundingBox getBeardifierBox() {
		return this.boundingBox;
	}

	@Override
	public TerrainAdjustment getTerrainAdjustment() {
		return TerrainAdjustment.NONE;
	}

	@Override
	public int getGroundLevelDelta() {
		return 0;
	}

	@Override
	protected void processJigsaw(StructurePiece parent, StructurePieceAccessor pieceAccessor, RandomSource random, JigsawRecord connection, int jigsawIndex) {
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator chunkGen, RandomSource random, BoundingBox chunkBounds, ChunkPos chunkPos, BlockPos structureCenterPos) {
		super.postProcess(level, structureManager, chunkGen, random, chunkBounds, chunkPos, structureCenterPos);

		BlockPos placePos = this.getSourceJigsaw().pos().offset(this.templatePosition);
		if (chunkBounds.isInside(placePos)) {
			Rotation rotation = this.placeSettings.getRotation();

			random.setSeed(placePos.asLong() + placePos.getY());

			int noChest = level.getBlockState(placePos.above()).is(Blocks.CHISELED_STONE_BRICKS) ? -1 : 0;

			switch (random.nextInt(5) + noChest) {
				case 4 -> {
					BlockState chest = Blocks.CHEST.defaultBlockState().rotate(rotation.getRotated(Rotation.CLOCKWISE_180));

					level.setBlock(placePos, chest, Block.UPDATE_CLIENTS);

					if (level.getBlockEntity(placePos) instanceof ChestBlockEntity chestBE) {
						chestBE.setLootTable(TFLootTables.TOWER_ROOM.lootTable, random.nextLong());
					}

					BlockState chestGap = Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.HALF, Half.TOP).rotate(rotation.getRotated(Rotation.CLOCKWISE_180));
					level.setBlock(placePos.above(), chestGap, Block.UPDATE_CLIENTS);
				}
				case 3 -> {
					BlockState candelabra = TFBlocks.CANDELABRA.get().defaultBlockState()
						.setValue(CandelabraBlock.LIGHTING, LightableBlock.Lighting.NONE);

					level.setBlock(placePos, candelabra.rotate(rotation), Block.UPDATE_CLIENTS);
				}
				default -> {
					BlockState decorBlock = switch (random.nextInt(5)) {
						case 3 -> TFBlocks.SKELETON_SKULL_CANDLE.get().defaultBlockState()
							.setValue(SkullCandleBlock.LIGHTING, LightableBlock.Lighting.NORMAL)
							.setValue(SkullCandleBlock.ROTATION, random.nextIntBetweenInclusive(7, 9));
						case 1, 2 -> Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, random.nextIntBetweenInclusive(7, 9));
						default -> Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, random.nextIntBetweenInclusive(1, 3)).setValue(CandleBlock.LIT, true);
					};

					level.setBlock(placePos, decorBlock.rotate(rotation), Block.UPDATE_CLIENTS);
				}
			}
		}

		BlockPos behind = placePos.relative(this.getSourceJigsaw().orientation().front().getOpposite());
		if (chunkBounds.isInside(placePos)) {
			LichPostProcessing.mark(level, behind);
		}
	}
}
