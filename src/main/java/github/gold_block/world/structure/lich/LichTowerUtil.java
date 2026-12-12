package github.gold_block.world.structure.lich;

import com.google.common.base.Suppliers;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.PaintingVariantTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import org.jetbrains.annotations.Nullable;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFEntities;
import github.gold_block.world.structure.lich.processor.InfestBlocksProcessor;
import twilightforest.world.components.processors.CobbleVariants;
import twilightforest.world.components.processors.StoneBricksVariants;
import github.gold_block.world.structure.lich.processor.SpawnerProcessor;
import github.gold_block.world.structure.lich.processor.UpdateMarkingProcessor;
import github.gold_block.world.structure.lich.processor.VerticalDecayProcessor;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public final class LichTowerUtil {

	private LichTowerUtil() {
	}

	private static final Supplier<StructureProcessor> roomSpawners = Suppliers.memoize(() -> SpawnerProcessor.compile(2, 0.8f, Object2IntMaps.unmodifiable(Util.make(new Object2IntArrayMap<>(), map -> {
		// 1/3 chance for any spider variant, 1/3 chance for skeleton, 1/3 chance for zombie
		map.put(EntityType.SPIDER, 1);
		map.put(EntityType.CAVE_SPIDER, 1);
		map.put(TFEntities.SWARM_SPIDER.get(), 1);
		map.put(TFEntities.HEDGE_SPIDER.get(), 1);
		map.put(EntityType.SKELETON, 4);
		map.put(EntityType.ZOMBIE, 4);
	}))));

	private static final Supplier<StructureProcessor> centralSpawners = Suppliers.memoize(() -> SpawnerProcessor.compile(4, Object2IntMaps.unmodifiable(Util.make(new Object2IntArrayMap<>(), map -> {
		map.put(EntityType.SKELETON, 2);
		map.put(EntityType.ZOMBIE, 1);
		map.put(TFEntities.SWARM_SPIDER.get(), 1);
	}))));

	private static final Supplier<List<Block>> STAIR_DECAY_BLOCKS = Suppliers.memoize(() -> List.of(
		TFBlocks.TWILIGHT_OAK_SLAB.get(),
		TFBlocks.CANOPY_SLAB.get(),
		TFBlocks.TWILIGHT_OAK_BANISTER.get(),
		TFBlocks.CANOPY_BANISTER.get()
	));

	private static final Supplier<StructureProcessor[]> stairDecayProcessors = Suppliers.memoize(() -> {
		List<Block> filter = STAIR_DECAY_BLOCKS.get();
		return new StructureProcessor[]{
			new VerticalDecayProcessor(filter, 0.025f),
			new VerticalDecayProcessor(filter, 0.05f),
			new VerticalDecayProcessor(filter, 0.075f),
			new VerticalDecayProcessor(filter, 0.1f),
			new VerticalDecayProcessor(filter, 0.125f),
			new VerticalDecayProcessor(filter, 0.15f),
			new VerticalDecayProcessor(filter, 0.175f),
			new VerticalDecayProcessor(filter, 0.2f)
		};
	});

	private static final Supplier<StructureProcessor> UPDATE_MARKER = Suppliers.memoize(() -> UpdateMarkingProcessor.forBlocks(
		Blocks.BIRCH_FENCE,
		Blocks.POLISHED_ANDESITE_STAIRS,
		Blocks.STONE_BRICK_WALL,
		Blocks.MOSSY_STONE_BRICK_WALL,
		Blocks.COBBLESTONE_WALL,
		Blocks.MOSSY_COBBLESTONE_WALL,
		TFBlocks.WROUGHT_IRON_FENCE.get(),
		TFBlocks.CANOPY_FENCE.get(),
		TFBlocks.TWISTED_STONE_PILLAR.get()
	));

	public static StructureProcessor getRoomSpawnerProcessor() {
		return roomSpawners.get();
	}

	public static StructureProcessor getCentralBridgeSpawnerProcessor() {
		return centralSpawners.get();
	}

	public static StructureProcessor[] getStairDecayProcessors() {
		return stairDecayProcessors.get();
	}

	@Nullable
	public static ResourceLocation rollRandomRoom(RandomSource randomSource, int size) {
		ResourceLocation pool = switch (size) {
			case 0 -> LichTowerPieces.ROOM_3;
			case 1 -> LichTowerPieces.ROOM_5;
			case 2 -> LichTowerPieces.ROOM_7;
			case 3 -> LichTowerPieces.ROOM_9;
			default -> null;
		};

		if (pool == null) return null;

		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(randomSource, pool);
	}

	@Nullable
	public static ResourceLocation rollTowerGallery(RandomSource randomSource) {
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(randomSource, LichTowerPieces.GALLERY);
	}

	@Nullable
	public static ResourceLocation rollGalleryRoof(RandomSource randomSource, BoundingBox box) {
		boolean odd = (Math.min(box.getXSpan(), box.getZSpan()) & 1) == 1;
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(randomSource, odd ? LichTowerPieces.GALLERY_ROOF_ODD : LichTowerPieces.GALLERY_ROOF_EVEN);
	}

	@Nullable
	public static ResourceLocation rollRandomMobBridge(RandomSource randomSource) {
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(randomSource, LichTowerPieces.MOB_BRIDGE);
	}

	@Nullable
	public static ResourceLocation rollRandomCover(RandomSource randomSource) {
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(randomSource, LichTowerPieces.DOOR_STOPPER);
	}

	@Nullable
	public static ResourceLocation rollRandomDecor(RandomSource randomSource, boolean inCentralTower) {
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(randomSource, inCentralTower ? LichTowerPieces.CENTER_DECOR : LichTowerPieces.ROOM_DECOR);
	}

	public static Iterable<ResourceLocation> shuffledCenterBridges(RandomSource randomSource) {
		return StructureTemplateDefinitions.INSTANCE.shuffledTemplatePool(randomSource, LichTowerPieces.BRIDGE_FROM_CENTRAL);
	}

	public static Iterable<ResourceLocation> shuffledRoomBridges(RandomSource randomSource) {
		return StructureTemplateDefinitions.INSTANCE.shuffledTemplatePool(randomSource, LichTowerPieces.ROOM_BRIDGE);
	}

	public static Iterable<ResourceLocation> shuffledEndBridges(RandomSource randomSource) {
		return StructureTemplateDefinitions.INSTANCE.shuffledTemplatePool(randomSource, LichTowerPieces.END_BRIDGE);
	}

	public static Iterable<ResourceLocation> shuffledRoofs(RandomSource randomSource, int size, boolean sideRoof) {
		ResourceLocation pool = switch (size) {
			case 0 -> sideRoof ? LichTowerPieces.ROOM_3_SIDE_ROOF : LichTowerPieces.ROOM_3_ROOF;
			case 1 -> sideRoof ? LichTowerPieces.ROOM_5_SIDE_ROOF : LichTowerPieces.ROOM_5_ROOF;
			case 2 -> sideRoof ? LichTowerPieces.ROOM_7_SIDE_ROOF : LichTowerPieces.ROOM_7_ROOF;
			case 3 -> sideRoof ? LichTowerPieces.ROOM_9_SIDE_ROOF : LichTowerPieces.ROOM_9_ROOF;
			default -> null;
		};

		if (pool == null) return List.of();

		return StructureTemplateDefinitions.INSTANCE.shuffledTemplatePool(randomSource, pool);
	}

	public static Iterable<ResourceLocation> shuffledBeards(RandomSource randomSource, int size) {
		ResourceLocation pool = switch (size) {
			case 1 -> LichTowerPieces.ROOM_5_BEARD;
			case 2 -> LichTowerPieces.ROOM_7_BEARD;
			case 3 -> LichTowerPieces.ROOM_9_BEARD;
			default -> null;
		};

		if (pool == null) return List.of();

		return StructureTemplateDefinitions.INSTANCE.shuffledTemplatePool(randomSource, pool);
	}

	@Nullable
	public static ResourceLocation getTrim(RandomSource randomSource, int size) {
		ResourceLocation pool = switch (size) {
			case 1 -> LichTowerPieces.ROOM_5_TRIM;
			case 2 -> LichTowerPieces.ROOM_7_TRIM;
			case 3 -> LichTowerPieces.ROOM_9_TRIM;
			default -> null;
		};

		if (pool == null) return null;

		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(randomSource, pool);
	}

	public static Set<String> getLadderPlacementsForSize(int size) {
		return switch (size) {
			case 1 -> LichTowerPieces.ladderPlacements1;
			case 2 -> LichTowerPieces.ladderPlacements2;
			case 3 -> LichTowerPieces.ladderPlacements3;
			default -> Collections.emptySet();
		};
	}

	@Nullable
	public static ResourceLocation getRoomUpwards(RandomSource random, int size, int ladderOffset) {
		if (size > 0 && size <= 3) {
			Int2ObjectMap<ResourceLocation> roomsForSize = LichTowerPieces.ladderRooms.get(size - 1);
			ResourceLocation roomsForLadderPlacement = roomsForSize.get(ladderOffset);
			return roomsForLadderPlacement == null ? null : StructureTemplateDefinitions.INSTANCE.rollTemplatePool(random, roomsForLadderPlacement);
		}

		return null;
	}

	@Nullable
	public static ResourceLocation getFallbackRoof(RandomSource random, int size, boolean sideAttachment) {
		ResourceLocation pool = switch (size) {
			case 0 -> sideAttachment ? LichTowerPieces.ROOM_3_SIDE_ROOF_FALLBACK : LichTowerPieces.ROOM_3_ROOF_FALLBACK;
			case 1 -> sideAttachment ? LichTowerPieces.ROOM_5_SIDE_ROOF_FALLBACK : LichTowerPieces.ROOM_5_ROOF_FALLBACK;
			case 2 -> sideAttachment ? LichTowerPieces.ROOM_7_SIDE_ROOF_FALLBACK : LichTowerPieces.ROOM_7_ROOF_FALLBACK;
			case 3 -> sideAttachment ? LichTowerPieces.ROOM_9_SIDE_ROOF_FALLBACK : LichTowerPieces.ROOM_9_ROOF_FALLBACK;
			default -> null;
		};

		if (pool == null) return null;

		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(random, pool);
	}

	@Nullable
	public static ResourceLocation getFallbackBeard(RandomSource random, int size) {
		ResourceLocation pool = switch (size) {
			case 1 -> LichTowerPieces.ROOM_5_BEARD_FALLBACK;
			case 2 -> LichTowerPieces.ROOM_7_BEARD_FALLBACK;
			case 3 -> LichTowerPieces.ROOM_9_BEARD_FALLBACK;
			default -> null;
		};

		if (pool == null) return null;

		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(random, pool);
	}

	public static void addDefaultProcessors(StructurePlaceSettings settings) {
		settings.addProcessor(JigsawReplacementProcessor.INSTANCE)
			.addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK)
			.addProcessor(StoneBricksVariants.INSTANCE)
			.addProcessor(CobbleVariants.INSTANCE)
			.addProcessor(InfestBlocksProcessor.INSTANCE)
			.addProcessor(UPDATE_MARKER.get());
	}

	@Nullable
	public static ResourceLocation getKeepsakeCasketRoom(RandomSource random) {
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(random, LichTowerPieces.ROOM_9_SPECIAL);
	}

	@Nullable
	public static ResourceLocation getEnclosedCentralBridge(RandomSource random) {
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(random, LichTowerPieces.BRIDGE_FROM_CENTRAL_FALLBACK);
	}

	@Nullable
	public static ResourceLocation getDirectRoomAttachment(RandomSource random) {
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(random, LichTowerPieces.ROOM_BRIDGE_FALLBACK);
	}

	@Nullable
	public static ResourceLocation getDefaultBridgeStopper(RandomSource randomSource) {
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(randomSource, LichTowerPieces.DOOR_STOPPER_FALLBACK);
	}

	@Nullable
	public static ResourceLocation rollGrave(RandomSource randomSource) {
		return StructureTemplateDefinitions.INSTANCE.rollTemplatePool(randomSource, LichTowerPieces.YARD_GRAVE);
	}

	public static Direction directionOrElse(String name, Direction orElse) {
		for (Direction direction : Direction.values()) {
			if (direction.getName().equalsIgnoreCase(name)) {
				return direction;
			}
		}

		return orElse;
	}

	public static ResourceLocation resourceLocationFromLabel(String label) {
		int separator = label.indexOf('.');
		if (separator >= 0) {
			return new ResourceLocation(label.substring(0, separator), label.substring(separator + 1));
		}

		return new ResourceLocation(label);
	}

	public static int adjustForTerrain(Structure.GenerationContext context, int xInCenterChunk, int zInCenterChunk, int radiusFromCenterChunk, int gridLength) {
		int chunkOriginX = xInCenterChunk & ~0b1111;
		int chunkOriginZ = zInCenterChunk & ~0b1111;

		return adjustForTerrain(context, chunkOriginX - radiusFromCenterChunk, chunkOriginZ - radiusFromCenterChunk, chunkOriginX + 15 + radiusFromCenterChunk, chunkOriginZ + 15 + radiusFromCenterChunk, gridLength);
	}

	public static int adjustForTerrain(Structure.GenerationContext context, int xMin, int zMin, int xMax, int zMax, int gridLength) {
		int subDivisions = gridLength - 1;
		IntList heights = new IntArrayList(gridLength * gridLength);

		for (int zStep = 0; zStep <= subDivisions; zStep++) {
			int zPos = Mth.lerpInt((float) zStep / subDivisions, zMin, zMax);
			for (int xStep = 0; xStep <= subDivisions; xStep++) {
				int xPos = Mth.lerpInt((float) xStep / subDivisions, xMin, xMax);

				heights.add(context.chunkGenerator().getFirstOccupiedHeight(xPos, zPos, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState()));
			}
		}

		heights.sort((a, b) -> Integer.compare(b, a));

		double weightedSum = 0;
		double totalWeight = 0;
		for (int i = 0; i < heights.size(); i++) {
			double weight = i + 1;
			weightedSum += weight * heights.getInt(i);
			totalWeight += weight;
		}

		return (int) Math.round(weightedSum / totalWeight);
	}

	public static void setHangingDirection(net.minecraft.world.entity.decoration.HangingEntity entity, Direction direction) {
		try {
			net.minecraftforge.fml.util.ObfuscationReflectionHelper
				.findMethod(net.minecraft.world.entity.decoration.HangingEntity.class, "setDirection", Direction.class)
				.invoke(entity, direction);
		} catch (ReflectiveOperationException ignored) {
		}
	}

	public static boolean tryHangPainting(WorldGenLevel level, BlockPos pos, Direction direction, @Nullable ResourceKey<PaintingVariant> variant) {
		if (variant == null) return false;

		Painting painting = EntityType.PAINTING.create(level.getLevel());
		if (painting == null) return false;

		Holder.Reference<PaintingVariant> holder = level.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT).getHolderOrThrow(variant);
		setHangingDirection(painting, direction);
		painting.setVariant(holder);
		painting.moveTo(pos, painting.getYRot(), painting.getXRot());

		return level.addFreshEntity(painting);
	}

	public static List<ResourceKey<PaintingVariant>> paintingsOfSizeOrSmaller(WorldGenLevel level, int maxWidth, int maxHeight) {
		Registry<PaintingVariant> registry = level.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT);
		List<ResourceKey<PaintingVariant>> result = new java.util.ArrayList<>();

		registry.holders().forEach(holder -> {
			if (!holder.is(PaintingVariantTags.PLACEABLE)) {
				return;
			}
			PaintingVariant variant = holder.value();
			if (variant.getWidth() <= maxWidth && variant.getHeight() <= maxHeight) {
				holder.unwrapKey().ifPresent(result::add);
			}
		});

		return result;
	}
}
