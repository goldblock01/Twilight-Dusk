package github.gold_block.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import github.gold_block.entity.TowerSpirit;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public abstract class TowerSpiritCameraMixin {
    @Shadow private Entity entity;

    @ModifyExpressionValue(method = "setup",
            at = @At(value = "CONSTANT", args = "doubleValue=4.0"), require = 0)
    private double twilight_dusk$passengerCameraDistance(double distance) {
        if (entity != null && entity.getVehicle() instanceof TowerSpirit spirit && !spirit.isBaby()) {
            return Math.max(distance, spirit.getPassengerCameraDistance());
        }
        return distance;
    }
}
