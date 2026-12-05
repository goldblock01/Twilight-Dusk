package github.gold_block.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import github.gold_block.worldgen.CourtyardMapMarkers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightforest.TFMagicMapData;

@Mixin(TFMagicMapData.TFMapDecoration.class)
public class TFMapDecorationMixin {

    private static final RenderType COURTYARD_ICON = RenderType.text(
            new ResourceLocation("twilight_dusk", "textures/gui/mapicons_wildmancer_courtyard.png"));

    private static final float ICON_WIDTH = 8.0F;
    private static final float ICON_HEIGHT = ICON_WIDTH * 7.0F / 10.0F;
    private static final float UV_U0 = 3.0F / 16.0F;
    private static final float UV_U1 = 13.0F / 16.0F;
    private static final float UV_V0 = 4.0F / 16.0F;
    private static final float UV_V1 = 11.0F / 16.0F;

    @Shadow(remap = false)
    @Final
    int featureId;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void twilightDusk$renderCourtyardIcon(int idx, CallbackInfoReturnable<Boolean> cir) {
        if (this.featureId != CourtyardMapMarkers.FEATURE_ID) return;

        var self = (MapDecoration) (Object) this;
        var stack = TFMagicMapData.TFMapDecoration.RenderContext.stack;
        stack.pushPose();
        stack.translate(self.getX() / 2.0F + 64.0F, self.getY() / 2.0F + 64.0F, -0.02F);
        stack.mulPose(Axis.ZP.rotationDegrees(self.getRot() * 360 / 16.0F));
        stack.scale(ICON_WIDTH / 2.0F, ICON_HEIGHT / 2.0F, 3.0F);
        Matrix4f matrix = stack.last().pose();
        VertexConsumer buffer = TFMagicMapData.TFMapDecoration.RenderContext.buffer.getBuffer(COURTYARD_ICON);
        int light = TFMagicMapData.TFMapDecoration.RenderContext.light;
        float depth = idx * -0.001F;
        buffer.vertex(matrix, -1.0F, 1.0F, depth).color(255, 255, 255, 255).uv(UV_U0, UV_V0).uv2(light).endVertex();
        buffer.vertex(matrix, 1.0F, 1.0F, depth).color(255, 255, 255, 255).uv(UV_U1, UV_V0).uv2(light).endVertex();
        buffer.vertex(matrix, 1.0F, -1.0F, depth).color(255, 255, 255, 255).uv(UV_U1, UV_V1).uv2(light).endVertex();
        buffer.vertex(matrix, -1.0F, -1.0F, depth).color(255, 255, 255, 255).uv(UV_U0, UV_V1).uv2(light).endVertex();
        stack.popPose();

        cir.setReturnValue(true);
    }
}
