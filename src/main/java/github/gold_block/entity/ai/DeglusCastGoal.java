package github.gold_block.entity.ai;

import github.gold_block.entity.Deglus;
import github.gold_block.entity.WildmancerBolt;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

public class DeglusCastGoal extends Goal {

    private static final int CAST_TIME = 20;
    private static final int WINDUP_TICKS = 5;
    private static final int COOLDOWN = 40;

    private final Deglus boss;
    private int castTicks;
    private int castCount;
    private boolean fired;

    public DeglusCastGoal(Deglus boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.boss.isPhaseTwo() || this.boss.isSummoning() || this.boss.isCastingAcidRain()) {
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
    }

    @Override
    public void tick() {
        LivingEntity target = this.boss.getTarget();
        if (target == null) {
            return;
        }
        this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (this.boss.isCastAnimPlaying()) {
            this.castTicks++;
            this.boss.decrementCastTicks();
            if (!this.fired && this.castTicks >= WINDUP_TICKS) {
                this.fire(target);
                this.fired = true;
            }
        } else if (this.boss.castCooldown <= 0) {
            this.boss.setCastTicks(CAST_TIME);
            this.castTicks = 0;
            this.fired = false;
        }
    }

    private void fire(LivingEntity target) {
        this.castCount++;
        if (this.castCount % 3 == 0) {
            this.castAcidRain(target);
        } else {
            WildmancerBolt bolt = new WildmancerBolt(this.boss.level(), this.boss);
            double dx = target.getX() - this.boss.getX();
            double dy = target.getY(0.5D) - bolt.getY();
            double dz = target.getZ() - this.boss.getZ();
            bolt.shoot(dx, dy, dz, 0.9F, 2.0F);
            this.boss.level().addFreshEntity(bolt);
            this.boss.level().playSound(null, this.boss.getX(), this.boss.getY(), this.boss.getZ(),
                    SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.0F, 1.2F);
        }
        this.boss.castCooldown = COOLDOWN;
    }

    private void castAcidRain(LivingEntity target) {
        Level level = this.boss.level();
        int x = Mth.floor(target.getX());
        int z = Mth.floor(target.getZ());
        int ceiling = level.getMaxBuildHeight();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(target.getY()) + 2; y < level.getMaxBuildHeight(); ++y) {
            pos.set(x, y, z);
            if (level.getBlockState(pos).blocksMotion()) {
                ceiling = y;
                break;
            }
        }
        double cloudY = Mth.clamp(target.getY() + 6.0D, target.getY() + 2.0D, ceiling - 1.0D);
        this.boss.beginAcidRain(target.getX(), cloudY, target.getZ());
    }

    @Override
    public void stop() {
        this.boss.setCastTicks(0);
    }
}
