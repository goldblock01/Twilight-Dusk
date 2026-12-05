package github.gold_block.world.structure.lich;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.common.world.PieceBeardifierModifier;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import github.gold_block.TwilightDusk;
import github.gold_block.world.structure.lich.JigsawPlaceContext;
import github.gold_block.world.structure.lich.JigsawRecord;

import java.util.List;

public final class LichBossRoom extends LichJigsawPiece implements PieceBeardifierModifier {
	public LichBossRoom(StructurePieceSerializationContext ctx, CompoundTag compoundTag) {
		super(LichPieceTypes.LICH_BOSS_ROOM.get(), compoundTag, ctx, readSettings(compoundTag));

		LichTowerUtil.addDefaultProcessors(this.placeSettings);
	}

	public LichBossRoom(StructureTemplateManager structureManager, JigsawPlaceContext jigsawContext) {
		super(LichPieceTypes.LICH_BOSS_ROOM.get(), 1, structureManager, TwilightDusk.prefix("lich_tower/tower_boss_room"), jigsawContext);

		LichTowerUtil.addDefaultProcessors(this.placeSettings);
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator chunkGen, RandomSource random, BoundingBox chunkBounds, ChunkPos chunkPos, BlockPos structureCenterPos) {
		super.postProcess(level, structureManager, chunkGen, random, chunkBounds, chunkPos, structureCenterPos);

		BlockPos center = this.getSourceJigsaw().pos().offset(this.templatePosition).above(9);
		long aLong = center.asLong();
		random.setSeed(aLong);
		BlockState candle = Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true);
		float angle = 0;
		for (int i = 0; i < 20; i++) {
			angle += random.nextFloat(); // Incrementing angle each iteration ensures candles among all 4 sides of the room
			float range = Mth.clampedLerp(7, 11, random.nextFloat());
			int x = Math.round(Mth.cos(angle) * range);
			int z = Math.round(Mth.sin(angle) * range);
			int y = random.nextInt(3);
			BlockPos placeAt = center.offset(x, y, z);

			if (chunkBounds.isInside(placeAt) && level.getBlockState(placeAt).isAir() && level.getBlockState(placeAt.below()).isAir()) {
				level.setBlock(placeAt, candle, Block.UPDATE_CLIENTS);
			}
		}
	}

	@Override
	protected void handleDataMarker(String label, BlockPos pos, net.minecraft.world.level.ServerLevelAccessor level, RandomSource random, BoundingBox chunkBounds) {
		this.handleMarker(label, pos, (WorldGenLevel) level, random, chunkBounds,
				level instanceof WorldGenLevel worldGenLevel ? worldGenLevel.getLevel().getChunkSource().getGenerator() : null);
	}

	private void handleMarker(String label, BlockPos pos, WorldGenLevel level, RandomSource random, BoundingBox chunkBounds, ChunkGenerator chunkGen) {
		placePainting(label, pos, level, random, chunkBounds, this.placeSettings.getRotation(), 3, 3);
	}

	public static void placePainting(String label, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox chunkBounds, Rotation rotation, int limitTries, int rarityFactor) {
		if (!chunkBounds.isInside(pos) || random.nextInt(rarityFactor) != 0)
			return;

		String[] params = label.split(":");

		if (params.length != 3)
			return;

		@Nullable
		Direction dir = LichTowerUtil.directionOrElse(params[0], null);

		if (dir == null || dir.getAxis().isVertical() || !StringUtils.isNumeric(params[1]) || !StringUtils.isNumeric(params[2]) || !(level instanceof WorldGenLevel genLevel))
			return;

		dir = rotation.rotate(dir);

		int width = Integer.parseInt(params[1]);
		int height = Integer.parseInt(params[2]);
		int maxArea = width * height;

		List<ResourceKey<PaintingVariant>> paintingsOfSizeOrSmaller = LichTowerUtil.paintingsOfSizeOrSmaller(genLevel, width, height);
		JigsawUtil.shuffle(paintingsOfSizeOrSmaller, random);
		for (ResourceKey<PaintingVariant> paintingKey : paintingsOfSizeOrSmaller) {
			PaintingVariant painting = genLevel.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.PAINTING_VARIANT).get(paintingKey);
			if (painting == null) {
				continue;
			}
			int area = painting.getWidth() * painting.getHeight();
			if (random.nextInt(maxArea) <= area) {
				if (LichTowerUtil.tryHangPainting(genLevel, pos, dir, paintingKey) || limitTries-- <= 0) {
					break;
				}
			}
		}
	}

	@Override
	protected void processJigsaw(StructurePiece parent, StructurePieceAccessor pieceAccessor, RandomSource random, JigsawRecord connection, int jigsawIndex) {
		if (!"twilightforest:lich_tower/tower_below".equals(connection.target()))
			return;

		JigsawPlaceContext placeableJunction = JigsawPlaceContext.pickPlaceableJunction(this.templatePosition(), connection.pos(), connection.orientation(), this.structureManager, TwilightDusk.prefix("lich_tower/tower_boss_roof"), "twilightforest:lich_tower/tower_below", random);

		if (placeableJunction == null)
			return;

		LichBossRoof lichBossRoof = new LichBossRoof(this.structureManager, placeableJunction);

		pieceAccessor.addPiece(lichBossRoof);
		lichBossRoof.addChildren(this, pieceAccessor, random);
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
}
