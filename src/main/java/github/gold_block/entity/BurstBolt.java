package github.gold_block.entity;

import github.gold_block.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import twilightforest.entity.projectile.TFThrowable;

import java.util.List;

public class BurstBolt extends TFThrowable {

    private static final float DIRECT_DAMAGE = 15.0F;
    private static final float AREA_DAMAGE = 6.0F;
    private static final double AREA_HALF_WIDTH = 2.5D;
    private static final double AREA_HALF_HEIGHT = 1.5D;

    public BurstBolt(EntityType<? extends BurstBolt> type, Level level) {
        super(type, level);
    }

    public BurstBolt(Level level, LivingEntity thrower) {
        super(ModEntities.BURST_BOLT.get(), level, thrower);
        this.shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0.0F, 1.5F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.makeTrail(ParticleTypes.FLAME, 1);
        }
    }

    @Override
    protected float getGravity() {
        return 0.001F;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.burst(null);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof BurstBolt) {
            return;
        }
        this.burst(result.getEntity());
    }

    private void burst(Entity hitEntity) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Entity owner = this.getOwner();
        Entity direct = hitEntity == owner ? null : hitEntity;
        DamageSource source = serverLevel.damageSources().explosion(owner, this);

        AABB dropArea = new AABB(this.getX() - 5.0D, this.getY() - 5.0D, this.getZ() - 5.0D,
                this.getX() + 5.0D, this.getY() + 5.0D, this.getZ() + 5.0D);
        List<ItemEntity> drops = serverLevel.getEntitiesOfClass(ItemEntity.class, dropArea, drop -> !drop.isInvulnerable());
        for (ItemEntity drop : drops) {
            drop.setInvulnerable(true);
        }

        if (direct instanceof LivingEntity target && target.isAlive()) {
            target.hurt(source, DIRECT_DAMAGE);
        }

        AABB area = new AABB(this.getX() - AREA_HALF_WIDTH, this.getY() - AREA_HALF_HEIGHT, this.getZ() - AREA_HALF_WIDTH,
                this.getX() + AREA_HALF_WIDTH, this.getY() + AREA_HALF_HEIGHT, this.getZ() + AREA_HALF_WIDTH);
        for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != owner && entity != direct && !entity.isSpectator() && entity.isAlive())) {
            victim.hurt(source, AREA_DAMAGE);
        }

        for (ItemEntity drop : drops) {
            drop.setInvulnerable(false);
        }

        serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS,
                4.0F, (1.0F + (serverLevel.random.nextFloat() - serverLevel.random.nextFloat()) * 0.2F) * 0.7F);

        this.discard();
    }
}
