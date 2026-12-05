package github.gold_block.world.structure;

import github.gold_block.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import twilightforest.util.EntityUtil;
import twilightforest.util.RotationUtil;
import twilightforest.util.TFStructureHelper;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class LichTowerDataMarkers {

    private static final ResourceLocation TOWER_ROOM =
            new ResourceLocation("twilightforest", "chests/tower_room");
    private static final ResourceLocation TOWER_LIBRARY =
            new ResourceLocation("twilightforest", "chests/tower_library");

    private static final Map<String, ResourceLocation> LOOT = Map.of(
            "room", TOWER_ROOM,
            "jar", TOWER_ROOM,
            "potion", TOWER_ROOM,
            "enchanting", TOWER_ROOM,
            "library", TOWER_LIBRARY);

    private static final List<String> CANDLE_COLORS = List.of(
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");

    private LichTowerDataMarkers() {
    }

    public static void process(WorldGenLevel level, StructureTemplate template, StructurePlaceSettings settings,
                               BlockPos origin, ResourceLocation templateId, BoundingBox clip,
                               RandomSource random, ChunkGenerator generator, boolean chestSide) {
        for (StructureTemplate.StructureBlockInfo info : template
                .filterBlocks(origin, settings, Blocks.STRUCTURE_BLOCK)) {
            CompoundTag nbt = info.nbt();
            if (nbt == null || !"DATA".equals(nbt.getString("mode"))) {
                continue;
            }
            if (clip != null && !clip.isInside(info.pos())) {
                continue;
            }
            handle(level, info.pos(), nbt.getString("metadata"), settings.getRotation(),
                    templateId, random, generator, chestSide);
        }
    }

    private static void handle(WorldGenLevel level, BlockPos pos, String label, Rotation placeRotation,
                               ResourceLocation templateId, RandomSource random,
                               ChunkGenerator generator, boolean chestSide) {
        if (label.isEmpty()) {
            return;
        }
        String[] paintingParts = label.split(":");
        if (paintingParts.length == 3 && isDirection(paintingParts[0])
                && isNumeric(paintingParts[1]) && isNumeric(paintingParts[2])) {
            placePainting(level, pos, label, placeRotation, templateId, random);
            return;
        }
        if ("painting".equals(label)) {
            placeGalleryPainting(level, pos, placeRotation, random);
            return;
        }
        if ("sapling".equals(label) || "tree".equals(label)) {
            level.removeBlock(pos, false);
            putPlant(level, pos, generator, random, label.equals("tree"));
            return;
        }
        if (label.startsWith("chest_a") || label.startsWith("chest_b")) {
            boolean first = label.startsWith("chest_a");
            if (first == chestSide) {
                level.removeBlock(pos, false);
                Rotation dataRotation = dataRotation(label);
                putChest(level, pos, TOWER_ROOM, placeRotation.getRotated(dataRotation), random);
                level.setBlock(pos.below(), tf("canopy_planks").defaultBlockState(), 2);
            }
            return;
        }
        String[] candle = label.split(":");
        if (candle.length == 2 && "candle".equals(candle[0]) && isNumeric(candle[1])) {
            putBaseCandle(level, pos, Integer.parseInt(candle[1]), random);
            return;
        }
        handleVariation(level, pos, label, placeRotation, random, generator);
    }

    private static void placePainting(WorldGenLevel level, BlockPos pos, String label, Rotation placeRotation,
                                      ResourceLocation templateId, RandomSource random) {
        int rarity = templateId.getPath().contains("tower_boss") ? 3 : 10;
        if (random.nextInt(rarity) != 0) {
            return;
        }
        String[] parts = label.split(":");
        Direction direction = Direction.byName(parts[0]);
        if (direction == null || direction.getAxis().isVertical()) {
            return;
        }
        int width = Integer.parseInt(parts[1]);
        int height = Integer.parseInt(parts[2]);
        ResourceKey<PaintingVariant> variant = EntityUtil.getPaintingOfSize(random, width, height, false);
        if (variant != null) {
            EntityUtil.tryHangPainting(level, pos, placeRotation.rotate(direction), variant);
        }
    }

    private static void placeGalleryPainting(WorldGenLevel level, BlockPos pos, Rotation placeRotation,
                                             RandomSource random) {
        level.removeBlock(pos, false);
        ResourceKey<PaintingVariant> variant = EntityUtil.getPaintingOfSize(random, 2, 2, false);
        if (variant != null) {
            EntityUtil.tryHangPainting(level, pos, placeRotation.rotate(Direction.SOUTH), variant);
        }
    }

    private static void putPlant(WorldGenLevel level, BlockPos pos, ChunkGenerator generator,
                                 RandomSource random, boolean tree) {
        if (tree) {
            try {
                ResourceKey<ConfiguredFeature<?, ?>> key = TFStructureHelper.randomTree(random.nextInt(4));
                ConfiguredFeature<?, ?> feature = level.registryAccess()
                        .registryOrThrow(Registries.CONFIGURED_FEATURE).get(key);
                if (feature != null && feature.place(level, generator, random, pos)) {
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        level.setBlock(pos, TFStructureHelper.randomPlant(random.nextInt(6)), 2);
    }

    private static void putBaseCandle(WorldGenLevel level, BlockPos pos, int mark, RandomSource random) {
        level.removeBlock(pos, false);
        boolean major = mark == 2;
        if (!major && random.nextInt(3) != 0) {
            return;
        }
        int count = major ? 3 : 1 + random.nextInt(2);
        level.setBlock(pos, Blocks.CANDLE.defaultBlockState()
                .setValue(CandleBlock.LIT, true).setValue(CandleBlock.CANDLES, count), 3);
    }

    private static void handleVariation(WorldGenLevel level, BlockPos pos, String label, Rotation placeRotation,
                                        RandomSource random, ChunkGenerator generator) {
        String[] modified = label.split(">");
        String variety = modified.length == 2 ? modified[1] : label;
        if (modified.length == 2) {
            String prefix = modified[0];
            if (prefix.startsWith("rope") || prefix.startsWith("chain")) {
                boolean rope = prefix.startsWith("rope");
                String tail = prefix.substring(rope ? 4 : 5);
                String[] chance = tail.split("%");
                int length = parseRange(chance[chance.length - 1], random, 1, 2);
                if (length > 0) {
                    BlockState binding = rope ? ModBlocks.ROPE.get().defaultBlockState()
                            : Blocks.CHAIN.defaultBlockState();
                    for (int i = 0; i < length; i++) {
                        level.setBlock(pos.below(i), binding, 2);
                    }
                    pos = pos.below(length);
                }
            } else if (prefix.equals("pedestal")) {
                level.setBlock(pos, tf("twisted_stone_pillar").defaultBlockState(), 2);
                pos = pos.above();
            } else if (prefix.equals("below")) {
                pos = pos.below();
            }
        }
        String[] directionSplit = variety.split("@");
        if (directionSplit.length == 0) {
            return;
        }
        Rotation dataRotation = directionSplit.length == 1
                ? Rotation.CLOCKWISE_180
                : dataRotation(directionSplit[1]);
        String[] permutations = directionSplit[0].split("\\|");
        if (permutations.length == 0) {
            return;
        }
        String chosen = permutations[random.nextInt(permutations.length)];
        String[] parameters = chosen.split(":");
        if (parameters.length == 0) {
            return;
        }
        level.removeBlock(pos, false);
        handleParams(level, pos, parameters, placeRotation.getRotated(dataRotation), random);
    }

    private static void handleParams(WorldGenLevel level, BlockPos pos, String[] params, Rotation stateRotation,
                                     RandomSource random) {
        String key = params[0];
        switch (key) {
            case "air", "empty" -> {
            }
            case "bookshelf" -> set(level, pos, Blocks.BOOKSHELF, stateRotation);
            case "canopy_shelf", "canopy_bookshelf", "chiseled_canopy_shelf" ->
                    set(level, pos, tf("canopy_bookshelf"), stateRotation);
            case "stone_brick_slab" -> set(level, pos, Blocks.STONE_BRICK_SLAB, stateRotation);
            case "lava" -> set(level, pos, Blocks.LAVA, stateRotation);
            case "water" -> set(level, pos, Blocks.WATER, stateRotation);
            case "firefly_jar", "mason_jar" -> set(level, pos, tf("firefly_jar"), stateRotation);
            case "terrorcotta_arcs" -> set(level, pos, ModBlocks.TERRORCOTTA_ARCS.get(), stateRotation);
            case "canopy_slab" -> set(level, pos, tf("canopy_slab"), stateRotation);
            case "canopy_stairs" -> set(level, pos, tf("canopy_stairs"), stateRotation);
            case "creeper_head" -> putHead(level, pos, params, Blocks.CREEPER_HEAD, stateRotation, random);
            case "skeleton_skull" -> putHead(level, pos, params, Blocks.SKELETON_SKULL, stateRotation, random);
            case "wither_skull" ->
                    putHead(level, pos, params, Blocks.WITHER_SKELETON_SKULL, stateRotation, random);
            case "zombie_head" -> putHead(level, pos, params, Blocks.ZOMBIE_HEAD, stateRotation, random);
            case "skeleton_candle" -> putHeadCandles(level, pos, params,
                    tf("skeleton_skull_candle"), stateRotation, random);
            case "zombie_candle" -> putHeadCandles(level, pos, params,
                    tf("zombie_skull_candle"), stateRotation, random);
            case "wither_candle" -> putHeadCandles(level, pos, params,
                    tf("wither_skeleton_skull_candle"), stateRotation, random);
            case "creeper_candle" -> putHeadCandles(level, pos, params,
                    tf("creeper_skull_candle"), stateRotation, random);
            case "spawner" -> putSpawner(level, pos, Blocks.SPAWNER, params, random);
            case "sinister_spawner" -> putSpawner(level, pos,
                    ModBlocks.SINISTER_SPAWNER.get(), params, random);
            case "brewing_stand" -> level.setBlock(pos, Blocks.BREWING_STAND.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.BrewingStandBlock.HAS_BOTTLE[0], true)
                    .setValue(net.minecraft.world.level.block.BrewingStandBlock.HAS_BOTTLE[1], true)
                    .setValue(net.minecraft.world.level.block.BrewingStandBlock.HAS_BOTTLE[2], true), 2);
            case "lectern", "empty_lectern" -> set(level, pos, Blocks.LECTERN, stateRotation);
            case "candled_lectern" -> {
                if (random.nextInt(4) == 0) {
                    putHeadCandles(level, pos.above(), params, tf("skeleton_skull_candle"),
                            stateRotation, random);
                } else {
                    putCandles(level, pos.above(), params, Blocks.CANDLE, random);
                }
                set(level, pos, Blocks.LECTERN, stateRotation);
            }
            case "chest" -> putChest(level, pos, loot(params), stateRotation, random);
            case "trapped_chest" -> {
                level.setBlock(pos, Blocks.TRAPPED_CHEST.defaultBlockState().rotate(stateRotation), 2);
                assignLoot(level, pos, loot(params), random);
            }
            case "candle", "candles" -> putCandles(level, pos, params, Blocks.CANDLE, random);
            case "water_cauldron" -> putCauldron(level, pos, params, random);
            case "zombie_trap" -> setPost(level, pos, "CAPPED");
            case "wrought_iron_post" -> setPost(level, pos, "POST");
            default -> {
                if (CANDLE_COLORS.contains(key.replace("_candle", "")) && key.endsWith("_candle")) {
                    putCandles(level, pos, params,
                            vanilla(key.replace("_candle", "") + "_candle"), random);
                    return;
                }
                Block block = blockFromLabel(key);
                if (block != null && block != Blocks.AIR) {
                    level.setBlock(pos, block.defaultBlockState().rotate(stateRotation), 2);
                }
            }
        }
    }

    private static void set(WorldGenLevel level, BlockPos pos, Block block, Rotation rotation) {
        level.setBlock(pos, block.defaultBlockState().rotate(rotation), 2);
    }

    private static void putCandles(WorldGenLevel level, BlockPos pos, String[] params, Block candle,
                                   RandomSource random) {
        int amount = Math.min(4, params.length == 2 ? parseRange(params[1], random, 1, 3)
                : random.nextIntBetweenInclusive(1, 3));
        if (amount <= 0) {
            return;
        }
        level.setBlock(pos, candle.defaultBlockState()
                .setValue(CandleBlock.LIT, true).setValue(CandleBlock.CANDLES, amount), 2);
    }

    private static void putCauldron(WorldGenLevel level, BlockPos pos, String[] params, RandomSource random) {
        int amount = Math.min(3, params.length == 2 ? parseRange(params[1], random, 1, 3)
                : random.nextIntBetweenInclusive(1, 3));
        level.setBlock(pos, amount <= 0 ? Blocks.CAULDRON.defaultBlockState()
                : Blocks.WATER_CAULDRON.defaultBlockState()
                .setValue(BlockStateProperties.LEVEL_CAULDRON, amount), 2);
    }

    private static void putHead(WorldGenLevel level, BlockPos pos, String[] params, Block head,
                                Rotation stateRotation, RandomSource random) {
        int rotation = params.length >= 2 ? headRotation(params[1], random)
                : random.nextIntBetweenInclusive(0, 15);
        level.setBlock(pos, head.defaultBlockState()
                .setValue(BlockStateProperties.ROTATION_16, rotation)
                .rotate(stateRotation), 2);
    }

    private static void putHeadCandles(WorldGenLevel level, BlockPos pos, String[] params, Block head,
                                       Rotation stateRotation, RandomSource random) {
        if (head == Blocks.AIR) {
            return;
        }
        int amount = Math.min(4, params.length >= 2 ? parseRange(params[1], random, 1, 3)
                : random.nextIntBetweenInclusive(1, 3));
        if (amount <= 0) {
            return;
        }
        int rotation = params.length >= 3 ? headRotation(params[2], random)
                : random.nextIntBetweenInclusive(0, 15);
        BlockState state = head.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.ROTATION_16)) {
            state = state.setValue(BlockStateProperties.ROTATION_16, rotation);
        }
        level.setBlock(pos, lightCandles(state).rotate(stateRotation), 2);
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity != null) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("CandleAmount", amount);
            tag.putInt("CandleColor", 0);
            entity.load(tag);
            entity.setChanged();
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState lightCandles(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property.getName().equals("lighting") && property instanceof EnumProperty enumProperty) {
                for (Object candidate : enumProperty.getPossibleValues()) {
                    if (candidate instanceof Enum<?> value && value.name().equalsIgnoreCase("NORMAL")) {
                        return state.setValue(enumProperty, (Enum) value);
                    }
                }
                break;
            }
        }
        return state;
    }

    private static void putChest(WorldGenLevel level, BlockPos pos, ResourceLocation loot,
                                 Rotation stateRotation, RandomSource random) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState().rotate(stateRotation), 2);
        assignLoot(level, pos, loot, random);
        if (level.getBlockState(pos.above()).is(tf("canopy_bookshelf"))) {
            level.setBlock(pos.above(), tf("canopy_slab").defaultBlockState(), 2);
        }
    }

    private static void assignLoot(WorldGenLevel level, BlockPos pos, ResourceLocation loot,
                                   RandomSource random) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(loot, random.nextLong());
        }
    }

    private static void putSpawner(WorldGenLevel level, BlockPos pos, Block block, String[] params,
                                   RandomSource random) {
        level.setBlock(pos, block.defaultBlockState(), 2);
        EntityType<?> type = pickMob(params, random);
        if (type == null) {
            return;
        }
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity == null) {
            return;
        }
        CompoundTag spawn = new CompoundTag();
        spawn.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
        CompoundTag tag = new CompoundTag();
        tag.put("SpawnData", spawn);
        entity.load(tag);
    }

    private static EntityType<?> pickMob(String[] params, RandomSource random) {
        if (params.length >= 2) {
            String[] monsters = params[1].split(",");
            String pick = monsters[random.nextInt(monsters.length)];
            if (!pick.isEmpty()) {
                EntityType<?> type = EntityType.byString(pick.contains(":") ? pick : "minecraft:" + pick)
                        .orElse(null);
                if (type == null) {
                    type = ForgeRegistries.ENTITY_TYPES.getValue(
                            new ResourceLocation("twilightforest", pick));
                }
                if (type != null) {
                    return type;
                }
            }
        }
        return switch (random.nextInt(6)) {
            case 0 -> EntityType.SKELETON;
            case 1 -> EntityType.SPIDER;
            case 2 -> EntityType.CAVE_SPIDER;
            case 3 -> ForgeRegistries.ENTITY_TYPES.getValue(
                    new ResourceLocation("twilightforest", "hedge_spider"));
            case 4 -> ForgeRegistries.ENTITY_TYPES.getValue(
                    new ResourceLocation("twilightforest", "swarm_spider"));
            default -> EntityType.ZOMBIE;
        };
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void setPost(WorldGenLevel level, BlockPos pos, String value) {
        BlockState state = tf("wrought_iron_fence").defaultBlockState();
        for (Property<?> property : state.getProperties()) {
            if (property.getName().equals("post") && property instanceof EnumProperty enumProperty) {
                for (Object candidate : enumProperty.getPossibleValues()) {
                    if (((Enum) candidate).name().equalsIgnoreCase(value)) {
                        state = state.setValue(enumProperty, (Enum) candidate);
                        break;
                    }
                }
                break;
            }
        }
        level.setBlock(pos, state, 2);
    }

    private static ResourceLocation loot(String[] params) {
        return params.length == 2
                ? LOOT.getOrDefault(params[1], TOWER_ROOM)
                : TOWER_ROOM;
    }

    private static Rotation dataRotation(String label) {
        String[] split = label.split("@");
        if (split.length < 2) {
            return Rotation.CLOCKWISE_180;
        }
        Direction direction = Direction.byName(split[1].toLowerCase(Locale.ROOT));
        return direction == null ? Rotation.CLOCKWISE_180
                : RotationUtil.getRelativeRotation(Direction.NORTH, direction);
    }

    private static int parseRange(String label, RandomSource random, int defaultMin, int defaultMax) {
        String[] range = label.split("-");
        if (range.length == 1 && isNumeric(range[0])) {
            return Integer.parseInt(range[0]);
        }
        if (range.length == 2 && isNumeric(range[0]) && isNumeric(range[1])) {
            return random.nextIntBetweenInclusive(Integer.parseInt(range[0]), Integer.parseInt(range[1]));
        }
        return random.nextIntBetweenInclusive(defaultMin, defaultMax);
    }

    private static int headRotation(String label, RandomSource random) {
        String[] range = label.split("\\+");
        if (range.length == 1 && isNumeric(range[0])) {
            return Integer.parseInt(range[0]);
        }
        if (range.length == 2 && isNumeric(range[0]) && isNumeric(range[1])) {
            int src = Integer.parseInt(range[0]);
            int extra = Integer.parseInt(range[1]);
            return Math.floorMod(random.nextIntBetweenInclusive(src, src + extra), 16);
        }
        return random.nextIntBetweenInclusive(0, 15);
    }

    private static boolean isNumeric(String value) {
        if (value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isDirection(String value) {
        return "north".equals(value) || "south".equals(value)
                || "east".equals(value) || "west".equals(value);
    }

    private static Block blockFromLabel(String label) {
        String id = label.contains(".") ? label.replace('.', ':') : "minecraft:" + label;
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
    }

    private static Block tf(String name) {
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("twilightforest", name));
        return block == null ? Blocks.AIR : block;
    }

    private static Block vanilla(String name) {
        return BuiltInRegistries.BLOCK.get(new ResourceLocation(name));
    }
}
