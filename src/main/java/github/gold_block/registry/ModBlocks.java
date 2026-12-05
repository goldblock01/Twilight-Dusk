package github.gold_block.registry;

import github.gold_block.TwilightDusk;
import github.gold_block.block.DuskFrogspawnBlock;
import github.gold_block.block.WildmancerSpawnerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {

    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TwilightDusk.MODID);

    public static final RegistryObject<net.minecraft.world.level.block.Block> DRIED_TOWER_SPIRIT =
            BLOCKS.register("dried_tower_spirit", () -> new github.gold_block.block.DriedTowerSpiritBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5F)
                            .noOcclusion().sound(github.gold_block.block.DriedTowerSpiritBlock.SOUNDS)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> WILDMANCER_SPAWNER =
            BLOCKS.register("wildmancer_spawner", () -> new WildmancerSpawnerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE).noLootTable().noOcclusion().strength(-1.0F, 3600000.8F)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> DEGLUS_TROPHY =
            BLOCKS.register("deglus_trophy", () -> new github.gold_block.block.DeglusTrophyBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).instabreak().sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<net.minecraft.world.level.block.Block> DUSK_FROGSPAWN =
            BLOCKS.register("dusk_frogspawn", () -> new DuskFrogspawnBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN).instabreak().noOcclusion().noCollission()
                    .sound(SoundType.FROGSPAWN).pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> TERRORCOTTA_ARCS =
            BLOCKS.register("terrorcotta_arcs", () -> new github.gold_block.block.TerrorcottaArcsBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5F)
                            .sound(SoundType.STONE)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> TERRORCOTTA_CURVES =
            BLOCKS.register("terrorcotta_curves", () -> new github.gold_block.block.TerrorcottaCurvesBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5F)
                            .sound(SoundType.STONE)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> TERRORCOTTA_LINES =
            BLOCKS.register("terrorcotta_lines", () -> new github.gold_block.block.TerrorcottaLinesBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5F)
                            .sound(SoundType.STONE)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> CORONATION_CARPET =
            BLOCKS.register("coronation_carpet", () -> new github.gold_block.block.CoronationCarpetBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.1F)
                            .noOcclusion().sound(SoundType.WOOL)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> SINISTER_SPAWNER =
            BLOCKS.register("sinister_spawner", () -> new net.minecraft.world.level.block.SpawnerBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(5.0F)
                            .noOcclusion().sound(SoundType.METAL)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> ROPE =
            BLOCKS.register("rope", () -> new github.gold_block.block.RopeBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.2F)
                            .noOcclusion().noCollission().sound(SoundType.WOOL)));

}
