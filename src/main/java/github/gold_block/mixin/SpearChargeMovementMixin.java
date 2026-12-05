package github.gold_block.mixin;

import github.gold_block.item.KnightSpearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class SpearChargeMovementMixin {

    @WrapOperation(method = "aiStep", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean twilightdusk$keepChargeInput(LocalPlayer player, Operation<Boolean> original) {
        boolean usingItem = original.call(player);
        return usingItem && !twilightdusk$chargingSpear(player);
    }

    @WrapOperation(method = "canStartSprinting", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean twilightdusk$allowSprintWhileCharging(LocalPlayer player, Operation<Boolean> original) {
        boolean usingItem = original.call(player);
        return usingItem && !twilightdusk$chargingSpear(player);
    }

    @Inject(method = "aiStep", at = @At("TAIL"), require = 0)
    private void twilightdusk$startSprintWhileCharging(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (player.isSprinting() || !twilightdusk$chargingSpear(player) || player.isPassenger()) {
            return;
        }
        if (!Minecraft.getInstance().options.keySprint.isDown() || player.isFallFlying()) {
            return;
        }
        if (!player.input.hasForwardImpulse() || (player.isInWater() && !player.isUnderWater())) {
            return;
        }
        player.setSprinting(true);
    }

    @Unique
    private static boolean twilightdusk$chargingSpear(LocalPlayer player) {
        if (!player.isUsingItem()) {
            return false;
        }
        ItemStack stack = player.getUseItem();
        return stack.getItem() instanceof KnightSpearItem;
    }
}
