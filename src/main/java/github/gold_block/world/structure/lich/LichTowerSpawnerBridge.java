package github.gold_block.world.structure.lich;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.common.world.PieceBeardifierModifier;
import net.minecraftforge.server.ServerLifecycleHooks;
import twilightforest.init.custom.WoodPalettes;
import twilightforest.util.WoodPalette;
import github.gold_block.world.structure.lich.JigsawPlaceContext;
import github.gold_block.world.structure.lich.JigsawRecord;
import github.gold_block.world.structure.lich.processor.WoodMultiPaletteSwizzle;

import java.util.List;
import java.util.Objects;

public class LichTowerSpawnerBridge extends LichJigsawPiece implements PieceBeardifierModifier {

	private final boolean invertedPalette;

	public LichTowerSpawnerBridge(StructurePieceSerializationContext ctx, CompoundTag compoundTag) {
		super(LichPieceTypes.LICH_SPAWNER_BRIDGE.get(), compoundTag, ctx, readSettings(compoundTag));

		LichTowerUtil.addDefaultProcessors(this.placeSettings.addProcessor(LichTowerUtil.getCentralBridgeSpawnerProcessor()));

		this.invertedPalette = compoundTag.getBoolean("inverted");

		if (this.invertedPalette) {
			RegistryAccess registryAccess = ctx.registryAccess();
			addInvertedWoodProcessors(registryAccess, this.placeSettings);
		}
	}

	private static void addInvertedWoodProcessors(RegistryAccess registryAccess, StructurePlaceSettings placeSettings) {
		Registry<WoodPalette> woodPaletteRegistry = registryAccess.registryOrThrow(WoodPalettes.WOOD_PALETTE_TYPE_KEY);
		Holder<WoodPalette> twiOak = woodPaletteRegistry.getHolderOrThrow(WoodPalettes.TWILIGHT_OAK);
		Holder<WoodPalette> canopy = woodPaletteRegistry.getHolderOrThrow(WoodPalettes.CANOPY);
		placeSettings.addProcessor(new WoodMultiPaletteSwizzle(List.of(
			Pair.of(twiOak, canopy),
			Pair.of(canopy, twiOak)
		)));
	}

	public LichTowerSpawnerBridge(int genDepth, StructureTemplateManager structureManager, ResourceLocation templateLocation, JigsawPlaceContext jigsawContext, boolean invertedPalette) {
		super(LichPieceTypes.LICH_SPAWNER_BRIDGE.get(), genDepth, structureManager, templateLocation, jigsawContext);

		LichTowerUtil.addDefaultProcessors(this.placeSettings.addProcessor(LichTowerUtil.getCentralBridgeSpawnerProcessor()));

		this.invertedPalette = invertedPalette;

		if (this.invertedPalette) {
			RegistryAccess registryAccess = Objects.requireNonNull(ServerLifecycleHooks.getCurrentServer()).registryAccess();
			addInvertedWoodProcessors(registryAccess, this.placeSettings);
		}
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag structureTag) {
		super.addAdditionalSaveData(ctx, structureTag);

		structureTag.putBoolean("inverted", this.invertedPalette);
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
}
