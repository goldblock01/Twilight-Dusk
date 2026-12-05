package github.gold_block.mixin;

import github.gold_block.item.KnightSpearItem;
import github.gold_block.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.entity.ai.goal.PhantomWatchAndAttackGoal;
import twilightforest.entity.boss.KnightPhantom;

@Mixin(PhantomWatchAndAttackGoal.class)
public abstract class PhantomSpearGuardMixin {

    private static final int THRUST_COOLDOWN_TICKS = 20;
    private static final double THRUST_RANGE = 2.0D;

    @Shadow(remap = false)
    @Final
    private KnightPhantom boss;

    @Unique
    private int twilightdusk$thrustCooldown;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private void twilightdusk$spearMelee(CallbackInfo ci) {
        KnightPhantom knight = this.boss;
        if (!(knight.getMainHandItem().getItem() instanceof KnightSpearItem)) {
            return;
        }
        ci.cancel();

        LivingEntity target = knight.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        knight.lookAt(target, 10.0F, 500.0F);
        if (knight.isChargingAtPlayer()) {
            return;
        }
        if (this.twilightdusk$thrustCooldown > 0) {
            this.twilightdusk$thrustCooldown--;
            return;
        }
        if (target.distanceTo(knight) >= THRUST_RANGE || !knight.getSensing().hasLineOfSight(target)) {
            return;
        }
        if (target.getBoundingBox().maxY <= knight.getBoundingBox().minY
                || target.getBoundingBox().minY >= knight.getBoundingBox().maxY) {
            return;
        }
        this.twilightdusk$thrustCooldown = THRUST_COOLDOWN_TICKS;
        knight.swing(InteractionHand.MAIN_HAND);
        if (knight.doHurtTarget(target)) {
            knight.level().playSound(null, knight.getX(), knight.getY(), knight.getZ(),
                    ModSounds.SPEAR_HIT.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }
}
