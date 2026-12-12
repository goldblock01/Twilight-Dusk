package github.gold_block.client;

import github.gold_block.entity.TowerSpirit;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

import java.lang.reflect.Field;
import java.util.List;

public class TowerSpiritModel extends HierarchicalModel<TowerSpirit> {
    private static final float FACE_U = 16.0F / 64.0F;
    private static final float FACE_V = 16.0F / 64.0F;
    private static final float CHARGING_FACE_U = 0.0F;
    private static final float CHARGING_FACE_V = 32.0F / 64.0F;
    private static Field cubesField;
    private static Field polygonsField;
    private static Field normalField;
    private static Field verticesField;
    private static Field uField;
    private static Field vField;
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart[] tentacles = new ModelPart[9];
    private boolean chargingFace;

    public TowerSpiritModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root;
        this.body = root.getChild("body");
        this.body.xScale = this.body.yScale = this.body.zScale = 0.9375F;
        for (int i = 0; i < 9; i++) this.tentacles[i] = root.getChild("body").getChild("tentacle" + i);
    }

    public void setChargingFace(boolean charging) {
        if (charging == this.chargingFace) {
            return;
        }
        float du = charging ? CHARGING_FACE_U - FACE_U : FACE_U - CHARGING_FACE_U;
        float dv = charging ? CHARGING_FACE_V - FACE_V : FACE_V - CHARGING_FACE_V;
        try {
            initReflectFields();
            List<?> cubes = (List<?>) cubesField.get(this.body);
            for (Object cube : cubes) {
                Object[] polygons = (Object[]) polygonsField.get(cube);
                for (Object polygon : polygons) {
                    org.joml.Vector3f normal = (org.joml.Vector3f) normalField.get(polygon);
                    if (normal.x() == 0.0F && normal.y() == 0.0F && normal.z() == -1.0F) {
                        Object[] vertices = (Object[]) verticesField.get(polygon);
                        for (Object vertex : vertices) {
                            uField.setFloat(vertex, uField.getFloat(vertex) + du);
                            vField.setFloat(vertex, vField.getFloat(vertex) + dv);
                        }
                    }
                }
            }
            this.chargingFace = charging;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to remap tower spirit face UV", e);
        }
    }

    private static void initReflectFields() throws ReflectiveOperationException {
        if (cubesField != null) {
            return;
        }
        try {
            cubesField = ModelPart.class.getDeclaredField("cubes");
            polygonsField = ModelPart.Cube.class.getDeclaredField("polygons");
            Class<?> polygon = Class.forName("net.minecraft.client.model.geom.ModelPart$Polygon");
            normalField = polygon.getDeclaredField("normal");
            verticesField = polygon.getDeclaredField("vertices");
            Class<?> vertex = Class.forName("net.minecraft.client.model.geom.ModelPart$Vertex");
            uField = vertex.getDeclaredField("u");
            vField = vertex.getDeclaredField("v");
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
        for (Field field : new Field[]{cubesField, polygonsField, normalField, verticesField, uField, vField}) {
            field.setAccessible(true);
        }
    }

    public static LayerDefinition createBodyLayer() { return createBodyLayer(true); }
    private static LayerDefinition createBodyLayer(boolean adult) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-8, -8, -8, 16, 16, 16), PartPose.offset(0, 16, 0));
        if (adult) body.addOrReplaceChild("inner_body", CubeListBuilder.create().texOffs(0, 32)
                .addBox(-8, -16, -8, 16, 16, 16, new CubeDeformation(-0.5F)), PartPose.offset(0, 8, 0));
        float[] x = {-3.75F, 1.25F, 6.25F, -6.25F, -1.25F, 3.75F, -3.75F, 1.25F, 6.25F};
        int[] lengths = {5, 7, 4, 5, 5, 7, 8, 8, 5};
        for (int i = 0; i < 9; i++) {
            body.addOrReplaceChild("tentacle" + i, CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-1, 0, -1, 2, lengths[i], 2), PartPose.offset(x[i], 7, (i / 3 - 1) * 5));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return this.root; }
    @Override public void setupAnim(TowerSpirit spirit, float limbSwing, float limbAmount, float age, float yaw, float pitch) {
        ModelPart body = root.getChild("body");
        body.xScale = body.yScale = body.zScale = 0.9375F;
        for (int i = 0; i < 9; i++) this.tentacles[i].xRot = 0.2F * Mth.sin(age * 0.3F + i) + 0.4F;
    }
}
