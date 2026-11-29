package github.gold_block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import github.gold_block.TwilightDusk;
import github.gold_block.entity.StrongholdSlime;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Slime;

public class StrongholdSlimeRenderer extends SlimeRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            TwilightDusk.MODID, "textures/entity/slime/stronghold_slime.png");

    public StrongholdSlimeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Slime slime) {
        return TEXTURE;
    }

    @Override
    protected void scale(Slime slime, PoseStack poseStack, float partialTick) {
        super.scale(slime, poseStack, partialTick);
        float scale = ((StrongholdSlime) slime).getHealthScale();
        poseStack.scale(scale, scale, scale);
    }
}
