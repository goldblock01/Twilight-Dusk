package github.gold_block.registry;

import github.gold_block.TwilightDusk;
import github.gold_block.item.BurstScepterItem;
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
import github.gold_block.item.PhantomKnightSpearItem;
import github.gold_block.item.PhantomPickaxeItem;
import github.gold_block.item.PhantomSwordItem;
import github.gold_block.item.SpiritHarnessItem;
import github.gold_block.item.TimeWatchItem;
import github.gold_block.item.TowerDestroyerItem;
import github.gold_block.item.medal.BlazingMedalItem;
import github.gold_block.item.medal.FrigidMedalItem;
import github.gold_block.item.medal.KnightMedalItem;
import github.gold_block.item.medal.MedalItem;
import github.gold_block.item.medal.TwilightMedalItem;
import github.gold_block.util.FieryTier;
import github.gold_block.util.PhantomTier;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.ForgeSpawnEggItem;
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

    public static final RegistryObject<Item> PHANTOM_ARMOR_PLATE = ITEMS.register("phantom_armor_plate",
            () -> new Item(new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> PHANTOM_SWORD = ITEMS.register("phantom_sword",
            () -> new PhantomSwordItem(PHANTOM, 4, -2.4F, new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> PHANTOM_PICKAXE = ITEMS.register("phantom_pickaxe",
            () -> new PhantomPickaxeItem(PHANTOM, 2, -2.8F, new Item.Properties().rarity(RARITY)));

    public static final RegistryObject<Item> PHANTOM_AXE = ITEMS.register("phantom_axe",
            () -> new PhantomAxeItem(PHANTOM, 8.0F, -3.0F, new Item.Properties().rarity(RARITY)));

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

    public static final Map<DyeColor, RegistryObject<Item>> SPIRIT_HARNESSES = registerSpiritHarnesses();
    private static Map<DyeColor, RegistryObject<Item>> registerSpiritHarnesses() {
        var harnesses = new EnumMap<DyeColor, RegistryObject<Item>>(DyeColor.class);
        for (var color : DyeColor.values()) harnesses.put(color,
                ITEMS.register(color.getName() + "_harness", () -> new SpiritHarnessItem(color, new Item.Properties().stacksTo(1))));
        return Collections.unmodifiableMap(harnesses);
    }
    public static final RegistryObject<Item> DRIED_TOWER_SPIRIT = ITEMS.register("dried_tower_spirit",
            () -> new BlockItem(ModBlocks.DRIED_TOWER_SPIRIT.get(), new Item.Properties()));

    public static final RegistryObject<Item> STRONGHOLD_SLIME_SPAWN_EGG =
            ITEMS.register("stronghold_slime_spawn_egg", () -> new ForgeSpawnEggItem(
                    ModEntities.STRONGHOLD_SLIME, 0x526042, 0x262626, new Item.Properties()));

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
            () -> new TowerDestroyerItem(new Item.Properties().durability(1080).rarity(RARITY)));
}
