package github.gold_block.event;

import github.gold_block.TwilightDusk;
import github.gold_block.entity.AuroraJellyfish;
import github.gold_block.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class LakeAquaticSpawns {
    private static final ResourceKey<Level> TWILIGHT_FOREST =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation("twilightforest", "twilight_forest"));
    private static final ResourceKey<Biome> TWILIGHT_LAKE =
            ResourceKey.create(Registries.BIOME, new ResourceLocation("twilightforest", "lake"));

    private LakeAquaticSpawns() {}

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.SMALL_BLACK_CARP.get(), AbstractFish.createAttributes().build());
        event.put(ModEntities.GLOW_COD.get(), AbstractFish.createAttributes().build());
        event.put(ModEntities.JELLYFISH.get(), AuroraJellyfish.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerPlacements(SpawnPlacementRegisterEvent event) {
        registerPlacement(event, ModEntities.SMALL_BLACK_CARP.get());
        registerPlacement(event, ModEntities.GLOW_COD.get());
        registerPlacement(event, ModEntities.JELLYFISH.get());
    }

    private static <T extends WaterAnimal> void registerPlacement(
            SpawnPlacementRegisterEvent event, EntityType<T> type) {
        event.register(type, SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                LakeAquaticSpawns::checkSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static boolean checkSpawnRules(EntityType<? extends WaterAnimal> type,
            ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        var world = level.getLevel();
        if (!world.dimension().equals(TWILIGHT_FOREST) || !level.getBiome(pos).is(TWILIGHT_LAKE)) {
            return false;
        }

        // 用当前维度生成器的海平面计算浅水刷新区间。
        int seaLevel = world.getChunkSource().getGenerator().getSeaLevel();
        int y = pos.getY();
        return y >= seaLevel - 13 && y <= seaLevel
                && level.getBlockState(pos).is(Blocks.WATER)
                && level.getFluidState(pos.below()).is(FluidTags.WATER)
                && level.getBlockState(pos.above()).is(Blocks.WATER);
    }
}
