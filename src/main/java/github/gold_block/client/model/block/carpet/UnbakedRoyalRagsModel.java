package github.gold_block.client.model.block.carpet;

import com.mojang.math.Transformation;
import github.gold_block.client.model.block.connected.ConnectionLogic;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.RenderTypeGroup;
import net.minecraftforge.client.model.SimpleModelState;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;
import net.minecraftforge.client.model.geometry.UnbakedGeometryHelper;
import org.joml.Vector3f;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 移植自暮色森林 1.21.1（twilightforest 4.8）的 client/model/block/carpet/UnbakedRoyalRagsModel。
 *
 * 几何与 UV 计算逐行照搬上游（包括 Y 坐标的 /16f 缩放），只把 NeoForge 1.21 的模型 API 换成
 * Forge 1.20.1 的对应类型（IUnbakedGeometry / UnbakedGeometryHelper / BlockElementFace 四参构造）。
 */
public class UnbakedRoyalRagsModel implements IUnbakedGeometry<UnbakedRoyalRagsModel> {

    private final BlockElement[][] baseElements;
    private final BlockElement[][][] faceElements;

    public UnbakedRoyalRagsModel() {
        // 底模：四个侧面的基础面（不参与 CTM）
        this.baseElements = new BlockElement[4][4];
        // 顶/底面：按方向、四分之一象限、五种连接逻辑各存一个元素
        this.faceElements = new BlockElement[2][4][5];
        Vec3i center = new Vec3i(8, 8, 8);

        for (Direction face : Direction.values()) {
            Direction[] planeDirections = ConnectionLogic.AXIS_PLANE_DIRECTIONS[face.getAxis().ordinal()];

            for (int quad = 0; quad < 4; quad++) {
                Vec3i corner = face.getNormal()
                        .offset(planeDirections[quad].getNormal())
                        .offset(planeDirections[(quad + 1) % 4].getNormal())
                        .offset(1, 1, 1).multiply(8);
                BlockElement element = new BlockElement(
                        new Vector3f(
                                (float) Math.min(center.getX(), corner.getX()),
                                (float) Math.min(center.getY(), corner.getY()) / 16f,
                                (float) Math.min(center.getZ(), corner.getZ())),
                        new Vector3f(
                                (float) Math.max(center.getX(), corner.getX()),
                                (float) Math.max(center.getY(), corner.getY()) / 16f,
                                (float) Math.max(center.getZ(), corner.getZ())),
                        Map.of(), null, true);

                if (face.getAxis().isHorizontal()) {
                    this.baseElements[face.get2DDataValue()][quad] = new BlockElement(
                            element.from, element.to,
                            Map.of(face, new BlockElementFace(face, -1, "",
                                    new BlockFaceUV(ConnectionLogic.NONE.remapUVs(element.uvsByFace(face)), 0))),
                            null, true);
                } else {
                    for (ConnectionLogic connectionType : ConnectionLogic.values()) {
                        this.faceElements[face.get3DDataValue()][quad][connectionType.ordinal()] = new BlockElement(
                                element.from, element.to,
                                Map.of(face, new BlockElementFace(face, 0, "",
                                        new BlockFaceUV(connectionType.remapUVs(element.uvsByFace(face)), 0))),
                                null, true);
                    }
                }
            }
        }
    }

    @Override
    public BakedModel bake(IGeometryBakingContext context, ModelBaker baker,
                           Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState,
                           ItemOverrides overrides, ResourceLocation modelLocation) {
        Transformation transformation = context.getRootTransform();

        if (!transformation.isIdentity()) {
            modelState = new SimpleModelState(modelState.getRotation().compose(transformation), modelState.isUvLocked());
        }

        @SuppressWarnings("unchecked")
        List<BakedQuad>[] baseQuads = (List<BakedQuad>[]) Array.newInstance(List.class, 4);
        TextureAtlasSprite baseTexture = spriteGetter.apply(context.getMaterial("wool"));

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            baseQuads[direction.get2DDataValue()] = new ArrayList<>();

            for (BlockElement element : this.baseElements[direction.get2DDataValue()]) {
                BlockElementFace face = element.faces.values().iterator().next();
                baseQuads[direction.get2DDataValue()].add(
                        UnbakedGeometryHelper.bakeElementFace(element, face, baseTexture, direction, modelState, modelLocation));
            }
        }

        // NONE 用第一张（原版地毯纹理），其余连接类型用第二张（CTM 图集）
        TextureAtlasSprite[] sprites = new TextureAtlasSprite[]{
                spriteGetter.apply(context.getMaterial("wool")),
                spriteGetter.apply(context.getMaterial("wool_ctm"))
        };

        BakedQuad[][][] quads = new BakedQuad[2][4][5];

        for (int dir = 0; dir < 2; dir++) {
            for (int quad = 0; quad < 4; quad++) {
                for (int type = 0; type < 5; type++) {
                    BlockElement element = this.faceElements[dir][quad][type];
                    BlockElementFace face = element.faces.values().iterator().next();
                    quads[dir][quad][type] = UnbakedGeometryHelper.bakeElementFace(
                            element, face, ConnectionLogic.values()[type].chooseTexture(sprites),
                            Direction.values()[dir], modelState, modelLocation);
                }
            }
        }

        ResourceLocation renderTypeHint = context.getRenderTypeHint();
        RenderTypeGroup renderTypes = renderTypeHint != null ? context.getRenderType(renderTypeHint) : RenderTypeGroup.EMPTY;
        return new RoyalRagsModel(baseQuads, quads, spriteGetter.apply(context.getMaterial("wool")),
                overrides, context.getTransforms(), renderTypes);
    }
}
