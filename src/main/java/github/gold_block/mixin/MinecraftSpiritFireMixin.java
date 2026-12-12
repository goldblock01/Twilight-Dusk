package github.gold_block.mixin;

import github.gold_block.entity.TowerSpirit;
import github.gold_block.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftSpiritFireMixin {

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void twilightdusk$spiritFire(CallbackInfoReturnable<Boolean> ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        LocalPlayer player = minecraft.player;
        if (player == null || !(player.getVehicle() instanceof TowerSpirit spirit)) {
            return;
        }
        if (!spirit.hasScepter() || spirit.isBaby()) {
            return;
        }
        ci.cancel();
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.SpiritFirePacket(player.getYRot(), player.getXRot()));
        player.swing(InteractionHand.MAIN_HAND, false);
    }
}
