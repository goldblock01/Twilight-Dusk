package github.gold_block.compat.curios;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class DeglusTrophyCurioRenderer implements ICurioRenderer {

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext, PoseStack poseStack,
                                                                        RenderLayerParent<T, M> renderLayerParent, MultiBufferSource buffer,
                                                                        int light, float limbSwing, float limbSwingAmount, float partialTicks,
                                                                        float ageInTicks, float netHeadYaw, float headPitch) {
        if (renderLayerParent.getModel() instanceof HeadedModel headModel) {
            poseStack.pushPose();
            headModel.getHead().translateAndRotate(poseStack);
            poseStack.translate(0.0D, -0.25D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.scale(0.625F, -0.625F, -0.625F);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.HEAD, light,
                    OverlayTexture.NO_OVERLAY, poseStack, buffer, slotContext.entity().level(), slotContext.entity().getId());
            poseStack.popPose();
        }
    }
}
