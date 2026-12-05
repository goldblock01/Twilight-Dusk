package github.gold_block.entity.ai;

import github.gold_block.entity.Deglus;
import github.gold_block.entity.WildmancerBolt;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class DeglusCastGoal extends Goal {

    private static final int CAST_TIME = 20;
    private static final int WINDUP_TICKS = 10;
    private static final int COOLDOWN = 40;

    private final Deglus boss;
    private int strafeTicks;
    private int castTicks;
    private boolean fired;
    private boolean strafeLeft;

    public DeglusCastGoal(Deglus boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.boss.isPhaseTwo() || this.boss.isSummoning()) {
            return false;
        }
        LivingEntity target = this.boss.getTarget();
        return target != null && target.isAlive() && this.boss.canAttack(target);
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.boss.setCastTicks(CAST_TIME);
        this.castTicks = 0;
        this.fired = false;
        this.strafeTicks = 0;
    }

    @Override
    public void tick() {
        LivingEntity target = this.boss.getTarget();
        if (target == null) {
            return;
        }
        this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distance = this.boss.distanceTo(target);
        if (--this.strafeTicks <= 0) {
            this.strafeTicks = 20 + this.boss.getRandom().nextInt(20);
            this.strafeLeft = this.boss.getRandom().nextBoolean();
        }
        if (distance > 12.0D) {
            this.boss.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0D);
        } else if (distance < 5.0D) {
            Vec3 away = this.boss.position().subtract(target.position()).normalize().scale(4.0D);
            this.boss.getMoveControl().setWantedPosition(this.boss.getX() + away.x, this.boss.getY(),
                    this.boss.getZ() + away.z, 1.0D);
        } else {
            Vec3 direction = target.position().subtract(this.boss.position()).normalize();
            Vec3 side = new Vec3(-direction.z, 0.0D, direction.x).scale(this.strafeLeft ? 3.0D : -3.0D);
            this.boss.getMoveControl().setWantedPosition(this.boss.getX() + side.x, this.boss.getY(),
                    this.boss.getZ() + side.z, 0.6D);
        }

        if (this.boss.isCasting()) {
            this.castTicks++;
            this.boss.decrementCastTicks();
            if (!this.fired && this.castTicks >= WINDUP_TICKS) {
                this.fire(target);
                this.fired = true;
            }
        } else if (this.boss.castCooldown <= 0) {
            this.boss.setCastTicks(CAST_TIME);
        }
    }

    private void fire(LivingEntity target) {
        WildmancerBolt bolt = new WildmancerBolt(this.boss.level(), this.boss);
        double dx = target.getX() - this.boss.getX();
        double dy = target.getY(0.5D) - bolt.getY();
        double dz = target.getZ() - this.boss.getZ();
        bolt.shoot(dx, dy, dz, 0.9F, 2.0F);
        this.boss.level().playSound(null, this.boss.getX(), this.boss.getY(), this.boss.getZ(),
                SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.0F, 1.2F);
        this.boss.level().addFreshEntity(bolt);
        this.boss.castCooldown = COOLDOWN;
    }

    @Override
    public void stop() {
        this.boss.setCastTicks(0);
    }
}
