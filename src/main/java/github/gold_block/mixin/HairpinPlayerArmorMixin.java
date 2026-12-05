package github.gold_block.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import github.gold_block.registry.ModItems;
import github.gold_block.util.ArrowPenetrationMath;
import github.gold_block.util.CurioUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class HairpinPlayerArmorMixin extends LivingEntity {

    protected HairpinPlayerArmorMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @WrapOperation(method = "actuallyHurt", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float twilightDusk$hairpinPenetration(Player victim, DamageSource source,
                                                  float amount, Operation<Float> original) {
        float result = original.call(victim, source, amount);
        return source.getDirectEntity() instanceof LivingEntity attacker
                && CurioUtil.isWearing(attacker, ModItems.THORNY_HAIRPIN.get())
                ? ArrowPenetrationMath.restore(amount, result, 0.15D) : result;
    }
}
