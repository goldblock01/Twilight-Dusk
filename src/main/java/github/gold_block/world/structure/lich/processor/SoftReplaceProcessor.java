package github.gold_block.world.structure.lich.processor;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;

public final class SoftReplaceProcessor extends StructureProcessor {
	public static final SoftReplaceProcessor INSTANCE = new SoftReplaceProcessor();
	public static final Codec<SoftReplaceProcessor> CODEC = Codec.unit(() -> INSTANCE);

	private static final TagKey<Block> WORLDGEN_REPLACEABLES =
			BlockTags.create(new ResourceLocation("twilightforest", "worldgen_replaceables"));

	private SoftReplaceProcessor() {
	}

	@Nullable
	@Override
	public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos offset, BlockPos piecePos, StructureTemplate.StructureBlockInfo originalInfo, StructureTemplate.StructureBlockInfo modifiedInfo, StructurePlaceSettings placeSettings, @Nullable StructureTemplate template) {
		BlockState blockAt = level.getBlockState(modifiedInfo.pos());

		boolean isReplaceableAt = blockAt.canBeReplaced() || blockAt.is(WORLDGEN_REPLACEABLES);

		if (isReplaceableAt) {
			return modifiedInfo;
		}

		if (!this.isFullBlock(blockAt) && this.isFullBlock(modifiedInfo.state())) {
			return modifiedInfo;
		}

		return null;
	}

	private boolean isFullBlock(BlockState state) {
		Block block = state.getBlock();
		return !(block instanceof FenceBlock || block instanceof WallBlock || block instanceof SlabBlock || block instanceof StairBlock);
	}

	@Override
	protected StructureProcessorType<?> getType() {
		return LichProcessors.SOFT_REPLACE.get();
	}
}
