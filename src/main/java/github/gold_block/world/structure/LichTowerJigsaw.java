package github.gold_block.world.structure;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.slf4j.Logger;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class LichTowerJigsaw {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String NS = "twilight_dusk";
    private static final String POOL_DIR = "twilight/template_definition/";

    private static final String VESTIBULE = "twilightforest:lich_tower/vestibule";
    private static final String TOWER_BASE = "twilightforest:lich_tower/tower_base";
    private static final String TOWER_BELOW = "twilightforest:lich_tower/tower_below";
    private static final String TOWER_ABOVE = "twilightforest:lich_tower/tower_above";
    private static final String TOWER_TRIM = "twilightforest:lich_tower/tower_trim";
    private static final String BRIDGE = "twilightforest:lich_tower/bridge";
    private static final String BRIDGE_CENTER = "twilightforest:lich_tower/bridge_center";
    private static final String ROOM = "twilightforest:lich_tower/room";
    private static final String ROOF = "twilightforest:lich_tower/roof";
    private static final String BEARD = "twilightforest:lich_tower/beard";
    private static final String DECOR = "twilightforest:lich_tower/decor";
    private static final String MOB_BRIDGE = "twilightforest:mob_bridge";
    private static final String SHELF = "twilightforest:shelf";
    private static final String FENCE_SOURCE = "twilightforest:lich_tower/fence_source";
    private static final String FENCE_LEFT = "twilightforest:lich_tower/fence_edge_left";
    private static final String FENCE_RIGHT = "twilightforest:lich_tower/fence_edge_right";
    private static final String GRAVE = "twilightforest:lich_tower/grave";
    private static final String PATH = "twilightforest:lich_tower/path";

    public static final class Placement {
        public final ResourceLocation template;
        public final BlockPos origin;
        public final Rotation rotation;
        public final BlockPos pivot;
        public final BoundingBox box;

        Placement(ResourceLocation template, BlockPos origin, Rotation rotation, BlockPos pivot, BoundingBox box) {
            this.template = template;
            this.origin = origin;
            this.rotation = rotation;
            this.pivot = pivot;
            this.box = box;
        }
    }

    public static final class YardPatch {
        public final BoundingBox box;
        public final float feather;
        public final Direction direction;
        public final boolean motley;
        public final float scale;
        public final float offset;

        YardPatch(BoundingBox box, float feather, Direction direction, boolean motley, float scale, float offset) {
            this.box = box;
            this.feather = feather;
            this.direction = direction;
            this.motley = motley;
            this.scale = scale;
            this.offset = offset;
        }
    }

    public static final class Yard {
        public final List<YardPatch> patches;
        public final BoundingBox lightBox;
        public final Direction.Axis lightAxis;
        public final List<BoundingBox> graves;

        Yard(List<YardPatch> patches, BoundingBox lightBox, Direction.Axis lightAxis, List<BoundingBox> graves) {
            this.patches = patches;
            this.lightBox = lightBox;
            this.lightAxis = lightAxis;
            this.graves = graves;
        }
    }

    private static final class Jig {
        final int priority;
        final FrontAndTop orientation;
        final BlockPos pos;
        final String name;
        final String target;

        Jig(int priority, FrontAndTop orientation, BlockPos pos, String name, String target) {
            this.priority = priority;
            this.orientation = orientation;
            this.pos = pos;
            this.name = name;
            this.target = target;
        }
    }

    private static final class Junction {
        final ResourceLocation template;
        final BlockPos origin;
        final Rotation rotation;
        final BlockPos pivot;
        final List<Jig> spare;

        Junction(ResourceLocation template, BlockPos origin, Rotation rotation, BlockPos pivot, List<Jig> spare) {
            this.template = template;
            this.origin = origin;
            this.rotation = rotation;
            this.pivot = pivot;
            this.spare = spare;
        }
    }

    private final StructureTemplateManager templates;
    private final RandomSource random;
    private final Map<ResourceLocation, SimpleWeightedRandomList<ResourceLocation>> pools = new HashMap<>();
    private final List<Placement> placements = new ArrayList<>();
    private final List<BoundingBox> collision = new ArrayList<>();
    private final List<BoundingBox> graveBoxes = new ArrayList<>();
    private Yard yard;
    private int maxDepth = 0;

    private LichTowerJigsaw(StructureTemplateManager templates, ResourceManager resources, long seed) {
        this.templates = templates;
        this.random = RandomSource.create(seed);
        loadPools(resources);
    }

    public static Result build(StructureTemplateManager templates, ResourceManager resources, BlockPos origin, long seed) {
        LichTowerJigsaw generator = new LichTowerJigsaw(templates, resources, seed);
        generator.generate(origin);
        return new Result(generator.placements, generator.pools.size(), generator.maxDepth, generator.yard);
    }

    public static final class Result {
        public final List<Placement> placements;
        public final int poolCount;
        public final int maxDepth;
        public final Yard yard;

        Result(List<Placement> placements, int poolCount, int maxDepth, Yard yard) {
            this.placements = placements;
            this.poolCount = poolCount;
            this.maxDepth = maxDepth;
            this.yard = yard;
        }
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation(NS, "lich_tower/" + path);
    }

    private void loadPools(ResourceManager resources) {
        if (resources == null) {
            return;
        }
        try {
            Map<ResourceLocation, SimpleWeightedRandomList.Builder<ResourceLocation>> raw = new HashMap<>();
            for (Map.Entry<ResourceLocation, Resource> entry : resources
                    .listResources("twilight/template_definition", rl -> rl.getPath().endsWith(".json")).entrySet()) {
                String path = entry.getKey().getPath();
                if (!path.startsWith(POOL_DIR)) {
                    continue;
                }
                String rel = path.substring(POOL_DIR.length(), path.length() - 5);
                ResourceLocation templateId = new ResourceLocation(NS, rel);
                try (InputStreamReader reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                    JsonElement element = JsonParser.parseReader(reader);
                    if (!element.isJsonObject()) {
                        continue;
                    }
                    JsonObject object = element.getAsJsonObject();
                    for (Map.Entry<String, JsonElement> poolEntry : object.entrySet()) {
                        ResourceLocation poolId = new ResourceLocation(poolEntry.getKey());
                        int weight = poolEntry.getValue().getAsInt();
                        raw.computeIfAbsent(poolId, key -> SimpleWeightedRandomList.<ResourceLocation>builder())
                                .add(templateId, weight);
                    }
                }
            }
            for (Map.Entry<ResourceLocation, SimpleWeightedRandomList.Builder<ResourceLocation>> entry : raw.entrySet()) {
                pools.put(entry.getKey(), entry.getValue().build());
            }
        } catch (Exception ex) {
            LOGGER.warn("[TwilightDusk] failed loading lich tower template pools", ex);
        }
    }

    private ResourceLocation roll(String poolPath) {
        SimpleWeightedRandomList<ResourceLocation> pool = pools.get(id(poolPath));
        return pool == null ? null : pool.getRandomValue(random).orElse(null);
    }

    private List<ResourceLocation> shuffled(String poolPath) {
        SimpleWeightedRandomList<ResourceLocation> pool = pools.get(id(poolPath));
        if (pool == null) {
            return List.of();
        }
        List<ResourceLocation> list = new ArrayList<>();
        int size = pool.unwrap().size();
        for (int i = 0; i < size * 8; i++) {
            java.util.Optional<ResourceLocation> value = pool.getRandomValue(random);
            if (value.isPresent() && !list.contains(value.get())) {
                list.add(value.get());
            }
        }
        shuffle(list);
        return list;
    }

    private void shuffle(List<?> list) {
        for (int i = list.size() - 1; i > 0; i--) {
            java.util.Collections.swap(list, i, random.nextInt(i + 1));
        }
    }

    private List<Jig> readJigsaws(ResourceLocation template) {
        Optional<StructureTemplate> found = templates.get(template);
        if (found.isEmpty()) {
            return List.of();
        }
        List<Jig> list = new ArrayList<>();
        for (StructureTemplate.StructureBlockInfo info : found.get()
                .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)) {
            CompoundTag nbt = info.nbt();
            list.add(new Jig(
                    nbt == null ? 0 : nbt.getInt("selection_priority"),
                    info.state().getValue(JigsawBlock.ORIENTATION),
                    info.pos(),
                    nbt == null ? "" : nbt.getString("name"),
                    nbt == null ? "" : nbt.getString("target")));
        }
        shuffle(list);
        list.sort(Comparator.comparingInt((Jig j) -> j.priority).reversed());
        return list;
    }

    private static boolean alignable(Direction source, Direction target) {
        Direction.Plane plane = source.getAxis().getPlane();
        boolean matches = plane == target.getAxis().getPlane();
        return plane == Direction.Plane.VERTICAL ? matches && source.getOpposite() == target : matches;
    }

    private static boolean canRearrange(FrontAndTop source, FrontAndTop other) {
        return alignable(source.front(), other.front()) && alignable(source.top().getOpposite(), other.top());
    }

    private static Rotation relativeRotation(Direction original, Direction destination) {
        if (original == destination) {
            return Rotation.NONE;
        }
        if (original == Direction.SOUTH) {
            if (destination == Direction.NORTH) return Rotation.CLOCKWISE_180;
            if (destination == Direction.WEST) return Rotation.CLOCKWISE_90;
            if (destination == Direction.EAST) return Rotation.COUNTERCLOCKWISE_90;
        } else if (original == Direction.EAST) {
            if (destination == Direction.WEST) return Rotation.CLOCKWISE_180;
            if (destination == Direction.SOUTH) return Rotation.CLOCKWISE_90;
            if (destination == Direction.NORTH) return Rotation.COUNTERCLOCKWISE_90;
        } else if (original == Direction.WEST) {
            if (destination == Direction.EAST) return Rotation.CLOCKWISE_180;
            if (destination == Direction.NORTH) return Rotation.CLOCKWISE_90;
            if (destination == Direction.SOUTH) return Rotation.COUNTERCLOCKWISE_90;
        } else if (original == Direction.NORTH) {
            if (destination == Direction.SOUTH) return Rotation.CLOCKWISE_180;
            if (destination == Direction.EAST) return Rotation.CLOCKWISE_90;
            if (destination == Direction.WEST) return Rotation.COUNTERCLOCKWISE_90;
        }
        return Rotation.NONE;
    }

    private static FrontAndTop rotate(FrontAndTop orientation, Rotation rotation) {
        return FrontAndTop.fromFrontAndTop(rotation.rotate(orientation.front()), rotation.rotate(orientation.top()));
    }

    private Junction pick(BlockPos parentOrigin, BlockPos sourcePos, FrontAndTop sourceOrientation,
                          ResourceLocation childTemplate, String label) {
        return pick(parentOrigin, sourcePos, sourceOrientation, childTemplate, label, Rotation.NONE);
    }

    private Junction pick(BlockPos parentOrigin, BlockPos sourcePos, FrontAndTop sourceOrientation,
                          ResourceLocation childTemplate, String label, Rotation forcedRotation) {
        if (childTemplate == null) {
            return null;
        }
        List<Jig> candidates = readJigsaws(childTemplate);
        Jig seed = null;
        for (int i = 0; i < candidates.size(); i++) {
            Jig candidate = candidates.get(i);
            if (label.equals(candidate.name) && canRearrange(sourceOrientation, candidate.orientation)) {
                seed = candidate;
                candidates.remove(i);
                break;
            }
        }
        if (seed == null) {
            return null;
        }
        Direction sourceFront = sourceOrientation.front();
        boolean vertical = sourceFront.getAxis().isVertical();
        Rotation rotation = vertical
                ? relativeRotation(seed.orientation.top(), sourceOrientation.top())
                : relativeRotation(seed.orientation.front().getOpposite(), sourceFront);
        if (forcedRotation != Rotation.NONE) {
            rotation = forcedRotation.getRotated(rotation);
        }
        BlockPos placePos = parentOrigin.offset(sourcePos).relative(sourceFront).subtract(seed.pos);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setMirror(Mirror.NONE).setRotation(rotation).setRotationPivot(seed.pos);
        List<Jig> spare = new ArrayList<>();
        for (Jig candidate : candidates) {
            spare.add(new Jig(candidate.priority, rotate(candidate.orientation, rotation),
                    StructureTemplate.calculateRelativePosition(settings, candidate.pos),
                    candidate.name, candidate.target));
        }
        return new Junction(childTemplate, placePos, rotation, seed.pos, spare);
    }

    private BoundingBox boxOf(Junction junction) {
        Optional<StructureTemplate> found = templates.get(junction.template);
        if (found.isEmpty()) {
            return BoundingBox.fromCorners(junction.origin, junction.origin);
        }
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setMirror(Mirror.NONE).setRotation(junction.rotation).setRotationPivot(junction.pivot);
        return found.get().getBoundingBox(settings, junction.origin);
    }

    private boolean collidesBox(BoundingBox box, int inset) {
        BoundingBox inner = new BoundingBox(box.minX() + inset, box.minY() + inset, box.minZ() + inset,
                box.maxX() - inset, box.maxY() - inset, box.maxZ() - inset);
        for (BoundingBox other : collision) {
            if (other.intersects(inner)) {
                return true;
            }
        }
        return false;
    }

    private boolean collides(Junction junction, int inset) {
        return collidesBox(boxOf(junction), inset);
    }

    private void place(Junction junction) {
        BoundingBox box = boxOf(junction);
        placements.add(new Placement(junction.template, junction.origin, junction.rotation, junction.pivot, box));
        collision.add(box);
    }

    private static Jig first(List<Jig> list, String name) {
        for (Jig jig : list) {
            if (name.equals(jig.name)) {
                return jig;
            }
        }
        return null;
    }

    private static Jig firstTarget(List<Jig> list, String target) {
        for (Jig jig : list) {
            if (target.equals(jig.target)) {
                return jig;
            }
        }
        return null;
    }

    private static int firstTargetIndex(List<Jig> list, String target) {
        for (int i = 0; i < list.size(); i++) {
            if (target.equals(list.get(i).target)) {
                return i;
            }
        }
        return -1;
    }

    private void generate(BlockPos origin) {
        Direction direction = Rotation.getRandom(random).rotate(Direction.SOUTH);
        BlockPos start = origin.relative(direction, 24);
        FrontAndTop oriented = FrontAndTop.fromFrontAndTop(Direction.UP, direction);
        Junction foyer = pick(start, BlockPos.ZERO, oriented, id("tower_foyer"), VESTIBULE);
        if (foyer == null) {
            LOGGER.warn("[TwilightDusk] lich tower foyer junction not found, pools={}", pools.size());
            return;
        }
        place(foyer);
        processFoyer(foyer, 0);
        buildYard(foyer, direction);
    }

    private void processFoyer(Junction foyer, int depth) {
        for (int i = 0; i < foyer.spare.size(); i++) {
            Jig jig = foyer.spare.get(i);
            if (TOWER_BASE.equals(jig.target)) {
                Junction base = pick(foyer.origin, jig.pos, jig.orientation, id("tower_base"), TOWER_BASE);
                if (base != null) {
                    place(base);
                    processBase(base, depth + 1);
                }
            } else if (SHELF.equals(jig.target) && random.nextFloat() <= 0.5F) {
                Junction decor = pick(foyer.origin, jig.pos, jig.orientation, id("foyer_decor"), SHELF);
                if (decor != null) {
                    place(decor);
                }
            }
        }
    }

    private void processBase(Junction base, int depth) {
        int casketIndex = firstTargetIndex(base.spare, BRIDGE);
        for (int i = 0; i < base.spare.size(); i++) {
            Jig jig = base.spare.get(i);
            if (TOWER_BELOW.equals(jig.target)) {
                buildTower(base, jig, random.nextIntBetweenInclusive(12, 15), depth);
            } else if (BRIDGE.equals(jig.target)) {
                ResourceLocation override = i == casketIndex ? roll("9x9/special") : null;
                if (override != null || jig.pos.getY() < 6) {
                    tryRoomAndBridge(base, jig, true, 4, true, depth + 1, override);
                }
            } else if (DECOR.equals(jig.target)) {
                Junction decor = pick(base.origin, jig.pos, jig.orientation, roll("center_decor"), DECOR);
                if (decor != null) {
                    place(decor);
                }
            } else if (TOWER_TRIM.equals(jig.target)) {
                Junction trim = pick(base.origin, jig.pos, jig.orientation, id("central_trim"), TOWER_TRIM);
                if (trim != null) {
                    place(trim);
                }
            }
        }
    }

    private void buildTower(Junction base, Jig start, int segments, int depth) {
        Junction prior = base;
        BlockPos priorOffset = start.pos;
        FrontAndTop priorOrientation = start.orientation;
        int mobBridge = random.nextIntBetweenInclusive(0, 5);
        for (int stackIndex = 0; stackIndex < segments; stackIndex++) {
            Junction segment = pick(prior.origin, priorOffset, priorOrientation, id("tower_slice"), TOWER_BELOW);
            if (segment == null) {
                continue;
            }
            boolean putWings = stackIndex > segments >> 1;
            boolean putGallery = stackIndex == segments - 1;
            place(segment);
            processSegment(segment, putWings, putGallery, mobBridge == 0, depth + stackIndex + 1);
            Jig above = first(segment.spare, TOWER_ABOVE);
            if (above == null) {
                break;
            }
            prior = segment;
            priorOffset = above.pos;
            priorOrientation = above.orientation;
            mobBridge = mobBridge == 0 ? random.nextIntBetweenInclusive(2, 5) : mobBridge - 1;
        }
        Junction bossRoom = pick(prior.origin, priorOffset, priorOrientation, id("tower_boss_room"), TOWER_BELOW);
        if (bossRoom == null) {
            return;
        }
        place(bossRoom);
        Jig roofJig = firstTarget(bossRoom.spare, TOWER_BELOW);
        if (roofJig != null) {
            Junction roof = pick(bossRoom.origin, roofJig.pos, roofJig.orientation, id("tower_boss_roof"), TOWER_BELOW);
            if (roof != null) {
                place(roof);
            }
        }
        Junction boundary = pick(prior.origin, priorOffset, priorOrientation, id("tower_boss_boundary"), TOWER_BELOW);
        if (boundary != null) {
            place(boundary);
        }
    }

    private void processSegment(Junction segment, boolean wings, boolean gallery, boolean mobBridge, int depth) {
        for (int i = 0; i < segment.spare.size(); i++) {
            Jig jig = segment.spare.get(i);
            if (BRIDGE.equals(jig.target)) {
                if (!wings) {
                    continue;
                }
                if (gallery) {
                    if (i == 2 && random.nextInt(10) == 0) {
                        placeGallery(segment, jig, depth + 1);
                    }
                } else {
                    tryRoomAndBridge(segment, jig, true, 4, false, depth + 1, null);
                }
            } else if (MOB_BRIDGE.equals(jig.target) && mobBridge) {
                FrontAndTop orientation = random.nextBoolean() ? jig.orientation
                        : FrontAndTop.fromFrontAndTop(jig.orientation.front(), jig.orientation.top().getOpposite());
                Junction bridge = pick(segment.origin, jig.pos, orientation, roll("mob_bridge"), MOB_BRIDGE);
                if (bridge != null) {
                    place(bridge);
                }
            }
        }
    }

    private void placeGallery(Junction segment, Jig jig, int depth) {
        Junction gallery = pick(segment.origin, jig.pos, jig.orientation, roll("gallery"), BRIDGE_CENTER);
        if (gallery == null) {
            return;
        }
        place(gallery);
        Jig roofJig = firstTarget(gallery.spare, ROOF);
        if (roofJig == null) {
            return;
        }
        BoundingBox box = boxOf(gallery);
        boolean odd = (Math.min(box.getXSpan(), box.getZSpan()) & 1) == 1;
        Junction roof = pick(gallery.origin, roofJig.pos, roofJig.orientation,
                roll(odd ? "gallery_odd" : "gallery_even"), ROOF);
        if (roof != null) {
            place(roof);
        }
    }

    private void tryRoomAndBridge(Junction parent, Jig jig, boolean fromCentral, int roomMaxSize,
                                  boolean generateGround, int depth, ResourceLocation override) {
        if (depth > maxDepth) {
            maxDepth = depth;
        }
        if (depth > 24) {
            return;
        }
        if (!generateGround) {
            for (ResourceLocation bridgeId : shuffled(fromCentral ? "bridge_from_central" : "room_bridge")) {
                if (tryBridge(parent, jig, fromCentral, roomMaxSize, generateGround, depth,
                        bridgeId, true, override, false)) {
                    return;
                }
            }
            if (!fromCentral) {
                for (ResourceLocation bridgeId : shuffled("end_bridge")) {
                    if (tryBridge(parent, jig, false, 0, generateGround, depth,
                            bridgeId, false, override, true)) {
                        return;
                    }
                }
            }
        }
        if (fromCentral) {
            tryBridge(parent, jig, true, roomMaxSize, generateGround, depth,
                    roll("bridge_from_central_fallback"), true, override, false);
        } else if (!tryBridge(parent, jig, false, roomMaxSize, generateGround, depth,
                roll("room_bridge_fallback"), true, override, true)) {
            putCover(parent, jig, generateGround, depth);
        }
    }

    private boolean tryBridge(Junction parent, Jig jig, boolean fromCentral, int roomMaxSize,
                              boolean generateGround, int depth, ResourceLocation bridgeId,
                              boolean allowClipping, ResourceLocation override, boolean tiny) {
        Junction bridge = pick(parent.origin, jig.pos, jig.orientation, bridgeId,
                fromCentral ? BRIDGE_CENTER : BRIDGE);
        if (bridge == null || (!allowClipping && collides(bridge, 1))) {
            return false;
        }
        if (!tryGenerateRoom(bridge, roomMaxSize, generateGround, override, tiny, depth)) {
            return false;
        }
        place(bridge);
        return true;
    }

    private boolean tryGenerateRoom(Junction bridge, int roomMaxSize, boolean generateGround,
                                    ResourceLocation override, boolean tiny, int depth) {
        if (bridge.spare.isEmpty()) {
            return false;
        }
        if (override != null) {
            return tryPlaceRoom(bridge, bridge.spare.get(0), override, 3, generateGround, depth);
        }
        int minSize = tiny ? 0 : 1;
        for (Jig point : bridge.spare) {
            for (int size = Math.max(0, roomMaxSize - 1); size >= minSize; size--) {
                if (tryPlaceRoom(bridge, point, roll(roomPool(size)), size, generateGround, depth)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryPlaceRoom(Junction bridge, Jig point, ResourceLocation roomId, int roomSize,
                                 boolean canPutGround, int depth) {
        Junction room = pick(bridge.origin, point.pos, point.orientation, roomId, ROOM);
        if (room == null || collides(room, 1)) {
            return false;
        }
        place(room);
        processWingRoom(room, roomSize, canPutGround && point.pos.getY() < 4, depth + 1);
        return true;
    }

    private static String roomPool(int size) {
        return switch (size) {
            case 0 -> "3x3";
            case 1 -> "5x5";
            case 2 -> "7x7";
            default -> "9x9";
        };
    }

    private static String sizeName(int size) {
        return roomPool(size);
    }

    private void processWingRoom(Junction room, int roomSize, boolean generateGround, int depth) {
        for (Jig jig : room.spare) {
            if (BRIDGE.equals(jig.target)) {
                if (roomSize < 1) {
                    continue;
                }
                boolean terminate = depth > 24 || random.nextInt(5) == 0;
                boolean tooClose = generateGround
                        || (boxOf(room).getYSpan() > 11 && jig.pos.getY() < 7);
                if (terminate || tooClose) {
                    putCover(room, jig, generateGround, depth + 1);
                } else {
                    tryRoomAndBridge(room, jig, false, roomSize - random.nextInt(2), false,
                            depth + 1, null);
                }
            } else if (ROOF.equals(jig.target)) {
                putRoof(room, jig, roomSize, depth + 1);
            } else if (BEARD.equals(jig.target)) {
                putBeard(room, jig, roomSize, generateGround, depth + 1);
            } else if (DECOR.equals(jig.target)) {
                Junction decor = pick(room.origin, jig.pos, jig.orientation, roll("room_decor"), DECOR);
                if (decor != null) {
                    place(decor);
                }
            }
        }
    }

    private void putRoof(Junction room, Jig jig, int roomSize, int depth) {
        BoundingBox box = boxOf(room);
        boolean sideAttachment = jig.orientation.front().getAxis().isHorizontal()
                && collidesBox(new BoundingBox(box.minX(), box.maxY() + 1, box.minZ(),
                box.maxX(), box.maxY() + 1, box.maxZ()), 0);
        String base = sizeName(roomSize) + (sideAttachment ? "/side_roof" : "/roof");
        for (ResourceLocation roofId : shuffled(base)) {
            Junction roof = pick(room.origin, jig.pos, jig.orientation, roofId, ROOF);
            if (roof != null && !collides(roof, 1)) {
                place(roof);
                return;
            }
        }
        Junction fallback = pick(room.origin, jig.pos, jig.orientation,
                roll(sizeName(roomSize) + "/roof_fallback"), ROOF);
        if (fallback != null) {
            place(fallback);
        }
    }

    private void putBeard(Junction room, Jig jig, int roomSize, boolean generateGround, int depth) {
        if (roomSize < 1) {
            return;
        }
        if (generateGround) {
            Junction trim = pick(room.origin, jig.pos, jig.orientation, roll(sizeName(roomSize) + "/trim"), BEARD);
            if (trim != null) {
                place(trim);
            }
            return;
        }
        for (ResourceLocation beardId : shuffled(sizeName(roomSize) + "/beard")) {
            Junction beard = pick(room.origin, jig.pos, jig.orientation, beardId, BEARD);
            if (beard != null && !collides(beard, 1)) {
                place(beard);
                return;
            }
        }
        Junction fallback = pick(room.origin, jig.pos, jig.orientation,
                roll(sizeName(roomSize) + "/beard_fallback"), BEARD);
        if (fallback != null) {
            place(fallback);
        }
    }

    private void putCover(Junction parent, Jig jig, boolean noWindow, int depth) {
        ResourceLocation cover = roll(noWindow ? "door_stopper_fallback" : "door_stopper");
        Junction piece = pick(parent.origin, jig.pos, jig.orientation, cover, BRIDGE);
        if (piece != null) {
            place(piece);
        }
    }

    private void buildYard(Junction foyer, Direction direction) {
        Jig path = firstTarget(foyer.spare, PATH);
        if (path == null) {
            return;
        }
        int pathLength = random.nextIntBetweenInclusive(24, 31);
        BlockPos generatePos = foyer.origin.offset(path.pos);
        BlockPos fenceCenter = generatePos.relative(direction, pathLength);
        FrontAndTop orientation = FrontAndTop.fromFrontAndTop(Direction.UP, direction);
        Junction starter = pick(fenceCenter.below(2), BlockPos.ZERO, orientation, id("outer_fence_7"), FENCE_SOURCE);
        if (starter == null) {
            return;
        }
        place(starter);
        buildFenceSide(starter, FENCE_LEFT, Rotation.CLOCKWISE_90, direction);
        buildFenceSide(starter, FENCE_RIGHT, Rotation.COUNTERCLOCKWISE_90, direction);

        int ySurface = boxOf(foyer).minY() + 1;
        BlockPos nearVestibule = generatePos.relative(direction, 1).above(4);
        BlockPos nearFence = fenceCenter.relative(direction.getOpposite(), 6).below(4);
        BoundingBox firstPathBox = setY(wrapped(4, nearVestibule, nearFence), ySurface, ySurface + 10);
        BlockPos randomPos = lerp(nearVestibule, nearFence, 0.2F + random.nextFloat() * 0.6F);
        int span = 24;
        BlockPos pathLeft = randomPos.relative(direction.getClockWise(), span);
        BlockPos pathRight = randomPos.relative(direction.getCounterClockWise(), span);
        BoundingBox crossPathBox = setY(wrapped(1, pathLeft, pathRight), ySurface, ySurface + 10);
        BoundingBox sideLeft = sidePathBox(nearVestibule, direction, direction.getClockWise(),
                pathLeft, span, ySurface);
        BoundingBox sideRight = sidePathBox(nearVestibule, direction, direction.getCounterClockWise(),
                pathRight, span, ySurface);

        List<YardPatch> patches = new ArrayList<>();
        patches.add(new YardPatch(firstPathBox, 2.5F, direction, false, 0.35F, -1));
        patches.add(new YardPatch(crossPathBox, -1, direction.getClockWise(), false, 0, 0));
        patches.add(new YardPatch(sideLeft, -1, direction, false, 0, 0));
        patches.add(new YardPatch(sideRight, -1, direction, false, 0, 0));
        patches.add(new YardPatch(dirtBox(foyer, direction, ySurface), 8, Direction.UP, true, 0.1F, 0));

        Direction.Axis axis = direction.getAxis();
        BoundingBox lightBox = inflate(firstPathBox,
                axis == Direction.Axis.Z ? 3 : 0, 0, axis == Direction.Axis.X ? 3 : 0);

        putGraves(crossPathBox, direction.getClockWise(), ySurface);
        putGraves(sideLeft, direction, ySurface);
        putGraves(sideRight, direction, ySurface);
        this.yard = new Yard(patches, lightBox, axis, graveBoxes);
    }

    private BoundingBox dirtBox(Junction foyer, Direction direction, int ySurface) {
        BoundingBox box = boxOf(foyer);
        for (Placement placement : placements) {
            if (placement.template.getPath().contains("outer_fence_")) {
                box = encapsulate(box, placement.box);
            }
        }
        return retract(setY(inflate(box, 3, 3, 3), ySurface, ySurface + 10),
                direction.getOpposite(), 5);
    }

    private static BoundingBox sidePathBox(BlockPos nearVestibule, Direction forward, Direction side,
                                           BlockPos pathEnd, int span, int ySurface) {
        BlockPos fromVestibule = nearVestibule.relative(side, 24);
        return setY(wrapped(1, pathEnd, fromVestibule.relative(forward.getOpposite(), span)),
                ySurface, ySurface + 10);
    }

    private static BoundingBox wrapped(int padding, BlockPos first, BlockPos second) {
        return inflate(BoundingBox.fromCorners(first, second), padding, padding, padding);
    }

    private static BoundingBox inflate(BoundingBox box, int dx, int dy, int dz) {
        return new BoundingBox(box.minX() - dx, box.minY() - dy, box.minZ() - dz,
                box.maxX() + dx, box.maxY() + dy, box.maxZ() + dz);
    }

    private static BoundingBox setY(BoundingBox box, int minY, int maxY) {
        return new BoundingBox(box.minX(), minY, box.minZ(), box.maxX(), maxY, box.maxZ());
    }

    private static BoundingBox encapsulate(BoundingBox first, BoundingBox second) {
        return new BoundingBox(Math.min(first.minX(), second.minX()), Math.min(first.minY(), second.minY()),
                Math.min(first.minZ(), second.minZ()), Math.max(first.maxX(), second.maxX()),
                Math.max(first.maxY(), second.maxY()), Math.max(first.maxZ(), second.maxZ()));
    }

    private static BoundingBox retract(BoundingBox box, Direction direction, int amount) {
        return switch (direction) {
            case NORTH -> new BoundingBox(box.minX(), box.minY(), box.minZ() + amount,
                    box.maxX(), box.maxY(), box.maxZ());
            case SOUTH -> new BoundingBox(box.minX(), box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ() - amount);
            case WEST -> new BoundingBox(box.minX() + amount, box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ());
            case EAST -> new BoundingBox(box.minX(), box.minY(), box.minZ(),
                    box.maxX() - amount, box.maxY(), box.maxZ());
            default -> box;
        };
    }

    private static BlockPos lerp(BlockPos first, BlockPos second, float delta) {
        return new BlockPos((int) (first.getX() + (second.getX() - first.getX()) * delta),
                (int) (first.getY() + (second.getY() - first.getY()) * delta),
                (int) (first.getZ() + (second.getZ() - first.getZ()) * delta));
    }

    private static BlockPos lerpInside(BoundingBox box, Direction.Axis axis, float delta) {
        BlockPos center = box.getCenter();
        return switch (axis) {
            case X -> new BlockPos((int) (box.minX() + (box.maxX() - box.minX()) * delta),
                    center.getY(), center.getZ());
            case Y -> new BlockPos(center.getX(),
                    (int) (box.minY() + (box.maxY() - box.minY()) * delta), center.getZ());
            default -> new BlockPos(center.getX(), center.getY(),
                    (int) (box.minZ() + (box.maxZ() - box.minZ()) * delta));
        };
    }

    private void buildFenceSide(Junction starter, String label, Rotation turn, Direction direction) {
        Junction current = starter;
        int foldAt = random.nextInt(3);
        for (int step = 0; step < 16; step++) {
            Jig jig = first(current.spare, label);
            if (jig == null) {
                break;
            }
            Rotation forced = step == foldAt ? turn : Rotation.NONE;
            Junction next = pick(current.origin, jig.pos, jig.orientation, id("outer_fence_7"), label, forced);
            if (next == null) {
                break;
            }
            place(next);
            current = next;
        }
    }

    private void putGraves(BoundingBox pathBox, Direction axisDirection, int ySurface) {
        Direction.Axis axis = axisDirection.getAxis();
        if (axis == Direction.Axis.Y) {
            return;
        }
        for (int i = 0; i < 5; i++) {
            Direction side = Direction.fromAxisAndDirection(axis, random.nextBoolean()
                    ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE).getClockWise();
            BlockPos at = lerpInside(pathBox, axis, 0.05F + random.nextFloat() * 0.9F)
                    .relative(side, random.nextIntBetweenInclusive(2, 4));
            FrontAndTop orientation = FrontAndTop.fromFrontAndTop(side, Direction.UP);
            Junction grave = pick(at.atY(ySurface - 1), BlockPos.ZERO, orientation, roll("grave"), GRAVE);
            if (grave != null && !collides(grave, 1)) {
                place(grave);
                graveBoxes.add(boxOf(grave));
            }
        }
    }

    public static StructurePlaceSettings placement(Placement placement, BoundingBox clip) {
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setIgnoreEntities(true)
                .setMirror(Mirror.NONE)
                .setRotation(placement.rotation)
                .setRotationPivot(placement.pivot)
                .addProcessor(JigsawReplacementProcessor.INSTANCE)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        if (clip != null) {
            settings.setBoundingBox(clip);
        }
        return settings;
    }
}
