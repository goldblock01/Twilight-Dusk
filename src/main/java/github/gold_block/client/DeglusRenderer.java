package github.gold_block.client;

import github.gold_block.TwilightDusk;
import github.gold_block.entity.Deglus;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class DeglusRenderer extends MobRenderer<Deglus, DeglusModel> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation(TwilightDusk.MODID, "deglus"), "main");
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            TwilightDusk.MODID, "textures/entity/deglus/deglus.png");
    private static final ResourceLocation MARBLE_TEXTURE = new ResourceLocation(
            TwilightDusk.MODID, "textures/entity/deglus/marble.png");
    private static final ResourceLocation GLOW_TEXTURE = new ResourceLocation(
            TwilightDusk.MODID, "textures/entity/deglus/deglus_glow.png");

    public DeglusRenderer(EntityRendererProvider.Context context) {
        super(context, new DeglusModel(context.bakeLayer(LAYER)), 0.6F);
        this.addLayer(new net.minecraft.client.renderer.entity.layers.EyesLayer<>(this,
                net.minecraft.client.renderer.RenderType::eyes) {
            @Override
            public ResourceLocation getTextureLocation(Deglus entity) {
                return GLOW_TEXTURE;
            }
        });
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    protected void scale(Deglus entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.45F, 1.45F, 1.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(Deglus entity) {
        net.minecraft.network.chat.Component name = entity.getCustomName();
        if (name != null && "marble".equals(name.getString().trim().toLowerCase(java.util.Locale.ROOT))) {
            return MARBLE_TEXTURE;
        }
        return TEXTURE;
    }
}
