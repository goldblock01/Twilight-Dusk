package github.gold_block.entity.ai;

import github.gold_block.item.KnightSpearItem;
import github.gold_block.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import twilightforest.entity.boss.KnightPhantom;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KnightSpearChargeGoal extends Goal {

    private static final int MAX_TICKS = 120;
    private static final int COOLDOWN_TICKS = 50;
    private static final int CONTACT_COOLDOWN_TICKS = 20;
    private static final double CHARGE_SPEED = 2.0D;
    private static final double TRIGGER_RANGE = 20.0D;
    private static final double GIVE_UP_RANGE = 28.0D;
    private static final double CONTACT_RANGE = 2.5D;
    private static final double TICKS_PER_SECOND = 20.0D;
    private static final KnightSpearItem.AttackReach REACH =
            new KnightSpearItem.AttackReach(0.5F, KnightSpearItem.MAX_REACH);

    private final KnightPhantom knight;
    private final Map<UUID, Long> recentHits = new HashMap<>();

    private int elapsed;
    private long readyAt;

    public KnightSpearChargeGoal(KnightPhantom knight) {
        this.knight = knight;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.knight.level().getGameTime() < this.readyAt) {
            return false;
        }
        if (!this.holdsSpear()) {
            return false;
        }
        LivingEntity target = this.knight.getTarget();
        return target != null && target.isAlive() && this.knight.distanceTo(target) <= TRIGGER_RANGE;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.elapsed >= MAX_TICKS || !this.holdsSpear()) {
            return false;
        }
        LivingEntity target = this.knight.getTarget();
        return target != null && target.isAlive() && this.knight.distanceTo(target) <= GIVE_UP_RANGE;
    }

    @Override
    public void start() {
        this.elapsed = 0;
        this.recentHits.clear();
        this.knight.setAggressive(true);
        this.knight.startUsingItem(InteractionHand.MAIN_HAND);
    }

    @Override
    public void tick() {
        LivingEntity target = this.knight.getTarget();
        if (target == null) {
            return;
        }
        this.elapsed++;
        this.knight.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (!this.knight.isUsingItem()) {
            this.knight.startUsingItem(InteractionHand.MAIN_HAND);
        }
        Vec3 dest = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ());
        this.knight.getMoveControl().setWantedPosition(dest.x, dest.y, dest.z, CHARGE_SPEED);
        this.strike(target);
    }

    @Override
    public void stop() {
        this.knight.stopUsingItem();
        this.knight.setAggressive(false);
        this.readyAt = this.knight.level().getGameTime() + COOLDOWN_TICKS;
        this.recentHits.clear();
    }

    private void strike(LivingEntity target) {
        ItemStack stack = this.knight.getMainHandItem();
        if (!(stack.getItem() instanceof KnightSpearItem spear)) {
            return;
        }
        long now = this.knight.level().getGameTime();
        this.recentHits.values().removeIf(time -> now - time >= CONTACT_COOLDOWN_TICKS);

        double speed = this.knight.getDeltaMovement().horizontalDistance();
        float amount = (float) this.knight.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)
                + (float) Mth.floor(speed * TICKS_PER_SECOND * spear.getProfile().damageMultiplier());
        boolean hit = false;

        if (this.knight.distanceTo(target) <= CONTACT_RANGE && this.canHit(target)) {
            hit = this.tryStab(spear, target, amount, now);
        }
        if (!hit) {
            for (Entity entity : KnightSpearItem.sweep(this.knight, REACH, this::canHit)) {
                hit |= this.tryStab(spear, entity, amount, now);
            }
        }
        if (hit) {
            this.knight.level().playSound(null, this.knight.getX(), this.knight.getY(), this.knight.getZ(),
                    ModSounds.SPEAR_HIT.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }

    private boolean tryStab(KnightSpearItem spear, Entity entity, float amount, long now) {
        if (this.recentHits.containsKey(entity.getUUID())) {
            return false;
        }
        this.recentHits.put(entity.getUUID(), now);
        return spear.mobStab(this.knight, entity, amount);
    }

    private boolean canHit(Entity entity) {
        return entity instanceof LivingEntity living && !(living instanceof KnightPhantom)
                && this.knight.canAttack(living);
    }

    private boolean holdsSpear() {
        return this.knight.getMainHandItem().getItem() instanceof KnightSpearItem;
    }
}
