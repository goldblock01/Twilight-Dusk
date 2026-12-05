package github.gold_block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import github.gold_block.TwilightDusk;
import github.gold_block.block.DeglusTrophyBlock;
import github.gold_block.block.entity.DeglusTrophyBlockEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class DeglusTrophyRenderer implements BlockEntityRenderer<DeglusTrophyBlockEntity> {

    public static final ModelLayerLocation HEAD_LAYER = new ModelLayerLocation(
            TwilightDusk.prefix("deglus_trophy"), "head");
    private static final ResourceLocation HEAD_TEXTURE = TwilightDusk.prefix("textures/entity/deglus/deglus.png");
    private static final ResourceLocation GLOW_TEXTURE = TwilightDusk.prefix("textures/entity/deglus/deglus_glow.png");

    private final ModelPart head;

    public DeglusTrophyRenderer(BlockEntityRendererProvider.Context context) {
        this.head = context.getModelSet().bakeLayer(HEAD_LAYER).getChild("head");
    }

    @Override
    public void render(DeglusTrophyBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        float yRot = 22.5F * blockEntity.getBlockState().getValue(DeglusTrophyBlock.ROTATION);
        render(poseStack, buffer, packedLight, packedOverlay, yRot, this.head);
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay,
                              float yRot, ModelPart head) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.01D, 0.5D);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, 0.25D, 0.0D);
        head.yRot = yRot * Mth.DEG_TO_RAD;
        head.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(HEAD_TEXTURE)), packedLight, packedOverlay);
        head.render(poseStack, buffer.getBuffer(RenderType.eyes(GLOW_TEXTURE)), 15728640, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
