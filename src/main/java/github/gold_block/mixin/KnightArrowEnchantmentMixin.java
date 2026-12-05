package github.gold_block.mixin;

import github.gold_block.entity.KnightArrow;
import github.gold_block.util.ArrowPenetrationMath;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Mixin(LivingEntity.class)
public abstract class KnightArrowEnchantmentMixin {
    @WrapOperation(method = "getDamageAfterMagicAbsorb", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/CombatRules;getDamageAfterMagicAbsorb(FF)F"))
    private float twilight_dusk$enchantmentPenetration(float amount, float protection, Operation<Float> original, DamageSource source, float incoming) {
        float result = original.call(amount, protection);
        return source.getDirectEntity() instanceof KnightArrow arrow
                ? ArrowPenetrationMath.restore(amount, result, arrow.enchantmentPenetration()) : result;
    }
}
