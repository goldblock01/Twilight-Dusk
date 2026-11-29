package github.gold_block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.WaterAnimal;

final class LakeAquaticModel<T extends WaterAnimal> extends EntityModel<T> {
    private final LakeAquaticGeometry.Part[] parts;
    private final boolean sideways;
    private final boolean squid;
    private float movement;

    LakeAquaticModel(LakeAquaticGeometry.Part[] parts, boolean sideways, boolean squid) {
        super(squid ? RenderType::entityTranslucentCull : RenderType::entityCutout);
        this.parts = parts;
        this.sideways = sideways;
        this.squid = squid;
    }

    @Override
    public void setupAnim(T entity, float swing, float amount, float age, float yaw, float pitch) {
        movement = squid ? age : Mth.sin(age * 0.6F) * (entity.isInWater() ? 0.35F : 0.55F);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
            float red, float green, float blue, float alpha) {
        pose.pushPose();
        if (sideways) {
            pose.translate(0, 1.5, 0);
            pose.mulPose(Axis.YP.rotationDegrees(90));
            pose.translate(0, -1.5, 0);
        }
        for (var part : parts) {
            pose.pushPose();
            pose.translate(part.x(), part.y(), part.z());
            switch (part.motion()) {
                case TAIL -> pose.mulPose(Axis.YP.rotation(movement));
                case ARM -> {
                    pose.mulPose(Axis.ZP.rotation(-Mth.cos(part.angle()) * movement * 0.35F));
                    pose.mulPose(Axis.XP.rotation(-Mth.sin(part.angle()) * movement * 0.35F));
                }
                case NONE -> {}
            }
            if (part.roll() != 0) pose.mulPose(Axis.ZP.rotationDegrees(part.roll()));
            if (part.yaw() != 0) pose.mulPose(Axis.YP.rotationDegrees(part.yaw()));
            if (part.pitch() != 0) pose.mulPose(Axis.XP.rotationDegrees(part.pitch()));
            var transform = pose.last();
            for (var face : part.faces()) {
                float[] vertices = face.vertices();
                for (int i = 0; i < vertices.length; i += 5) {
                    buffer.vertex(transform.pose(), vertices[i], vertices[i + 1], vertices[i + 2])
                            .color(red, green, blue, alpha).uv(vertices[i + 3], vertices[i + 4])
                            .overlayCoords(overlay).uv2(light)
                            .normal(transform.normal(), face.nx(), face.ny(), face.nz()).endVertex();
                }
            }
            pose.popPose();
        }
        pose.popPose();
    }
}
