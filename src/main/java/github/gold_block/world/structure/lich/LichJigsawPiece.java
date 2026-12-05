package github.gold_block.world.structure.lich;

import net.minecraft.core.BlockPos;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;
import net.minecraftforge.common.world.PieceBeardifierModifier;
import twilightforest.world.components.structures.TwilightTemplateStructurePiece;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

public class LichJigsawPiece extends TwilightTemplateStructurePiece implements PieceBeardifierModifier {
	private final JigsawRecord sourceJigsaw;
	private final List<JigsawRecord> spareJigsaws;
	private TerrainAdjustment terrainAdjustment;

	public static LichJigsawPiece defaultDeserialize(StructurePieceSerializationContext ctx, CompoundTag compoundTag) {
		LichJigsawPiece twilightJigsawPiece = new LichJigsawPiece(github.gold_block.registry.ModStructurePieces.LICH_TOWER_JIGSAW.get(), compoundTag, ctx, readSettings(compoundTag));
		twilightJigsawPiece.placeSettings.addProcessor(JigsawReplacementProcessor.INSTANCE);
		twilightJigsawPiece.placeSettings.addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
		return twilightJigsawPiece;
	}

	@Nullable
	public static LichJigsawPiece initializeTemplateFromPool(ResourceLocation templatePool, BlockPos.MutableBlockPos parentJunctionPos, FrontAndTop parentOrientation, String selectName, RandomSource rand, int genDepth, StructureTemplateManager structureManager) {
		ResourceLocation templateId = StructureTemplateDefinitions.INSTANCE.rollTemplatePool(rand, templatePool);
		JigsawPlaceContext placeContext = JigsawPlaceContext.pickPlaceableJunction(parentJunctionPos, BlockPos.ZERO, parentOrientation, structureManager, templateId, selectName, rand);

		if (templateId == null || placeContext == null)
			return null;

		return LichJigsawPiece.defaultForTemplate(genDepth, structureManager, templateId, placeContext);
	}

	public static LichJigsawPiece defaultForTemplate(int genDepth, StructureTemplateManager structureManager, ResourceLocation templateLocation, JigsawPlaceContext jigsawContext) {
		LichJigsawPiece twilightJigsawPiece = new LichJigsawPiece(github.gold_block.registry.ModStructurePieces.LICH_TOWER_JIGSAW.get(), genDepth, structureManager, templateLocation, jigsawContext);
		twilightJigsawPiece.placeSettings.addProcessor(JigsawReplacementProcessor.INSTANCE);
		twilightJigsawPiece.placeSettings.addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
		return twilightJigsawPiece;
	}

	public LichJigsawPiece(StructurePieceType structurePieceType, CompoundTag compoundTag, StructurePieceSerializationContext ctx, StructurePlaceSettings placeSettings) {
		super(structurePieceType, compoundTag, ctx, placeSettings);

		this.placeSettings.setKnownShape(true);
		this.sourceJigsaw = readSourceFromNBT(compoundTag);
		this.spareJigsaws = readConnectionsFromNBT(compoundTag);
		this.terrainAdjustment = TerrainAdjustment.NONE;
	}

	public LichJigsawPiece(StructurePieceType type, int genDepth, StructureTemplateManager structureManager, ResourceLocation templateLocation, JigsawPlaceContext jigsawContext) {
		super(type, genDepth, structureManager, templateLocation, jigsawContext.placementSettings(), jigsawContext.templatePos());

		this.placeSettings.setKnownShape(true);
		this.sourceJigsaw = jigsawContext.seedJigsaw();
		this.spareJigsaws = Collections.unmodifiableList(jigsawContext.spareJigsaws());
		this.terrainAdjustment = TerrainAdjustment.NONE;
	}

	@Override
	protected void handleDataMarker(String label, BlockPos pos, net.minecraft.world.level.ServerLevelAccessor level, RandomSource random, BoundingBox chunkBounds) {
	}

	protected static JigsawRecord readSourceFromNBT(CompoundTag structureTag) {
		return JigsawRecord.fromTag(structureTag.getCompound("source"));
	}

	protected static List<JigsawRecord> readConnectionsFromNBT(CompoundTag structureTag) {
		ListTag connections = structureTag.getList("connections", Tag.TAG_COMPOUND);

		List<JigsawRecord> connectionsList = new ArrayList<>();

		for (Tag tagEntry : connections) {
			if (tagEntry instanceof CompoundTag tag) {
				connectionsList.add(JigsawRecord.fromTag(tag));
			}
		}

		return Collections.unmodifiableList(connectionsList);
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag structureTag) {
		super.addAdditionalSaveData(ctx, structureTag);

		structureTag.put("source", this.sourceJigsaw.toTag());

		ListTag tags = new ListTag();

		for (JigsawRecord record : this.spareJigsaws) {
			tags.add(record.toTag());
		}

		structureTag.put("connections", tags);
	}

	@Override
	public void addChildren(StructurePiece parent, StructurePieceAccessor pieceAccessor, RandomSource random) {
		super.addChildren(parent, pieceAccessor, random);

		List<JigsawRecord> jigsaws = this.spareJigsaws;
		for (int i = 0; i < jigsaws.size(); i++) {
			this.processJigsaw(parent, pieceAccessor, random, jigsaws.get(i), i);
		}
	}

	protected void processJigsaw(StructurePiece parent, StructurePieceAccessor pieceAccessor, RandomSource random, JigsawRecord connection, int jigsawIndex) {
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator chunkGen, RandomSource random, BoundingBox chunkBounds, ChunkPos chunkPos, BlockPos structureCenterPos) {
		super.postProcess(level, structureManager, chunkGen, random, chunkBounds, chunkPos, structureCenterPos);

		LichCarpetConnections.refresh(level, this.template, this.templatePosition, this.placeSettings, chunkBounds);

		for (StructureTemplate.StructureBlockInfo blockInfo : this.template.filterBlocks(this.templatePosition, this.placeSettings, Blocks.JIGSAW)) {
			BlockPos infoPos = blockInfo.pos();
			if (chunkBounds.isInside(infoPos)) {
				LichPostProcessing.mark(level, infoPos);
			}
		}
	}

	public JigsawRecord getSourceJigsaw() {
		return this.sourceJigsaw;
	}

	public String templateId() {
		return this.templateName;
	}

	public BlockPos getSourcePosition() {
		return this.templatePosition.offset(this.sourceJigsaw.pos());
	}

	public List<JigsawRecord> getSpareJigsaws() {
		return this.spareJigsaws;
	}

	public List<JigsawRecord> matchSpareJigsaws(Predicate<JigsawRecord> filter) {
		List<JigsawRecord> jigsaws = new ArrayList<>();

		for (JigsawRecord record : this.spareJigsaws)
			if (filter.test(record))
				jigsaws.add(record);

		return jigsaws;
	}

	public int firstMatchIndex(Predicate<JigsawRecord> filter) {
		for (int i = 0; i < this.spareJigsaws.size(); i++)
			if (filter.test(this.spareJigsaws.get(i)))
				return i;

		return -1;
	}

	@Override
	public BoundingBox getBeardifierBox() {
		return this.boundingBox;
	}

	@Override
	public TerrainAdjustment getTerrainAdjustment() {
		return this.terrainAdjustment;
	}

	@Override
	public int getGroundLevelDelta() {
		return 0;
	}
}
