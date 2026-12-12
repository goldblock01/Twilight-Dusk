package github.gold_block.world.structure.lich;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.common.world.PieceBeardifierModifier;
import org.jetbrains.annotations.Nullable;
import twilightforest.entity.MagicPainting;
import twilightforest.init.TFEntities;
import twilightforest.init.custom.MagicPaintingVariants;
import github.gold_block.world.structure.lich.JigsawPlaceContext;
import github.gold_block.world.structure.lich.JigsawRecord;

import java.util.ArrayList;
import java.util.Optional;

public class LichTowerMagicGallery extends LichJigsawPiece implements PieceBeardifierModifier {

	public LichTowerMagicGallery(StructurePieceSerializationContext ctx, CompoundTag compoundTag) {
		super(LichPieceTypes.LICH_MAGIC_GALLERY.get(), compoundTag, ctx, readSettings(compoundTag));

		LichTowerUtil.addDefaultProcessors(this.placeSettings.addProcessor(LichTowerUtil.getRoomSpawnerProcessor()));
	}

	public LichTowerMagicGallery(int genDepth, StructureTemplateManager structureManager, ResourceLocation templateLocation, JigsawPlaceContext jigsawContext) {
		super(LichPieceTypes.LICH_MAGIC_GALLERY.get(), genDepth, structureManager, templateLocation, jigsawContext);

		LichTowerUtil.addDefaultProcessors(this.placeSettings.addProcessor(LichTowerUtil.getRoomSpawnerProcessor()));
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
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator chunkGen, RandomSource random, BoundingBox chunkBounds, ChunkPos chunkPos, BlockPos structureCenterPos) {
		this.removeBanisters(level, chunkBounds);

		super.postProcess(level, structureManager, chunkGen, random, chunkBounds, chunkPos, structureCenterPos);
	}

	private void removeBanisters(WorldGenLevel level, BoundingBox chunkBounds) {
		JigsawRecord sourceJigsaw = this.getSourceJigsaw();
		BlockPos sourcePos = this.templatePosition.offset(sourceJigsaw.pos());
		Direction front = sourceJigsaw.orientation().front();

		BlockPos leftPos = sourcePos.relative(front.getClockWise(Direction.Axis.Y));

		Direction counterClockWise = front.getCounterClockWise(Direction.Axis.Y);
		// Special shifting for if this gallery has an entrance that is 2 blocks wide
		int span = LichBox.getSpan(this.boundingBox, counterClockWise.getAxis());
		int evenShift = (span + 1) % 2;
		BlockPos rightPos = sourcePos.relative(counterClockWise, 1 + evenShift);

		removeIfBanister(level, leftPos, chunkBounds);
		removeIfBanister(level, leftPos.above(), chunkBounds);
		removeIfBanister(level, rightPos, chunkBounds);
		removeIfBanister(level, rightPos.below(), chunkBounds);
		if (evenShift == 1) // Got another banister to remove
			removeIfBanister(level, sourcePos.relative(counterClockWise, 1).below(), chunkBounds);
	}

	private static void removeIfBanister(WorldGenLevel level, BlockPos pos, BoundingBox chunkBounds) {
		if (chunkBounds.isInside(pos)) {
			if (level.getBlockState(pos).is(BlockTags.create(new ResourceLocation("twilightforest", "banisters")))) {
				level.removeBlock(pos, false);
			}
		}
	}

	@Override
	protected void processJigsaw(StructurePiece parent, StructurePieceAccessor pieceAccessor, RandomSource random, JigsawRecord connection, int jigsawIndex) {
		if ("twilightforest:lich_tower/roof".equals(connection.target())) {
			ResourceLocation fallbackRoof = LichTowerUtil.rollGalleryRoof(random, this.boundingBox);
			FrontAndTop orientationToMatch = LichTowerWingRoom.getVerticalOrientation(connection, Direction.UP, this);
			LichTowerWingRoom.tryRoof(pieceAccessor, random, connection, fallbackRoof, orientationToMatch, true, this, this.genDepth + 1, this.structureManager);
		}
	}

	@Override
	protected void handleDataMarker(String label, BlockPos pos, net.minecraft.world.level.ServerLevelAccessor level, RandomSource random, BoundingBox chunkBounds) {
		this.handleMarker(label, pos, (WorldGenLevel) level, random, chunkBounds,
				level instanceof WorldGenLevel worldGenLevel ? worldGenLevel.getLevel().getChunkSource().getGenerator() : null);
	}

	private void handleMarker(String label, BlockPos pos, WorldGenLevel level, RandomSource random, BoundingBox chunkBounds, ChunkGenerator chunkGen) {
		level.removeBlock(pos, false);

		if ("painting".equals(label)) {
			Direction direction = this.placeSettings.getRotation().rotate(Direction.SOUTH);
			String variant = variantForGallery(this.templateName);

			if (variant == null) {
				var reg = level.registryAccess().registryOrThrow(MagicPaintingVariants.REGISTRY_KEY);
				var keys = new ArrayList<>(reg.keySet());
				if (!keys.isEmpty())
					variant = reg.getKey(reg.get(keys.get(random.nextInt(keys.size())))).toString();
			}

			MagicPainting galleryPainting = TFEntities.MAGIC_PAINTING.get().create(level.getLevel());
			if (galleryPainting != null && variant != null) {
				LichTowerUtil.setHangingDirection(galleryPainting, direction);
				galleryPainting.setVariant(variant);
				galleryPainting.moveTo(pos, galleryPainting.getYRot(), galleryPainting.getXRot());
				level.addFreshEntityWithPassengers(galleryPainting);
			}
		} else {
			LichBossRoom.placePainting(label, pos, level, random, chunkBounds, this.placeSettings.getRotation(), 2, 1);
		}
	}

	@Nullable
	private static String variantForGallery(String roomId) {
		if (roomId.endsWith("/gallery/darkness")) {
			return "twilightforest:darkness";
		}

		if (roomId.endsWith("/gallery/lucid_lands")) {
			return "twilightforest:lucid_lands";
		}

		return null;
	}

	public static void tryPlaceGallery(RandomSource random, StructurePieceAccessor pieceAccessor, @Nullable ResourceLocation roomId, JigsawRecord connection, LichJigsawPiece parent, int newDepth, StructureTemplateManager structureManager, String jigsawLabel) {
		JigsawPlaceContext placeableJunction = JigsawPlaceContext.pickPlaceableJunction(parent.templatePosition(), connection.pos(), connection.orientation(), structureManager, roomId, jigsawLabel, random);
		if (placeableJunction != null) {
			StructurePiece room = new LichTowerMagicGallery(newDepth, structureManager, roomId, placeableJunction);
			pieceAccessor.addPiece(room);
			room.addChildren(parent, pieceAccessor, random);
		}
	}

}
