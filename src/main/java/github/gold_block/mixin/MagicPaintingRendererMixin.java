package github.gold_block.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import github.gold_block.client.MagicPaintingRender;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.client.renderer.entity.MagicPaintingRenderer;
import twilightforest.entity.MagicPainting;

@Mixin(MagicPaintingRenderer.class)
public class MagicPaintingRendererMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void twilightDusk$render(MagicPainting painting, float yaw, float partialTicks, PoseStack stack,
                                     MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        MagicPaintingRender.render(painting, yaw, partialTicks, stack, buffer);
        ci.cancel();
    }
}
