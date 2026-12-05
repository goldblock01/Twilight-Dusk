package github.gold_block.world.structure.lich;

import github.gold_block.block.CoronationCarpetBlock;
import github.gold_block.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.List;

public final class LichCarpetConnections {

    private LichCarpetConnections() {
    }

    public static void refresh(LevelAccessor level, StructureTemplate template, BlockPos origin,
                               StructurePlaceSettings settings, BoundingBox chunkBounds) {
        List<StructureTemplate.StructureBlockInfo> carpets =
                template.filterBlocks(origin, settings, ModBlocks.CORONATION_CARPET.get());

        for (StructureTemplate.StructureBlockInfo info : carpets) {
            BlockPos pos = info.pos();
            if (!chunkBounds.isInside(pos)) {
                continue;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos target = pos.offset(dx, 0, dz);
                    BlockState state = level.getBlockState(target);
                    if (state.getBlock() instanceof CoronationCarpetBlock) {
                        BlockState updated = CoronationCarpetBlock.withConnections(level, target, state);
                        if (updated != state) {
                            level.setBlock(target, updated, 2);
                        }
                    }
                }
            }
        }
    }
}
