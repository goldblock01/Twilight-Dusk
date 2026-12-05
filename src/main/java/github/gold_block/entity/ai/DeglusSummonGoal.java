package github.gold_block.entity.ai;

import github.gold_block.entity.Deglus;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class DeglusSummonGoal extends Goal {

    private final Deglus boss;

    public DeglusSummonGoal(Deglus boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.boss.summonCooldown > 0 || this.boss.isSummoning()) {
            return false;
        }
        LivingEntity target = this.boss.getTarget();
        if (target == null || !target.isAlive() || this.boss.distanceToSqr(target) > 144.0D) {
            return false;
        }
        return this.boss.countSummons() < this.boss.summonCap();
    }

    @Override
    public void start() {
        this.boss.beginSummon();
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }
}
