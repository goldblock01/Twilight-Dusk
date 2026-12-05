package github.gold_block.world.structure.lich.processor;

import github.gold_block.TwilightDusk;
import github.gold_block.world.structure.lich.processor.InfestBlocksProcessor;
import github.gold_block.world.structure.lich.processor.SoftReplaceProcessor;
import github.gold_block.world.structure.lich.processor.SpawnerProcessor;
import github.gold_block.world.structure.lich.processor.UpdateMarkingProcessor;
import github.gold_block.world.structure.lich.processor.VerticalDecayProcessor;
import github.gold_block.world.structure.lich.processor.WoodMultiPaletteSwizzle;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class LichProcessors {

    public static final DeferredRegister<StructureProcessorType<?>> PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, TwilightDusk.MODID);

    public static final RegistryObject<StructureProcessorType<InfestBlocksProcessor>> INFEST_BLOCKS =
            PROCESSORS.register("infest_blocks", () -> () -> InfestBlocksProcessor.CODEC);

    public static final RegistryObject<StructureProcessorType<SoftReplaceProcessor>> SOFT_REPLACE =
            PROCESSORS.register("soft_replace", () -> () -> SoftReplaceProcessor.CODEC);

    public static final RegistryObject<StructureProcessorType<SpawnerProcessor>> SPAWNER =
            PROCESSORS.register("spawner", () -> () -> SpawnerProcessor.CODEC);

    public static final RegistryObject<StructureProcessorType<UpdateMarkingProcessor>> UPDATE_MARKING =
            PROCESSORS.register("update_marking", () -> () -> UpdateMarkingProcessor.CODEC);

    public static final RegistryObject<StructureProcessorType<VerticalDecayProcessor>> VERTICAL_DECAY =
            PROCESSORS.register("vertical_decay", () -> () -> VerticalDecayProcessor.CODEC);

    public static final RegistryObject<StructureProcessorType<WoodMultiPaletteSwizzle>> WOOD_MULTISWIZZLE =
            PROCESSORS.register("wood_multiswizzle", () -> () -> WoodMultiPaletteSwizzle.CODEC);

    private LichProcessors() {
    }
}
