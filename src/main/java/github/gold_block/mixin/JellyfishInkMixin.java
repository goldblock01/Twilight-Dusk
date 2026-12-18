package github.gold_block.mixin;

import github.gold_block.registry.ModEntities;
import net.minecraft.world.entity.animal.Squid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Squid.class)
public class JellyfishInkMixin {

    @Inject(method = "spawnInk", at = @At("HEAD"), cancellable = true)
    private void twilightDusk$skipJellyfishInk(CallbackInfo ci) {
        if (((Squid) (Object) this).getType() == ModEntities.JELLYFISH.get()) {
            ci.cancel();
        }
    }
}
