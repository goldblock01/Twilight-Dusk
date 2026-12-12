package github.gold_block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import github.gold_block.TwilightDusk;
import github.gold_block.entity.SpiritFireball;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class SpiritFireballRenderer extends EntityRenderer<SpiritFireball> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TwilightDusk.MODID, "textures/entity/spirit_fireball.png");

    public SpiritFireballRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(SpiritFireball entity, float yaw, float partial, PoseStack ms,
            MultiBufferSource buffer, int light) {
        ms.pushPose();
        ms.scale(0.5F, 0.5F, 0.5F);
        ms.mulPose(this.entityRenderDispatcher.cameraOrientation());
        ms.mulPose(Axis.YP.rotationDegrees(180.0F));
        PoseStack.Pose pose = ms.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        vertex(vc, matrix4f, matrix3f, light, 0.0F, 0, 0, 1);
        vertex(vc, matrix4f, matrix3f, light, 1.0F, 0, 1, 1);
        vertex(vc, matrix4f, matrix3f, light, 1.0F, 1, 1, 0);
        vertex(vc, matrix4f, matrix3f, light, 0.0F, 1, 0, 0);
        ms.popPose();
        super.render(entity, yaw, partial, ms, buffer, light);
    }

    private static void vertex(VertexConsumer vc, Matrix4f matrix4f, Matrix3f matrix3f, int light,
            float x, int y, int u, int v) {
        vc.vertex(matrix4f, x - 0.5F, (float) y - 0.25F, 0.0F)
                .color(255, 255, 255, 255).uv((float) u, (float) v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override public ResourceLocation getTextureLocation(SpiritFireball entity) { return TEXTURE; }
}
