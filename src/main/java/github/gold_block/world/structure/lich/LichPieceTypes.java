package github.gold_block.world.structure.lich;

import github.gold_block.TwilightDusk;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class LichPieceTypes {

    public static final DeferredRegister<StructurePieceType> TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, TwilightDusk.MODID);

    public static final RegistryObject<StructurePieceType> LICH_TOWER_FOYER =
            TYPES.register("lich_tower_foyer", () -> (ctx, tag) -> new LichTowerFoyer(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_TOWER_BASE =
            TYPES.register("lich_tower_base", () -> (ctx, tag) -> new LichTowerBase(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_TOWER_BASE_TRIM =
            TYPES.register("lich_tower_base_trim", () -> (ctx, tag) -> new LichTowerBaseTrim(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_TOWER_SEGMENT =
            TYPES.register("lich_tower_segment", () -> (ctx, tag) -> new LichTowerSegment(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_BOSS_ROOM =
            TYPES.register("lich_boss_room", () -> (ctx, tag) -> new LichBossRoom(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_BOSS_ROOF =
            TYPES.register("lich_boss_roof", () -> (ctx, tag) -> new LichBossRoof(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_WING_BRIDGE =
            TYPES.register("lich_wing_bridge", () -> (ctx, tag) -> new LichTowerWingBridge(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_WING_ROOM =
            TYPES.register("lich_wing_room", () -> (ctx, tag) -> new LichTowerWingRoom(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_WING_ROOF =
            TYPES.register("lich_wing_roof", () -> (ctx, tag) -> new LichTowerWingRoof(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_WING_BEARD =
            TYPES.register("lich_wing_beard", () -> (ctx, tag) -> new LichTowerWingBeard(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_MAGIC_GALLERY =
            TYPES.register("lich_magic_gallery", () -> (ctx, tag) -> new LichTowerMagicGallery(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_SPAWNER_BRIDGE =
            TYPES.register("lich_spawner_bridge", () -> (ctx, tag) -> new LichTowerSpawnerBridge(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_TOWER_DECOR =
            TYPES.register("lich_tower_decor", () -> (ctx, tag) -> new LichTowerRoomDecor(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_FOYER_DECORATION =
            TYPES.register("lich_foyer_decoration", () -> (ctx, tag) -> new LichTowerFoyerDecor(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_PERIMETER_FENCE =
            TYPES.register("lich_perimeter_fence", () -> (ctx, tag) -> new LichPerimeterFence(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_YARD_PATH =
            TYPES.register("lich_yard_path", () -> (ctx, tag) -> new LichYardBox(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_YARD_GRAVE =
            TYPES.register("lich_yard_grave", () -> (ctx, tag) -> new LichYardGrave(ctx, tag));

    public static final RegistryObject<StructurePieceType> LICH_YARD_LIGHTS =
            TYPES.register("lich_yard_lights", () -> (ctx, tag) -> new LichYardLights(ctx, tag));

    public static final RegistryObject<StructurePieceType> TFUtilityPiece =
            TYPES.register("lich_utility", () -> (ctx, tag) -> new UtilityPiece(ctx, tag));

    private LichPieceTypes() {
    }
}
