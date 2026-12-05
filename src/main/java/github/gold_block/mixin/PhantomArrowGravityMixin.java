package github.gold_block.mixin;

import github.gold_block.entity.PhantomKnightArrow;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(AbstractArrow.class)
public abstract class PhantomArrowGravityMixin {
    @ModifyExpressionValue(method = "tick",
            at = @At(value = "CONSTANT", args = "doubleValue=0.05000000074505806"), require = 0)
    private double twilight_dusk$halfGravity(double gravity) {
        return (Object) this instanceof PhantomKnightArrow ? gravity * 0.5D : gravity;
    }
}
