package github.gold_block.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class DeglusTrophyModel {

    private DeglusTrophyModel() {
    }

    public static LayerDefinition createHeadLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F), PartPose.offset(0F, -4F, 0F));
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, -9.75F, -4F, 8F, 8F, 8F, new CubeDeformation(0.5F)), PartPose.ZERO);
        hat.addOrReplaceChild("horns", CubeListBuilder.create()
                .texOffs(23, 65).addBox(-9F, -38F, 0.4F, 18F, 8F, 0F), PartPose.offset(0F, 24F, 0F));
        return LayerDefinition.create(mesh, 64, 100);
    }
}
