package github.gold_block.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import github.gold_block.client.CourtyardForceFieldClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.client.renderer.TFWeatherRenderer;

@Mixin(value = TFWeatherRenderer.class, remap = false)
public abstract class TFWeatherRendererGreenMixin {
    @Inject(
        method = "renderLockedStructure",
        remap = false,
        require = 0,
        at = @At(value = "INVOKE", remap = false, target = "Lnet/minecraft/client/renderer/RenderSystem;setShaderColor(FFFF)V", ordinal = 0)
    )
    private static void twilightdusk$greenCourtyardForceField(
        float partialTicks, Minecraft mc, LightTexture lightmap, double xIn, double yIn, double zIn, CallbackInfo ci
    ) {
        if (CourtyardForceFieldClient.isActive()) {
            RenderSystem.setShaderColor(0.15F, 1.0F, 0.25F, 1.0F);
        }
    }
}
