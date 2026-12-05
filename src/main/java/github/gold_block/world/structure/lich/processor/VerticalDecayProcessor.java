package github.gold_block.world.structure.lich.processor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import twilightforest.block.BanisterBlock;

import java.util.Collections;
import java.util.List;

public class VerticalDecayProcessor extends StructureProcessor {
	public static final Codec<VerticalDecayProcessor> CODEC = RecordCodecBuilder.create(inst -> inst.group(
		ForgeRegistries.BLOCKS.getCodec().listOf().fieldOf("decay_blocks").forGetter(VerticalDecayProcessor::getDecayBlocks),
		Codec.FLOAT.fieldOf("decay_chance").forGetter(p -> p.decayChance)
	).apply(inst, VerticalDecayProcessor::new));

	private final List<Block> decayBlocks;
	private final float decayChance;

	public VerticalDecayProcessor(List<Block> decayBlocks, float decayChance) {
		this.decayBlocks = Collections.unmodifiableList(decayBlocks);
		this.decayChance = decayChance;
	}

	@Nullable
	@Override
	public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos offset, BlockPos piecePos, StructureTemplate.StructureBlockInfo originalInfo, StructureTemplate.StructureBlockInfo modifiedInfo, StructurePlaceSettings placeSettings, @Nullable StructureTemplate template) {
		Block block = modifiedInfo.state().getBlock();
		if (this.decayBlocks.contains(block)) {
			int lookDown = block instanceof BanisterBlock ? -1 : 0;
			BlockPos randomAt = modifiedInfo.pos().atY(modifiedInfo.pos().getY() + lookDown);

			if (placeSettings.getRandom(randomAt).nextFloat() < this.decayChance) {
				return null;
			}
		}

		return modifiedInfo;
	}

	public List<Block> getDecayBlocks() {
		return this.decayBlocks;
	}

	@Override
	protected StructureProcessorType<?> getType() {
		return LichProcessors.VERTICAL_DECAY.get();
	}
}
