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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SpiritFireball extends Fireball {

    public SpiritFireball(EntityType<? extends SpiritFireball> type, Level level) {
        super(type, level);
    }

    public SpiritFireball(Level level, LivingEntity shooter, Vec3 direction) {
        super(ModEntities.SPIRIT_FIREBALL.get(), shooter, direction.x, direction.y, direction.z, level);
    }

    @Override
    protected void onHit(HitResult result) {
        if (this.level() instanceof ServerLevel server) {
            Entity owner = this.getOwner();
            DamageSource source = server.damageSources().fireball(this, owner);
            for (Entity target : server.getEntities(this, this.getBoundingBox().inflate(1.0D),
                    e -> e instanceof LivingEntity && e.isAlive() && e != owner
                            && !(e instanceof TowerSpirit) && !(e instanceof Player))) {
                target.hurt(source, 6.0F);
                target.setSecondsOnFire(5);
            }
            server.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(),
                    12, 0.5D, 0.5D, 0.5D, 0.05D);
            server.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE,
                    SoundSource.NEUTRAL, 1.6F, 1.0F);
        }
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }
}
