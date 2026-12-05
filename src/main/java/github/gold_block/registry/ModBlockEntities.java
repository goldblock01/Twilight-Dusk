package github.gold_block.registry;

import github.gold_block.TwilightDusk;
import github.gold_block.block.entity.DeglusTrophyBlockEntity;
import github.gold_block.block.entity.WildmancerSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TwilightDusk.MODID);

    public static final RegistryObject<BlockEntityType<WildmancerSpawnerBlockEntity>> WILDMANCER_SPAWNER =
            BLOCK_ENTITIES.register("wildmancer_spawner",
                    () -> BlockEntityType.Builder.of(WildmancerSpawnerBlockEntity::new,
                            ModBlocks.WILDMANCER_SPAWNER.get()).build(null));

    public static final RegistryObject<BlockEntityType<DeglusTrophyBlockEntity>> DEGLUS_TROPHY =
            BLOCK_ENTITIES.register("deglus_trophy",
                    () -> BlockEntityType.Builder.of(DeglusTrophyBlockEntity::new,
                            ModBlocks.DEGLUS_TROPHY.get()).build(null));

}
