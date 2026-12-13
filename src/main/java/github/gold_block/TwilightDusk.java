package github.gold_block;

import com.mojang.logging.LogUtils;
import github.gold_block.network.ModNetwork;
import github.gold_block.registry.ModBlockEntities;
import github.gold_block.registry.ModBlocks;
import github.gold_block.registry.ModCreativeTabs;
import github.gold_block.registry.ModEntities;
import github.gold_block.registry.ModEffects;
import github.gold_block.registry.ModItems;
import github.gold_block.registry.ModLootModifiers;
import github.gold_block.registry.ModParticles;
import github.gold_block.registry.ModSounds;
import github.gold_block.registry.ModStructurePieces;
import github.gold_block.registry.ModStructurePlacements;
import github.gold_block.twilightlootr.init.TwilightLootrRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(TwilightDusk.MODID)
public class TwilightDusk {

    public static final String MODID = "twilight_dusk";

    public static final Logger LOGGER = LogUtils.getLogger();

    public static ResourceLocation prefix(String path) {
        return new ResourceLocation(MODID, path);
    }

    public TwilightDusk() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        github.gold_block.registry.ModPotions.POTIONS.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModEntities.FROG_VARIANTS.register(modEventBus);
        ModEntities.SENSORS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModLootModifiers.LOOT_MODIFIERS.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModStructurePlacements.STRUCTURES.register(modEventBus);
        ModStructurePlacements.STRUCTURE_PLACEMENTS.register(modEventBus);
        ModStructurePieces.STRUCTURE_PIECES.register(modEventBus);
        github.gold_block.world.structure.lich.LichPieceTypes.TYPES.register(modEventBus);
        github.gold_block.world.structure.lich.processor.LichProcessors.PROCESSORS.register(modEventBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        TwilightLootrRegistry.register(modEventBus);
        ModNetwork.register();
        LOGGER.info("Twilight Dusk loaded");
    }
}
