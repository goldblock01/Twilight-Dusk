package github.gold_block.client;

import github.gold_block.TwilightDusk;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.TextureAtlasHolder;
import net.minecraft.resources.ResourceLocation;

public final class MagicPaintingAtlas extends TextureAtlasHolder {
    public static final String DIRECTORY = "magic_paintings";
    public static final ResourceLocation ATLAS_LOCATION = TwilightDusk.prefix("textures/atlas/" + DIRECTORY + ".png");
    public static final ResourceLocation INFO_LOCATION = TwilightDusk.prefix(DIRECTORY);
    public static MagicPaintingAtlas instance;

    public MagicPaintingAtlas(TextureManager textureManager) {
        super(textureManager, ATLAS_LOCATION, INFO_LOCATION);
    }

    public TextureAtlasSprite layerSprite(ResourceLocation variantId, String path) {
        return this.getSprite(TwilightDusk.prefix(DIRECTORY + "/" + variantId.getPath() + "/" + path));
    }

    public TextureAtlasSprite backSprite() {
        return this.getSprite(TwilightDusk.prefix(DIRECTORY + "/back"));
    }
}
