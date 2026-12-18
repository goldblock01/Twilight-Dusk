package github.gold_block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import github.gold_block.magicpainting.MagicPaintingManager;
import github.gold_block.magicpainting.MagicPaintingSpec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import twilightforest.entity.MagicPainting;
import twilightforest.init.custom.MagicPaintingVariants;
import twilightforest.util.MagicPaintingVariant;

import java.util.Optional;

public final class MagicPaintingRender {
    private static final float DAY_LENGTH = 24000.0F;

    private MagicPaintingRender() {
    }

    public static void render(MagicPainting painting, float yaw, float partialTicks, PoseStack stack, MultiBufferSource buffer) {
        if (MagicPaintingAtlas.instance == null) return;
        MagicPaintingVariant variant = painting.getVariant().orElse(null);
        if (variant == null) return;
        MagicPaintingSpec spec = MagicPaintingManager.getSpec(variant);
        ResourceLocation variantId = MagicPaintingVariants.getVariantResourceLocation(painting.level().registryAccess(), variant);

        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        stack.scale(0.0625F, 0.0625F, 0.0625F);
        VertexConsumer vertex = buffer.getBuffer(RenderType.entityTranslucent(MagicPaintingAtlas.ATLAS_LOCATION));
        renderPainting(stack, vertex, painting, partialTicks, variant, spec, variantId);
        stack.popPose();
    }

    private static int[] collectLight(MagicPainting painting, int widthAsBlock, int heightAsBlock) {
        int[] lightCoords = new int[widthAsBlock * heightAsBlock];
        float halfWidth = (float) (-widthAsBlock) / 2.0F;
        float halfHeight = (float) (-heightAsBlock) / 2.0F;
        Direction direction = painting.getDirection();
        Level level = painting.level();
        for (int w = 0; w < widthAsBlock; w++) {
            for (int h = 0; h < heightAsBlock; h++) {
                float widthOffset = (float) w + halfWidth + 0.5F;
                float heightOffset = (float) h + halfHeight + 0.5F;
                int lightX = painting.getBlockX();
                int lightY = Mth.floor(painting.getY() + (double) heightOffset);
                int lightZ = painting.getBlockZ();
                switch (direction) {
                    case NORTH -> lightX = Mth.floor(lightX + (double) widthOffset);
                    case WEST -> lightZ = Mth.floor(lightZ - (double) widthOffset);
                    case SOUTH -> lightX = Mth.floor(lightX - (double) widthOffset);
                    case EAST -> lightZ = Mth.floor(lightZ + (double) widthOffset);
                    default -> {
                    }
                }
                lightCoords[w + h * widthAsBlock] = LevelRenderer.getLightColor(level, new BlockPos(lightX, lightY, lightZ));
            }
        }
        return lightCoords;
    }

    private static void renderPainting(PoseStack stack, VertexConsumer vertex, MagicPainting painting, float partialTicks,
                                       MagicPaintingVariant variant, MagicPaintingSpec spec, ResourceLocation variantId) {
        int width = spec.width();
        int height = spec.height();
        int widthAsBlock = width / 16;
        int heightAsBlock = height / 16;
        int[] worldLight = collectLight(painting, widthAsBlock, heightAsBlock);

        PoseStack.Pose pose = stack.last();
        float x = (float) (-width) / 2.0F;
        float y = (float) (-height) / 2.0F;
        float z = 0.5F;
        double widthFactor = 1.0D / (double) widthAsBlock;
        double heightFactor = 1.0D / (double) heightAsBlock;
        MagicPaintingAtlas atlas = MagicPaintingAtlas.instance;

        for (MagicPaintingSpec.Layer layer : spec.layers()) {
            float alpha = getAlpha(layer.opacityModifier(), painting, partialTicks);
            if (alpha <= 0.0F) continue;

            MagicPaintingSpec.Layer.Parallax parallax = layer.parallax();
            int layerWidth = parallax != null ? parallax.width() : width;
            int layerHeight = parallax != null ? parallax.height() : height;
            double layerWidthAsBlock = layerWidth / 16.0D;
            double layerHeightAsBlock = layerHeight / 16.0D;
            double layerWidthFactor = 1.0D / layerWidthAsBlock;
            double layerHeightFactor = 1.0D / layerHeightAsBlock;

            double widthDiff = parallax != null ? (widthFactor - layerWidthFactor) * (double) widthAsBlock * 0.5D : 0.0D;
            double widthOffset = widthDiff != 0.0D ? getWidthOffset(parallax, painting, widthDiff, partialTicks) : 0.0D;
            double heightDiff = parallax != null ? (heightFactor - layerHeightFactor) * (double) heightAsBlock * 0.5D : 0.0D;
            double heightOffset = heightDiff != 0.0D ? getHeightOffset(parallax, painting, heightDiff, partialTicks) : 0.0D;

            TextureAtlasSprite layerTexture = atlas.layerSprite(variantId, layer.path());
            for (int w = 0; w < widthAsBlock; ++w) {
                for (int h = 0; h < heightAsBlock; ++h) {
                    float xMax = x + (float) ((w + 1) * 16);
                    float xMin = x + (float) (w * 16);
                    float yMax = y + (float) ((h + 1) * 16);
                    float yMin = y + (float) (h * 16);

                    int light = layer.fullbright() ? 15728850 : worldLight[w + h * widthAsBlock];
                    float xEnd = layerTexture.getU((float) (layerWidthFactor * (double) (widthAsBlock - w) + widthOffset));
                    float xStart = layerTexture.getU((float) (layerWidthFactor * (double) (widthAsBlock - (w + 1)) + widthOffset));
                    float yEnd = layerTexture.getV((float) (layerHeightFactor * (double) (heightAsBlock - h) + heightOffset));
                    float yStart = layerTexture.getV((float) (layerHeightFactor * (double) (heightAsBlock - (h + 1)) + heightOffset));
                    vertex(pose, vertex, xMax, yMin, -z, xStart, yEnd, 0, 0, -1, light, alpha, layer.localLighting());
                    vertex(pose, vertex, xMin, yMin, -z, xEnd, yEnd, 0, 0, -1, light, alpha, layer.localLighting());
                    vertex(pose, vertex, xMin, yMax, -z, xEnd, yStart, 0, 0, -1, light, alpha, layer.localLighting());
                    vertex(pose, vertex, xMax, yMax, -z, xStart, yStart, 0, 0, -1, light, alpha, layer.localLighting());
                }
            }
        }

        TextureAtlasSprite backSprite = atlas.backSprite();
        for (int w = 0; w < widthAsBlock; ++w) {
            boolean leftBorder = w == 0;
            boolean rightBorder = w == widthAsBlock - 1;
            float wShift = (leftBorder ? (rightBorder ? 3 : 0) : (rightBorder ? 2 : 1)) * 0.25F;
            float u0 = backSprite.getU(wShift);
            float u1 = backSprite.getU(wShift + 0.25F);
            float uMid = Mth.lerp(0.0625F, u0, u1);
            float uInner = Mth.lerp(0.0625F, u1, u0);
            float xMax = x + (float) ((w + 1) * 16);
            float xMin = x + (float) (w * 16);

            for (int h = 0; h < heightAsBlock; ++h) {
                boolean bottomBorder = h == 0;
                boolean topBorder = h == heightAsBlock - 1;
                float hShift = (bottomBorder ? (topBorder ? 3 : 2) : (topBorder ? 0 : 1)) * 0.25F;
                float v0 = backSprite.getV(hShift);
                float v1 = backSprite.getV(hShift + 0.25F);
                float vMid = Mth.lerp(0.0625F, v0, v1);
                float vInner = Mth.lerp(0.0625F, v1, v0);
                float yMax = y + (float) ((h + 1) * 16);
                float yMin = y + (float) (h * 16);
                int light = worldLight[w + h * widthAsBlock];

                vertex(pose, vertex, xMax, yMax, z, u1, v0, 0, 0, 1, light, 1.0F, false);
                vertex(pose, vertex, xMin, yMax, z, u0, v0, 0, 0, 1, light, 1.0F, false);
                vertex(pose, vertex, xMin, yMin, z, u0, v1, 0, 0, 1, light, 1.0F, false);
                vertex(pose, vertex, xMax, yMin, z, u1, v1, 0, 0, 1, light, 1.0F, false);

                vertex(pose, vertex, xMax, yMax, -z, u1, v0, 0, 1, 0, light, 1.0F, false);
                vertex(pose, vertex, xMin, yMax, -z, u0, v0, 0, 1, 0, light, 1.0F, false);
                vertex(pose, vertex, xMin, yMax, z, u0, vMid, 0, 1, 0, light, 1.0F, false);
                vertex(pose, vertex, xMax, yMax, z, u1, vMid, 0, 1, 0, light, 1.0F, false);

                vertex(pose, vertex, xMax, yMin, z, u1, vInner, 0, -1, 0, light, 1.0F, false);
                vertex(pose, vertex, xMin, yMin, z, u0, vInner, 0, -1, 0, light, 1.0F, false);
                vertex(pose, vertex, xMin, yMin, -z, u0, v1, 0, -1, 0, light, 1.0F, false);
                vertex(pose, vertex, xMax, yMin, -z, u1, v1, 0, -1, 0, light, 1.0F, false);

                vertex(pose, vertex, xMax, yMax, z, uInner, v0, -1, 0, 0, light, 1.0F, false);
                vertex(pose, vertex, xMax, yMin, z, uInner, v1, -1, 0, 0, light, 1.0F, false);
                vertex(pose, vertex, xMax, yMin, -z, u1, v1, -1, 0, 0, light, 1.0F, false);
                vertex(pose, vertex, xMax, yMax, -z, u1, v0, -1, 0, 0, light, 1.0F, false);

                vertex(pose, vertex, xMin, yMax, -z, u0, v0, 1, 0, 0, light, 1.0F, false);
                vertex(pose, vertex, xMin, yMin, -z, u0, v1, 1, 0, 0, light, 1.0F, false);
                vertex(pose, vertex, xMin, yMin, z, uMid, v1, 1, 0, 0, light, 1.0F, false);
                vertex(pose, vertex, xMin, yMax, z, uMid, v0, 1, 0, 0, light, 1.0F, false);
            }
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer vertex, float x, float y, float z, float u, float v,
                               int normX, int normY, int normZ, int light, float alpha, boolean localLighting) {
        vertex.vertex(pose.pose(), x, y, z)
                .color(255, 255, 255, (int) (255.0F * alpha))
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light);
        if (localLighting) {
            vertex.normal(normX, normY, normZ);
        } else {
            vertex.normal(pose.normal(), normX, normY, normZ);
        }
        vertex.endVertex();
    }

    private static double getWidthOffset(@Nullable MagicPaintingSpec.Layer.Parallax parallax, MagicPainting painting,
                                         double widthDiff, float partialTicks) {
        if (parallax == null) return 0.0D;
        switch (parallax.type()) {
            case VIEW_ANGLE -> {
                Minecraft mc = Minecraft.getInstance();
                Vec3 camPos = mc.cameraEntity != null
                        ? mc.cameraEntity.getEyePosition(partialTicks)
                        : mc.gameRenderer.getMainCamera().getPosition();
                Vec3 paintPos = painting.position().relative(painting.getDirection().getOpposite(), 1.0D);
                double x = camPos.x - paintPos.x;
                double z = camPos.z - paintPos.z;
                double yRot = Mth.wrapDegrees((float) (Mth.atan2(z, x) * (180F / (float) Math.PI)) - 90.0F
                        - Mth.lerp(partialTicks, painting.yRotO, painting.getYRot()));
                return widthDiff + Mth.clamp(yRot * parallax.multiplier() * widthDiff, -widthDiff, widthDiff);
            }
            case SINE_TIME -> {
                return widthDiff + (Math.sin((painting.tickCount + partialTicks) * parallax.multiplier()) * widthDiff);
            }
            case LINEAR_TIME -> {
                double trueTick = (painting.tickCount + partialTicks) * parallax.multiplier();
                double wholeDiff = widthDiff * 2.0D;
                return widthDiff + (parallax.multiplier() > 0.0D
                        ? -widthDiff + (trueTick % wholeDiff)
                        : widthDiff - (trueTick % wholeDiff));
            }
        }
        return 0.0D;
    }

    private static double getHeightOffset(@Nullable MagicPaintingSpec.Layer.Parallax parallax, MagicPainting painting,
                                          double heightDiff, float partialTicks) {
        if (parallax == null) return 0.0D;
        switch (parallax.type()) {
            case VIEW_ANGLE -> {
                Minecraft mc = Minecraft.getInstance();
                Vec3 camPos = mc.cameraEntity != null
                        ? mc.cameraEntity.getEyePosition(partialTicks)
                        : mc.gameRenderer.getMainCamera().getPosition();
                Vec3 paintPos = painting.position().relative(painting.getDirection().getOpposite(), 1.0D);
                double x = camPos.x - paintPos.x;
                double y = camPos.y - paintPos.y;
                double z = camPos.z - paintPos.z;
                double pythagoras = Math.sqrt(x * x + z * z);
                double xRot = Mth.wrapDegrees((float) (-(Mth.atan2(y, pythagoras) * (180F / (float) Math.PI))));
                return heightDiff - Mth.clamp(xRot * parallax.multiplier() * heightDiff, -heightDiff, heightDiff);
            }
            case SINE_TIME -> {
                return heightDiff - (Math.cos((painting.tickCount + partialTicks) * parallax.multiplier()) * heightDiff);
            }
            case LINEAR_TIME -> {
                double trueTick = (painting.tickCount + partialTicks) * parallax.multiplier();
                double wholeDiff = heightDiff * 2.0D;
                return heightDiff - (parallax.multiplier() > 0.0D
                        ? -heightDiff + (trueTick % wholeDiff)
                        : heightDiff - (trueTick % wholeDiff));
            }
        }
        return 0.0D;
    }

    private static float getAlpha(@Nullable MagicPaintingSpec.Layer.OpacityModifier modifier, MagicPainting painting, float partialTicks) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || modifier == null) return 1.0F;
        Minecraft mc = Minecraft.getInstance();
        float a = 1.0F;
        switch (modifier.type()) {
            case DISTANCE -> {
                Vec3 camPos = Optional.ofNullable(mc.cameraEntity).map(Entity::getEyePosition)
                        .orElse(mc.gameRenderer.getMainCamera().getPosition());
                a = fromTo(modifier.from(), modifier.to(), (float) camPos.distanceTo(painting.position()));
            }
            case WEATHER -> a = level.getRainLevel(partialTicks);
            case STORM -> a = (level.getRainLevel(partialTicks) + level.getThunderLevel(partialTicks)) * 0.5F;
            case LIGHTNING -> a = level.getSkyFlashTime() * modifier.multiplier();
            case DAY_TIME -> {
                long fixed = level.dimensionType().fixedTime().orElse(level.getDayTime());
                float time = (float) fixed + partialTicks;
                if (modifier.from() < modifier.to()) {
                    a = 1.0F - Math.abs(((time - modifier.from()) / (modifier.to() - modifier.from())) - 0.5F) * 2.0F;
                } else {
                    if (time < modifier.to()) time += DAY_LENGTH;
                    a = 1.0F - Math.abs(((time - modifier.from()) / (modifier.to() + DAY_LENGTH - modifier.from())) - 0.5F) * 2.0F;
                }
            }
            case SINE_TIME -> a = (float) (Math.sin((painting.tickCount + partialTicks) * modifier.multiplier())) * 0.5F + 0.5F;
            case HEALTH -> {
                if (mc.cameraEntity instanceof LivingEntity living) {
                    a = fromTo(modifier.from(), modifier.to(), living.getHealth());
                }
            }
            case HUNGER -> {
                if (mc.cameraEntity instanceof Player player) {
                    a = fromTo(modifier.from(), modifier.to(), (float) player.getFoodData().getFoodLevel());
                }
            }
            case HOLDING_ITEM -> {
                if (mc.cameraEntity instanceof LivingEntity living) {
                    ItemStack key = modifier.item();
                    if (key != null && !key.isEmpty()
                            && !living.isHolding(stack -> ItemStack.isSameItemSameTags(stack, key))) {
                        a = 0.0F;
                    }
                }
            }
            case MOB_EFFECT_CATEGORY -> {
                if (mc.cameraEntity instanceof LivingEntity living) {
                    boolean flag = false;
                    for (MobEffectInstance effect : living.getActiveEffects()) {
                        if (modifier.effectCategory().isPresent()
                                && effect.getEffect().getCategory() == modifier.effectCategory().get()) {
                            flag = true;
                            break;
                        }
                    }
                    a = flag ? 1.0F : 0.0F;
                }
            }
        }
        a = Mth.clamp(a, 0.0F, 1.0F);
        if (modifier.type().powerOfMultiplier()) {
            a = (float) Math.pow(a, modifier.multiplier());
        }
        if (modifier.invert()) {
            a = 1.0F - a;
        }
        return a * (modifier.max() - modifier.min()) + modifier.min();
    }

    private static float fromTo(float from, float to, float value) {
        if (from < to) {
            return (value - from) / (to - from);
        }
        return (from - value) / (from - to);
    }
}
