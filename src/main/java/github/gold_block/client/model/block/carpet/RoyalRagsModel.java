package github.gold_block.client.model.block.carpet;

import github.gold_block.client.model.block.connected.ConnectionLogic;
import github.gold_block.registry.ModBlocks;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.RenderTypeGroup;
import net.minecraftforge.client.RenderTypeHelper;
import net.minecraftforge.client.model.IDynamicBakedModel;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 移植自暮色森林 1.21.1（twilightforest 4.8）的 client/model/block/carpet/RoyalRagsModel。
 *
 * 连接关系不写进方块状态，而是在区块重建时由 getModelData 现场探测邻居（同一方块），
 * 按 ConnectionLogic 选出对应 UV 的已烘焙四边形。因此自然生成和自己放置的地毯都会有连接纹理，
 * 旧存档里残留的 8 个连接属性也会被忽略（方块本身无属性）。
 */
@SuppressWarnings("deprecation")
public class RoyalRagsModel implements IDynamicBakedModel {

    @Nullable
    private final List<BakedQuad>[] baseQuads;
    private final BakedQuad[][][] quads;
    private final TextureAtlasSprite particle;
    private final ItemOverrides overrides;
    private final ItemTransforms transforms;
    private final ChunkRenderTypeSet blockRenderTypes;
    private final List<RenderType> itemRenderTypes;
    private final List<RenderType> fabulousItemRenderTypes;
    // 上游写死只认加冕地毯自己
    private final Block[] validConnectors = {ModBlocks.CORONATION_CARPET.get()};
    private static final ModelProperty<LowlyCarpetData> DATA = new ModelProperty<>();

    public RoyalRagsModel(@Nullable List<BakedQuad>[] baseQuads, BakedQuad[][][] quads, TextureAtlasSprite particle,
                          ItemOverrides overrides, ItemTransforms transforms, RenderTypeGroup group) {
        this.baseQuads = baseQuads;
        this.quads = quads;
        this.particle = particle;
        this.overrides = overrides;
        this.transforms = transforms;
        this.blockRenderTypes = !group.isEmpty() ? ChunkRenderTypeSet.of(group.block()) : null;
        this.itemRenderTypes = !group.isEmpty() ? List.of(group.entity()) : null;
        this.fabulousItemRenderTypes = !group.isEmpty() ? List.of(group.entityFabulous()) : null;
    }

    @NotNull
    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource random,
                                    @NotNull ModelData extraData, @Nullable RenderType type) {
        if (side != null) {
            ArrayList<BakedQuad> quads = new ArrayList<>(4 + (this.baseQuads != null ? 4 : 0));
            if (side.getAxis().isHorizontal()) {
                if (this.baseQuads != null) {
                    quads.addAll(this.baseQuads[side.get2DDataValue()]);
                }
            } else {
                int faceIndex = side.get3DDataValue();
                LowlyCarpetData data = extraData.get(DATA);
                for (int quad = 0; quad < 4; ++quad) {
                    // 拿不到模型数据时退回 NONE（不显示连接纹理），不崩
                    ConnectionLogic connectionType = data != null ? data.logic[faceIndex][quad] : ConnectionLogic.NONE;
                    quads.add(this.quads[faceIndex][quad][connectionType.ordinal()]);
                }
            }

            return quads;
        } else {
            return List.of();
        }
    }

    @NotNull
    @Override
    public ModelData getModelData(@NotNull BlockAndTintGetter getter, @NotNull BlockPos pos, @NotNull BlockState state,
                                  @NotNull ModelData modelData) {
        LowlyCarpetData data = new LowlyCarpetData();

        for (Direction face : Direction.values()) {
            Direction[] directions = ConnectionLogic.AXIS_PLANE_DIRECTIONS[face.getAxis().ordinal()];
            boolean[] sideStates = new boolean[4];

            int faceIndex;
            for (faceIndex = 0; faceIndex < directions.length; faceIndex++) {
                sideStates[faceIndex] = this.shouldConnectSide(getter, pos, face, directions[faceIndex]);
            }

            faceIndex = face.get3DDataValue();

            for (int dir = 0; dir < directions.length; dir++) {
                int cornerOffset = (dir + 1) % directions.length;
                boolean side1 = sideStates[dir];
                boolean side2 = sideStates[cornerOffset];
                boolean corner = side1 && side2 && this.isCornerBlockPresent(getter, pos, face, directions[dir], directions[cornerOffset]);
                data.logic[faceIndex][dir] = dir % 2 == 0 ? ConnectionLogic.of(side1, side2, corner) : ConnectionLogic.of(side2, side1, corner);
            }
        }

        return modelData.derive().with(DATA, data).build();
    }

    private boolean shouldConnectSide(BlockAndTintGetter getter, BlockPos pos, Direction face, Direction side) {
        BlockState neighborState = getter.getBlockState(pos.relative(side));
        return Arrays.stream(this.validConnectors).anyMatch(neighborState::is)
                && Block.shouldRenderFace(neighborState, getter, pos, face, pos.relative(face));
    }

    private boolean isCornerBlockPresent(BlockAndTintGetter getter, BlockPos pos, Direction face, Direction side1, Direction side2) {
        BlockState neighborState = getter.getBlockState(pos.relative(side1).relative(side2));
        return Arrays.stream(this.validConnectors).anyMatch(neighborState::is)
                && Block.shouldRenderFace(neighborState, getter, pos, face, pos.relative(face));
    }

    @Override
    public boolean useAmbientOcclusion() {
        return true;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @NotNull
    @Override
    public TextureAtlasSprite getParticleIcon() {
        return this.particle;
    }

    @NotNull
    @Override
    public ItemOverrides getOverrides() {
        return this.overrides;
    }

    @NotNull
    @Override
    public ItemTransforms getTransforms() {
        return this.transforms;
    }

    @NotNull
    @Override
    public ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
        // 1.20.1 的默认回退为 ItemBlockRenderTypes.getRenderLayers(state)（与 IForgeBakedModel 默认实现一致）
        return this.blockRenderTypes != null ? this.blockRenderTypes : IDynamicBakedModel.super.getRenderTypes(state, rand, data);
    }

    @NotNull
    @Override
    public List<RenderType> getRenderTypes(@NotNull ItemStack stack, boolean fabulous) {
        if (!fabulous) {
            if (this.itemRenderTypes != null) {
                return this.itemRenderTypes;
            }
        } else if (this.fabulousItemRenderTypes != null) {
            return this.fabulousItemRenderTypes;
        }

        return List.of(RenderTypeHelper.getFallbackItemRenderType(stack, this, fabulous));
    }

    private static final class LowlyCarpetData {
        private final ConnectionLogic[][] logic = new ConnectionLogic[6][4];

        private LowlyCarpetData() {
        }
    }
}
