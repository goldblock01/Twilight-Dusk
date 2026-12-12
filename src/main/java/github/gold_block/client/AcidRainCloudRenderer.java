package github.gold_block.client;

import github.gold_block.entity.AcidRainCloud;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

public class AcidRainCloudRenderer extends EntityRenderer<AcidRainCloud> {

    public AcidRainCloudRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(AcidRainCloud entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
