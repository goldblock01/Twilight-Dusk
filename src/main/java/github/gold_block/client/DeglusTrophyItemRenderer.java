package github.gold_block.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DeglusTrophyItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static final ModelResourceLocation BACK_MODEL =
            new ModelResourceLocation(new ResourceLocation("twilightforest", "trophy"), "inventory");

    private final ModelPart head;

    public DeglusTrophyItemRenderer(EntityModelSet modelSet) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), modelSet);
        this.head = modelSet.bakeLayer(DeglusTrophyRenderer.HEAD_LAYER).getChild("head");
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (displayContext == ItemDisplayContext.GUI) {
            BakedModel back = Minecraft.getInstance().getItemRenderer().getItemModelShaper()
                    .getModelManager().getModel(BACK_MODEL);
            Lighting.setupForFlatItems();
            MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5F, -1.5F);
            Minecraft.getInstance().getItemRenderer().render(stack, ItemDisplayContext.GUI, false,
                    poseStack, bufferSource, 15728880, OverlayTexture.NO_OVERLAY,
                    back.applyTransform(displayContext, poseStack, false));
            poseStack.popPose();
            bufferSource.endBatch();
            Lighting.setupFor3DItems();

            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.XP.rotationDegrees(30));
            poseStack.mulPose(Axis.YN.rotationDegrees(TrophyRotation.get()));
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            poseStack.translate(0.0F, 0.1875F, 0.0F);
            DeglusTrophyRenderer.render(poseStack, buffer, packedLight, packedOverlay, 180.0F, this.head);
            poseStack.popPose();
            return;
        }
        DeglusTrophyRenderer.render(poseStack, buffer, packedLight, packedOverlay, 180.0F, this.head);
    }
}
