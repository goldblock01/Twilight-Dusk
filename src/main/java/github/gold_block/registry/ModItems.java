package github.gold_block.registry;

import github.gold_block.TwilightDusk;
import github.gold_block.item.BurstScepterItem;
import github.gold_block.item.DeglusTrophyItem;
import github.gold_block.item.DriedTowerSpiritItem;
import github.gold_block.item.FieryAxeItem;
import github.gold_block.item.FieryScytheItem;
import github.gold_block.item.FieryShovelItem;
import github.gold_block.item.FrostyPickItem;
import github.gold_block.item.KnightArrowItem;
import github.gold_block.item.KnightHammerItem;
import github.gold_block.item.KnightSpearItem;
import github.gold_block.item.MagicSwordItem;
import github.gold_block.item.NagaCurvedSwordItem;
import github.gold_block.item.PhantomAxeItem;
import github.gold_block.item.PhantomKnifeItem;
import github.gold_block.item.PhantomKnightSpearItem;
import github.gold_block.item.PhantomUpgradeTemplateItem;
import github.gold_block.item.PhantomPickaxeItem;
import github.gold_block.item.PhantomSwordItem;
import github.gold_block.item.SpiritHarnessItem;
import github.gold_block.item.TimeWatchItem;
import github.gold_block.item.TowerDestroyerItem;
import github.gold_block.item.WastelandBladeItem;
import github.gold_block.item.WastelandDestroyerItem;
import github.gold_block.item.hairpin.CrystalFlowerHairpinItem;
import github.gold_block.item.hairpin.ThornyHairpinItem;
import github.gold_block.item.medal.BlazingMedalItem;
import github.gold_block.item.medal.FrigidMedalItem;
import github.gold_block.item.medal.KnightMedalItem;
import github.gold_block.item.medal.MedalItem;
import github.gold_block.item.medal.TwilightMedalItem;
import github.gold_block.util.FieryTier;
import github.gold_block.util.PhantomTier;
import net.minecraft.ChatFormatting;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TwilightDusk.MODID);

    private static final Tier PHANTOM = PhantomTier.PHANTOM;
    private static final Tier FIERY = FieryTier.FIERY;
    private static final Rarity RARITY = Rarity.UNCOMMON;

    public static final RegistryObject<Item> PHANTOM_INGOT = ITEMS.register("phantom_ingot",
            () -> new Item(new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> PHANTOM_UPGRADE_TEMPLATE = ITEMS.register("phantom_upgrade_template",
            PhantomUpgradeTemplateItem::new);

    public static final RegistryObject<Item> PHANTOM_ARMOR_PLATE = ITEMS.register("phantom_armor_plate",
            () -> new Item(new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> PHANTOM_SWORD = ITEMS.register("phantom_sword",
            () -> new PhantomSwordItem(PHANTOM, 4, -2.4F, new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> PHANTOM_KNIFE = ModList.get().isLoaded("twilightdelight")
            ? ITEMS.register("phantom_knight_knife",
            () -> new PhantomKnifeItem(new Item.Properties().rarity(RARITY)))
            : null;

    public static final RegistryObject<Item> PHANTOM_PICKAXE = ITEMS.register("phantom_pickaxe",
            () -> new PhantomPickaxeItem(PHANTOM, 2, -2.8F, new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> PHANTOM_AXE = ITEMS.register("phantom_axe",
            () -> new PhantomAxeItem(PHANTOM, 7.0F, -3.0F, new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> FIERY_AXE = ITEMS.register("fiery_axe",
            () -> new FieryAxeItem(FIERY, 8.0F, -3.0F, new Item.Properties().fireResistant().rarity(RARITY)));

    public static final RegistryObject<Item> FIERY_SHOVEL = ITEMS.register("fiery_shovel",
            () -> new FieryShovelItem(FIERY, 2.5F, -3.0F, new Item.Properties().fireResistant().rarity(RARITY)));

    public static final RegistryObject<Item> FIERY_SCYTHE = ITEMS.register("fiery_scythe",
            () -> new FieryScytheItem(FIERY, 5, -2.8F, new Item.Properties().fireResistant().rarity(RARITY)));

    public static final RegistryObject<Item> MEDAL = ITEMS.register("medal",
            () -> new MedalItem(new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> TWILIGHT_MEDAL = ITEMS.register("twilight_medal",
            () -> new TwilightMedalItem(new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> FRIGID_MEDAL = ITEMS.register("frigid_medal",
            () -> new FrigidMedalItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> BLAZING_MEDAL = ITEMS.register("blazing_medal",
            () -> new BlazingMedalItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> KNIGHT_MEDAL = ITEMS.register("knight_medal",
            () -> new KnightMedalItem(new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> DUSK_FROGSPAWN = ITEMS.register("dusk_frogspawn",
            () -> new PlaceOnWaterBlockItem(ModBlocks.DUSK_FROGSPAWN.get(), new Item.Properties()));

    public static final RegistryObject<Item> DUSK_TADPOLE_BUCKET = ITEMS.register("dusk_tadpole_bucket",
            () -> new MobBucketItem(() -> ModEntities.DUSK_TADPOLE.get(), () -> Fluids.WATER,
                    () -> SoundEvents.BUCKET_EMPTY_FISH, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ALPHA_YETI_FUR_HARNESS = ITEMS.register("alpha_yeti_fur_harness",
            () -> new SpiritHarnessItem("alpha_yeti_fur", new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> NAGA_SCALE_HARNESS = ITEMS.register("naga_scale_harness",
            () -> new SpiritHarnessItem("naga_scale", new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DRIED_TOWER_SPIRIT = ITEMS.register("dried_tower_spirit",
            () -> new DriedTowerSpiritItem(ModBlocks.DRIED_TOWER_SPIRIT.get(), new Item.Properties()));

    public static final RegistryObject<Item> STRONGHOLD_SLIME_SPAWN_EGG =
            ITEMS.register("stronghold_slime_spawn_egg", () -> new ForgeSpawnEggItem(
                    ModEntities.STRONGHOLD_SLIME, 0x526042, 0x262626, new Item.Properties()));

    public static final RegistryObject<Item> SMALL_BLACK_CARP_SPAWN_EGG =
            ITEMS.register("small_black_carp_spawn_egg", () -> new ForgeSpawnEggItem(
                    ModEntities.SMALL_BLACK_CARP, 0x507070, 0xF0F0D0, new Item.Properties()));

    public static final RegistryObject<Item> GLOW_COD_SPAWN_EGG =
            ITEMS.register("glow_cod_spawn_egg", () -> new ForgeSpawnEggItem(
                    ModEntities.GLOW_COD, 0x107070, 0x70D0B0, new Item.Properties()));

    public static final RegistryObject<Item> JELLYFISH_SPAWN_EGG =
            ITEMS.register("jellyfish_spawn_egg", () -> new ForgeSpawnEggItem(
                    ModEntities.JELLYFISH, 0x7070D0, 0xD070D0, new Item.Properties()));

    public static final RegistryObject<Item> WASTELAND_BLADE = ITEMS.register("wasteland_blade",
            () -> new WastelandBladeItem(new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> WILDMANCER_SPAWNER = ITEMS.register("wildmancer_spawner",
            () -> new BlockItem(ModBlocks.WILDMANCER_SPAWNER.get(), new Item.Properties()));

    public static final Rarity TROPHY_RARITY = createTrophyRarity();

    private static Rarity createTrophyRarity() {
        try {
            return Rarity.create("TWILIGHT_DUSK_TROPHY", ChatFormatting.DARK_GREEN);
        } catch (Throwable t) {
            return Rarity.EPIC;
        }
    }

    public static final RegistryObject<Item> DEGLUS_TROPHY = ITEMS.register("deglus_trophy",
            () -> new DeglusTrophyItem(ModBlocks.DEGLUS_TROPHY.get(), new Item.Properties().stacksTo(1).rarity(TROPHY_RARITY)));

    public static final RegistryObject<Item> TERRORCOTTA_ARCS = ITEMS.register("terrorcotta_arcs",
            () -> new BlockItem(ModBlocks.TERRORCOTTA_ARCS.get(), new Item.Properties()));

    public static final RegistryObject<Item> TERRORCOTTA_CURVES = ITEMS.register("terrorcotta_curves",
            () -> new BlockItem(ModBlocks.TERRORCOTTA_CURVES.get(), new Item.Properties()));

    public static final RegistryObject<Item> TERRORCOTTA_LINES = ITEMS.register("terrorcotta_lines",
            () -> new BlockItem(ModBlocks.TERRORCOTTA_LINES.get(), new Item.Properties()));

    public static final RegistryObject<Item> CORONATION_CARPET = ITEMS.register("coronation_carpet",
            () -> new BlockItem(ModBlocks.CORONATION_CARPET.get(), new Item.Properties()));

    public static final RegistryObject<Item> SINISTER_SPAWNER = ITEMS.register("sinister_spawner",
            () -> new BlockItem(ModBlocks.SINISTER_SPAWNER.get(), new Item.Properties()));

    public static final RegistryObject<Item> ROPE = ITEMS.register("rope",
            () -> new BlockItem(ModBlocks.ROPE.get(), new Item.Properties()));

    public static final RegistryObject<Item> DEGLUS_SPAWN_EGG = ITEMS.register("deglus_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DEGLUS, 0x54622F, 0x2A3318, new Item.Properties()));

    public static final RegistryObject<Item> GOBLIN_DRUID_SPAWN_EGG = ITEMS.register("goblin_druid_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GOBLIN_DRUID, 0x405124, 0x798047, new Item.Properties()));

    public static final RegistryObject<Item> TOWER_SPIRIT_SPAWN_EGG = ITEMS.register("tower_spirit_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TOWER_SPIRIT, 0xFFF0E9, 0xE66F68, new Item.Properties()));

    public static final RegistryObject<Item> SUNSET_ELF_SPAWN_EGG = ITEMS.register("sunset_elf_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SUNSET_ELF, 0xC675E8, 0xFFF4A0, new Item.Properties()));

    public static final RegistryObject<Item> DUSK_FROG_SPAWN_EGG = ITEMS.register("dusk_frog_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DUSK_FROG, 0x2E3319, 0xA7C64C, new Item.Properties()));

    public static final RegistryObject<Item> MAZE_GEL = ITEMS.register("maze_gel",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> EXTREME_COLD_ICE_BONES = ITEMS.register("extreme_cold_ice_bones",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> RUSTED_IRON_SHEET = ITEMS.register("rusted_iron_sheet",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> AURORA_ICE_HEART = ITEMS.register("aurora_ice_heart",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> TIME_WATCH = ITEMS.register("time_watch",
            () -> new TimeWatchItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> BURST_SCEPTER = ITEMS.register("burst_scepter",
            () -> new BurstScepterItem(new Item.Properties().durability(25).rarity(RARITY)));

    public static final RegistryObject<Item> FROSTY_PICK = ITEMS.register("frosty_pick",
            () -> new FrostyPickItem(new Item.Properties().durability(960).rarity(RARITY)));

    public static final RegistryObject<Item> NAGA_CURVED_SWORD = ITEMS.register("naga_curved_sword",
            () -> new NagaCurvedSwordItem(new Item.Properties().durability(250).rarity(RARITY)));

    public static final RegistryObject<Item> PHANTOM_KNIGHT_SPEAR = ITEMS.register("phantom_knight_spear",
            () -> new PhantomKnightSpearItem(new Item.Properties().durability(1240).rarity(RARITY)));

    public static final RegistryObject<Item> KNIGHT_SPEAR = ITEMS.register("knight_spear",
            () -> new KnightSpearItem(new Item.Properties().durability(1240).rarity(RARITY)));

    public static final RegistryObject<Item> KNIGHT_ARROW = ITEMS.register("knight_arrow",
            () -> new KnightArrowItem(false, new Item.Properties()));

    public static final RegistryObject<Item> PHANTOM_KNIGHT_ARROW = ITEMS.register("phantom_knight_arrow",
            () -> new KnightArrowItem(true, new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> MAGIC_SWORD = ITEMS.register("magic_sword",
            () -> new MagicSwordItem(new Item.Properties().durability(250).rarity(RARITY)));

    public static final RegistryObject<Item> KNIGHT_HAMMER = ITEMS.register("knight_hammer",
            () -> new KnightHammerItem(new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> TOWER_DESTROYER = ITEMS.register("tower_destroyer",
            () -> new TowerDestroyerItem(new Item.Properties().durability(1080).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> WASTELAND_DESTROYER = ITEMS.register("wasteland_destroyer",
            () -> new WastelandDestroyerItem(new Item.Properties().durability(1080).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> REFINED_STEEL = ITEMS.register("refined_steel",
            () -> new Item(new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> FORGED_STEEL = ITEMS.register("forged_steel",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SUNSET_CRYSTAL = ITEMS.register("sunset_crystal",
            () -> new Item(new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> THORNY_HAIRPIN = ITEMS.register("thorny_hairpin",
            () -> new ThornyHairpinItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> CRYSTAL_FLOWER_HAIRPIN = ITEMS.register("crystal_flower_hairpin",
            () -> new CrystalFlowerHairpinItem(new Item.Properties().rarity(Rarity.RARE)));

}
