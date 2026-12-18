package github.gold_block.registry;

import github.gold_block.TwilightDusk;
import github.gold_block.entity.AcidRainCloud;
import github.gold_block.entity.AuroraJellyfish;
import github.gold_block.entity.BurstBolt;
import github.gold_block.entity.Deglus;
import github.gold_block.entity.GoblinDruid;
import github.gold_block.entity.KnightArrow;
import github.gold_block.entity.LakeFish;
import github.gold_block.entity.SpiritFireball;
import github.gold_block.entity.StrongholdSlime;
import github.gold_block.entity.PhantomKnightArrow;
import github.gold_block.entity.DuskFrog;
import github.gold_block.entity.SunsetElf;
import github.gold_block.entity.TowerSpirit;
import github.gold_block.entity.WildmancerBolt;
import github.gold_block.entity.DuskFrogAi;
import github.gold_block.entity.DuskTadpole;
import github.gold_block.entity.LoyalAbai;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.FrogVariant;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.sensing.TemptingSensor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TwilightDusk.MODID);
    public static final DeferredRegister<FrogVariant> FROG_VARIANTS =
            DeferredRegister.create(Registries.FROG_VARIANT, TwilightDusk.MODID);
    public static final DeferredRegister<SensorType<?>> SENSORS =
            DeferredRegister.create(ForgeRegistries.SENSOR_TYPES, TwilightDusk.MODID);

    public static final RegistryObject<EntityType<Deglus>> DEGLUS = ENTITY_TYPES.register("deglus",
            () -> EntityType.Builder.of(Deglus::new, MobCategory.MONSTER)
                    .sized(0.75F, 2.8875F).clientTrackingRange(10).build("deglus"));

    public static final RegistryObject<EntityType<WildmancerBolt>> WILDMANCER_BOLT = ENTITY_TYPES.register("wildmancer_bolt",
            () -> EntityType.Builder.<WildmancerBolt>of(WildmancerBolt::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F).clientTrackingRange(4).updateInterval(10).noSave().build("wildmancer_bolt"));

    public static final RegistryObject<EntityType<AcidRainCloud>> ACID_RAIN_CLOUD = ENTITY_TYPES.register("acid_rain_cloud",
            () -> EntityType.Builder.<AcidRainCloud>of(AcidRainCloud::new, MobCategory.MISC)
                    .sized(6.0F, 0.5F).clientTrackingRange(16).updateInterval(10).noSave().build("acid_rain_cloud"));

    public static final RegistryObject<EntityType<GoblinDruid>> GOBLIN_DRUID = ENTITY_TYPES.register("goblin_druid",
            () -> EntityType.Builder.of(GoblinDruid::new, MobCategory.MONSTER)
                    .sized(0.75F, 1.375F).clientTrackingRange(8).build("goblin_druid"));

    public static final RegistryObject<EntityType<StrongholdSlime>> STRONGHOLD_SLIME =
            ENTITY_TYPES.register("stronghold_slime",
                    () -> EntityType.Builder.of(StrongholdSlime::new, MobCategory.MONSTER)
                            .sized(2.04F, 2.04F).clientTrackingRange(10)
                            .build(TwilightDusk.MODID + ":stronghold_slime"));

    public static final RegistryObject<EntityType<LakeFish.BlackCarp>> SMALL_BLACK_CARP = ENTITY_TYPES.register("small_black_carp",
            () -> EntityType.Builder.of(LakeFish.BlackCarp::new, MobCategory.WATER_AMBIENT)
                    .sized(0.46F, 0.29F).clientTrackingRange(6).build(TwilightDusk.MODID + ":small_black_carp"));

    public static final RegistryObject<EntityType<LakeFish.GlowCod>> GLOW_COD = ENTITY_TYPES.register("glow_cod",
            () -> EntityType.Builder.of(LakeFish.GlowCod::new, MobCategory.WATER_AMBIENT)
                    .sized(0.42F, 0.32F).clientTrackingRange(6).build(TwilightDusk.MODID + ":glow_cod"));

    public static final RegistryObject<EntityType<AuroraJellyfish>> JELLYFISH = ENTITY_TYPES.register("jellyfish",
            () -> EntityType.Builder.of(AuroraJellyfish::new, MobCategory.WATER_CREATURE)
                    .sized(0.43F, 1.04F).clientTrackingRange(6).build(TwilightDusk.MODID + ":jellyfish"));

    public static final RegistryObject<EntityType<TowerSpirit>> TOWER_SPIRIT = ENTITY_TYPES.register("tower_spirit",
            () -> EntityType.Builder.of(TowerSpirit::new, MobCategory.CREATURE)
                    .sized(4.0F, 4.0F).clientTrackingRange(10).build("tower_spirit"));

    public static final RegistryObject<EntityType<SunsetElf>> SUNSET_ELF = ENTITY_TYPES.register("sunset_elf",
            () -> EntityType.Builder.of(SunsetElf::new, MobCategory.CREATURE)
                    .sized(0.35F, 0.6F).clientTrackingRange(8).updateInterval(2).build("sunset_elf"));

    public static final RegistryObject<EntityType<DuskFrog>> DUSK_FROG = ENTITY_TYPES.register("dusk_frog",
            () -> EntityType.Builder.of(DuskFrog::new, MobCategory.CREATURE)
                    .sized(0.5F, 0.5F).clientTrackingRange(10).build("dusk_frog"));

    public static final RegistryObject<EntityType<DuskTadpole>> DUSK_TADPOLE = ENTITY_TYPES.register("dusk_tadpole",
            () -> EntityType.Builder.of(DuskTadpole::new, MobCategory.CREATURE)
                    .sized(DuskTadpole.HITBOX_WIDTH, DuskTadpole.HITBOX_HEIGHT).clientTrackingRange(10).build("dusk_tadpole"));

    public static final RegistryObject<EntityType<KnightArrow>> KNIGHT_ARROW = ENTITY_TYPES.register("knight_arrow",
            () -> EntityType.Builder.<KnightArrow>of(KnightArrow::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("knight_arrow"));

    public static final RegistryObject<EntityType<PhantomKnightArrow>> PHANTOM_KNIGHT_ARROW = ENTITY_TYPES.register("phantom_knight_arrow",
            () -> EntityType.Builder.<PhantomKnightArrow>of(PhantomKnightArrow::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("phantom_knight_arrow"));

    public static final RegistryObject<EntityType<BurstBolt>> BURST_BOLT = ENTITY_TYPES.register("burst_bolt",
            () -> EntityType.Builder.<BurstBolt>of(BurstBolt::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("burst_bolt"));

    public static final RegistryObject<EntityType<SpiritFireball>> SPIRIT_FIREBALL = ENTITY_TYPES.register("spirit_fireball",
            () -> EntityType.Builder.<SpiritFireball>of(SpiritFireball::new, MobCategory.MISC)
                    .sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(10).build("spirit_fireball"));

    public static final RegistryObject<EntityType<LoyalAbai>> LOYAL_ABAI = ENTITY_TYPES.register("loyal_abai",
            () -> EntityType.Builder.of(LoyalAbai::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F).clientTrackingRange(8).build("loyal_abai"));

    public static final RegistryObject<FrogVariant> SWAMP_VARIANT = FROG_VARIANTS.register("swamp",
            () -> new FrogVariant(new ResourceLocation(TwilightDusk.MODID, "textures/entity/frog/swamp_frog.png")));

    public static final RegistryObject<FrogVariant> LAKE_VARIANT = FROG_VARIANTS.register("lake",
            () -> new FrogVariant(new ResourceLocation(TwilightDusk.MODID, "textures/entity/frog/lake_frog.png")));

    public static final RegistryObject<FrogVariant> LABYRINTH_VARIANT = FROG_VARIANTS.register("labyrinth",
            () -> new FrogVariant(new ResourceLocation(TwilightDusk.MODID, "textures/entity/frog/labyrinth_frog.png")));

    public static final RegistryObject<SensorType<TemptingSensor>> DUSK_FROG_TEMPTATIONS =
            SENSORS.register("dusk_frog_temptations",
                    () -> new SensorType<>(() -> new TemptingSensor(DuskFrogAi.BREEDING_ITEM)));
}
