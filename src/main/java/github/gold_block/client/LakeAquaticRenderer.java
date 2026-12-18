package github.gold_block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import github.gold_block.TwilightDusk;
import github.gold_block.entity.AuroraJellyfish;
import github.gold_block.entity.LakeFish;
import github.gold_block.registry.ModEntities;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LakeAquaticRenderer<T extends WaterAnimal> extends MobRenderer<T, LakeAquaticModel<T>> {
    private final ResourceLocation texture;

    private LakeAquaticRenderer(EntityRendererProvider.Context context, String name, LakeAquaticGeometry.Part[] parts,
            boolean sideways, boolean squid) {
        super(context, new LakeAquaticModel<>(parts, sideways, squid), 0.18F);
        texture = texture(name);
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SMALL_BLACK_CARP.get(), context ->
                new LakeAquaticRenderer<>(context, "small_black_carp", LakeAquaticGeometry.SMALL_BLACK_CARP, true, false));
        event.registerEntityRenderer(ModEntities.GLOW_COD.get(), context -> {
            var renderer = new LakeAquaticRenderer<LakeFish.GlowCod>(
                    context, "glow_cod", LakeAquaticGeometry.GLOW_COD, false, false);
            renderer.addLayer(new GlowLayer<>(renderer));
            return renderer;
        });
        event.registerEntityRenderer(ModEntities.JELLYFISH.get(), context ->
                new LakeAquaticRenderer<>(context, "jellyfish", LakeAquaticGeometry.JELLYFISH, false, true));
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    protected float getBob(T entity, float partialTick) {
        if (entity instanceof AuroraJellyfish jellyfish) {
            return Mth.lerp(partialTick, jellyfish.oldTentacleAngle, jellyfish.tentacleAngle);
        }
        return super.getBob(entity, partialTick);
    }

    @Override
    protected void setupRotations(T entity, PoseStack pose, float age, float yaw, float partialTick) {
        super.setupRotations(entity, pose, age, yaw, partialTick);
        if (entity instanceof AuroraJellyfish jellyfish) {
            pose.translate(0, 0.5, 0);
            pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, jellyfish.xBodyRotO, jellyfish.xBodyRot)));
            pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, jellyfish.zBodyRotO, jellyfish.zBodyRot)));
            pose.translate(0, -0.5, 0);
        } else if (!entity.isInWater()) {
            pose.mulPose(Axis.ZP.rotationDegrees(90));
        }
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(TwilightDusk.MODID, "textures/entity/aquatic/" + name + ".png");
    }

    private static final class GlowLayer<T extends WaterAnimal> extends RenderLayer<T, LakeAquaticModel<T>> {
        private static final RenderType GLOW = RenderType.eyes(texture("glow_cod_emissive"));

        GlowLayer(LakeAquaticRenderer<T> renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float swing,
                float amount, float partialTick, float age, float yaw, float pitch) {
            if (!entity.isInvisible()) {
                getParentModel().renderToBuffer(pose, buffers.getBuffer(GLOW), LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            }
        }
    }
}
