package github.gold_block.mixin;

import github.gold_block.registry.ModItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class WastelandDestroyerHurtMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void twilightdusk$immuneToThorns(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.is(DamageTypes.CACTUS)) {
            if ((Object) this instanceof Player player && !player.level().isClientSide()) {
                if (player.getMainHandItem().is((Item)ModItems.WASTELAND_DESTROYER.get())) {
                    cir.setReturnValue(false);
                }
            }
        }
    }
}
