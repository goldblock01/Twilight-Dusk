package github.gold_block.mixin;

import github.gold_block.item.KnightSpearItem;
import github.gold_block.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.entity.ai.goal.PhantomUpdateFormationAndMoveGoal;
import twilightforest.entity.boss.KnightPhantom;

@Mixin(PhantomUpdateFormationAndMoveGoal.class)
public abstract class PhantomSpearMoveMixin {

    private static final double CHARGE_SPEED = 2.0D;
    private static final double CONTACT_RANGE = 2.5D;
    private static final double STANDOFF_DISTANCE = 2.2D;
    private static final double MIN_STAB_SPEED = 0.3D;
    private static final int HIT_COOLDOWN_TICKS = 20;
    private static final KnightSpearItem.AttackReach REACH =
            new KnightSpearItem.AttackReach(0.5F, KnightSpearItem.MAX_REACH);

    @Shadow(remap = false)
    @Final
    private KnightPhantom boss;

    @Unique
    private int twilightdusk$hitCooldown;

    @Unique
    private boolean twilightdusk$using;

    @Inject(method = "tick", at = @At("TAIL"))
    private void twilightdusk$spearCharge(CallbackInfo ci) {
        KnightPhantom knight = this.boss;
        boolean spear = knight.getMainHandItem().getItem() instanceof KnightSpearItem;
        LivingEntity target = knight.getTarget();

        if (!spear || !knight.isChargingAtPlayer() || target == null || !target.isAlive()) {
            this.twilightdusk$release(knight);
            return;
        }
        knight.getLookControl().setLookAt(target, 30.0F, 30.0F);

        boolean server = !knight.level().isClientSide;
        if (server && !this.twilightdusk$using) {
            this.twilightdusk$using = true;
            knight.startUsingItem(InteractionHand.MAIN_HAND);
        }
        Vec3 look = knight.getLookAngle();
        Vec3 aim = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ())
                .subtract(look.scale(STANDOFF_DISTANCE));
        knight.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, CHARGE_SPEED);

        if (!server) {
            return;
        }
        if (this.twilightdusk$hitCooldown > 0) {
            this.twilightdusk$hitCooldown--;
            return;
        }
        if (this.twilightdusk$stab(knight, (KnightSpearItem) knight.getMainHandItem().getItem(), target)) {
            this.twilightdusk$hitCooldown = HIT_COOLDOWN_TICKS;
        }
    }

    @Unique
    private void twilightdusk$release(KnightPhantom knight) {
        if (this.twilightdusk$using) {
            this.twilightdusk$using = false;
            if (!knight.level().isClientSide) {
                knight.stopUsingItem();
            }
        }
    }

    @Unique
    private boolean twilightdusk$stab(KnightPhantom knight, KnightSpearItem spear, LivingEntity target) {
        double speed = Math.max(knight.getDeltaMovement().horizontalDistance(), MIN_STAB_SPEED);
        float amount = (float) knight.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)
                + (float) Mth.floor(speed * 20.0D * spear.getProfile().damageMultiplier());
        boolean hit = false;
        if (knight.distanceTo(target) <= CONTACT_RANGE) {
            hit = spear.mobStab(knight, target, amount);
        }
        if (!hit) {
            for (Entity entity : KnightSpearItem.sweep(knight, REACH, this::twilightdusk$canHit)) {
                hit |= spear.mobStab(knight, entity, amount);
            }
        }
        if (hit) {
            knight.level().playSound(null, knight.getX(), knight.getY(), knight.getZ(),
                    ModSounds.SPEAR_HIT.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        }
        return hit;
    }

    @Unique
    private boolean twilightdusk$canHit(Entity entity) {
        return entity instanceof LivingEntity living && !(living instanceof KnightPhantom)
                && this.boss.canAttack(living);
    }
}
