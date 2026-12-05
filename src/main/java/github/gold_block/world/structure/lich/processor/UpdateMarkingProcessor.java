package github.gold_block.world.structure.lich.processor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import github.gold_block.world.structure.lich.LichPostProcessing;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public class UpdateMarkingProcessor extends StructureProcessor {
	public static final Codec<UpdateMarkingProcessor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		ForgeRegistries.BLOCKS.getCodec().listOf().fieldOf("mark_updates").forGetter(p -> p.blocksToMarkUpdate)
	).apply(instance, UpdateMarkingProcessor::new));

	private final List<Block> blocksToMarkUpdate;

	public static UpdateMarkingProcessor forBlocks(Block... blocks) {
		return new UpdateMarkingProcessor(Arrays.asList(blocks));
	}

	public UpdateMarkingProcessor(List<Block> blocksToMarkUpdate) {
		this.blocksToMarkUpdate = blocksToMarkUpdate;
	}

	@Nullable
	@Override
	public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos offset, BlockPos piecePos, StructureTemplate.StructureBlockInfo originalInfo, StructureTemplate.StructureBlockInfo modifiedInfo, StructurePlaceSettings placeSettings, @Nullable StructureTemplate template) {
		if (this.blocksToMarkUpdate.contains(modifiedInfo.state().getBlock())) {
			LichPostProcessing.mark(level, modifiedInfo.pos());
		}

		return modifiedInfo;
	}

	@Override
	protected StructureProcessorType<?> getType() {
		return LichProcessors.UPDATE_MARKING.get();
	}
}
