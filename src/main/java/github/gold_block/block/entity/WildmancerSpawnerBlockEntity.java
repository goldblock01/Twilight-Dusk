package github.gold_block.block.entity;

import github.gold_block.entity.Deglus;
import github.gold_block.registry.ModBlockEntities;
import github.gold_block.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;

public class WildmancerSpawnerBlockEntity extends BlockEntity {

    private static final double RANGE = 9.0D;

    private boolean spawned;

    public WildmancerSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WILDMANCER_SPAWNER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, WildmancerSpawnerBlockEntity spawner) {
        if (spawner.spawned) {
            return;
        }
        if (level.isClientSide()) {
            if (level.random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.HAPPY_VILLAGER,
                        pos.getX() + level.random.nextDouble(),
                        pos.getY() + level.random.nextDouble(),
                        pos.getZ() + level.random.nextDouble(), 0.0D, 0.0D, 0.0D);
            }
            return;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL
                || !level.hasNearbyAlivePlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, RANGE)) {
            return;
        }
        Deglus boss = ModEntities.DEGLUS.get().create(level);
        if (boss == null) {
            return;
        }
        BlockPos spawnPos = level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()
                ? pos.below() : pos;
        boss.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        ForgeEventFactory.onFinalizeSpawn(boss, (ServerLevelAccessor) level,
                level.getCurrentDifficultyAt(spawnPos), MobSpawnType.SPAWNER, null, null);
        level.addFreshEntity(boss);
        level.destroyBlock(pos, false);
        spawner.spawned = true;
    }
}
