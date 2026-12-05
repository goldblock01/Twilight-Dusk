package github.gold_block.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraftforge.client.model.IModelBuilder;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.SimpleUnbakedGeometry;
import net.minecraftforge.client.model.geometry.UnbakedGeometryHelper;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class FreeRotationModel extends SimpleUnbakedGeometry<FreeRotationModel> {

    public static final String ELEMENTS_KEY = "free_elements";

    private final List<Part> parts;

    private FreeRotationModel(List<Part> parts) {
        this.parts = parts;
    }

    private record Part(BlockElement element, @Nullable Matrix4f matrix) {
    }

    @Override
    protected void addQuads(IGeometryBakingContext context, IModelBuilder<?> modelBuilder, ModelBaker baker,
                            Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState,
                            ResourceLocation modelLocation) {
        IQuadTransformer postTransform = QuadTransformers.empty();
        var rootTransform = context.getRootTransform();
        if (!rootTransform.isIdentity()) {
            postTransform = UnbakedGeometryHelper.applyRootTransform(modelState, rootTransform);
        }

        for (Part part : this.parts) {
            IQuadTransformer rotate = part.matrix() == null
                    ? QuadTransformers.empty()
                    : QuadTransformers.applying(new Transformation(part.matrix()));

            for (Map.Entry<Direction, BlockElementFace> entry : part.element().faces.entrySet()) {
                Direction direction = entry.getKey();
                BlockElementFace face = entry.getValue();
                TextureAtlasSprite sprite = spriteGetter.apply(context.getMaterial(face.texture));

                var quad = BlockModel.bakeFace(part.element(), face, sprite, direction, modelState, modelLocation);
                rotate.processInPlace(quad);
                postTransform.processInPlace(quad);

                if (face.cullForDirection == null) {
                    modelBuilder.addUnculledFace(quad);
                } else {
                    modelBuilder.addCulledFace(modelState.getRotation().rotateTransform(face.cullForDirection), quad);
                }
            }
        }
    }

    public static final class Loader implements IGeometryLoader<FreeRotationModel> {

        public static final Loader INSTANCE = new Loader();

        private Loader() {
        }

        @Override
        public FreeRotationModel read(JsonObject json, JsonDeserializationContext ctx) throws JsonParseException {
            if (!json.has(ELEMENTS_KEY)) {
                throw new JsonParseException("free_rotation 模型缺少 \"" + ELEMENTS_KEY + "\" 数组");
            }

            List<Part> parts = new ArrayList<>();
            for (JsonElement raw : GsonHelper.getAsJsonArray(json, ELEMENTS_KEY)) {
                parts.add(readPart(raw.getAsJsonObject(), ctx));
            }
            return new FreeRotationModel(parts);
        }

        private static Part readPart(JsonObject obj, JsonDeserializationContext ctx) {
            Vector3f from = readVector(obj, "from");
            Vector3f to = readVector(obj, "to");
            checkBounds(from, "from");
            checkBounds(to, "to");
            boolean shade = GsonHelper.getAsBoolean(obj, "shade", true);

            float inflate = GsonHelper.getAsFloat(obj, "inflate", 0.0F);
            if (inflate != 0.0F) {
                from.sub(inflate, inflate, inflate);
                to.add(inflate, inflate, inflate);
            }

            Map<Direction, BlockElementFace> faces = new LinkedHashMap<>();
            JsonObject faceJson = GsonHelper.getAsJsonObject(obj, "faces");
            for (Map.Entry<String, JsonElement> entry : faceJson.entrySet()) {
                Direction direction = Direction.byName(entry.getKey());
                if (direction == null) {
                    throw new JsonParseException("未知面方向: " + entry.getKey());
                }
                if (entry.getValue().isJsonNull()) {
                    continue;
                }
                BlockElementFace face = ctx.deserialize(entry.getValue(), BlockElementFace.class);
                if (face != null) {
                    faces.put(direction, face);
                }
            }
            if (faces.isEmpty()) {
                throw new JsonParseException("free_rotation 元素至少要有一个面");
            }

            Matrix4f matrix = null;
            JsonElement rotation = obj.get("rotation");
            if (rotation != null && !rotation.isJsonNull()) {
                JsonObject rot = rotation.getAsJsonObject();
                Vector3f origin = readVector(rot, "origin").mul(1.0F / 16.0F);
                Vector3f euler = readVector(rot, "euler");
                matrix = eulerMatrix(origin, euler);
            }

            return new Part(new BlockElement(from, to, faces, null, shade), matrix);
        }

        private static Matrix4f eulerMatrix(Vector3f origin, Vector3f euler) {
            return new Matrix4f()
                    .translate(origin.x, origin.y, origin.z)
                    .rotateZ(euler.z * Mth.DEG_TO_RAD)
                    .rotateY(euler.y * Mth.DEG_TO_RAD)
                    .rotateX(euler.x * Mth.DEG_TO_RAD)
                    .translate(-origin.x, -origin.y, -origin.z);
        }

        private static void checkBounds(Vector3f v, String key) {
            if (v.x < -16.0F || v.y < -16.0F || v.z < -16.0F
                    || v.x > 32.0F || v.y > 32.0F || v.z > 32.0F) {
                throw new JsonParseException(
                        "\"" + key + "\" 超出允许范围 [-16, 32]: " + v);
            }
        }

        private static Vector3f readVector(JsonObject obj, String key) {
            JsonArray array = GsonHelper.getAsJsonArray(obj, key);
            if (array.size() != 3) {
                throw new JsonParseException(key + " 需要 3 个分量，实际 " + array.size());
            }
            return new Vector3f(
                    GsonHelper.convertToFloat(array.get(0), key + "[0]"),
                    GsonHelper.convertToFloat(array.get(1), key + "[1]"),
                    GsonHelper.convertToFloat(array.get(2), key + "[2]"));
        }
    }
}
