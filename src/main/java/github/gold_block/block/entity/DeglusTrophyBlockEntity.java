package github.gold_block.block.entity;

import github.gold_block.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DeglusTrophyBlockEntity extends BlockEntity {

    public DeglusTrophyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEGLUS_TROPHY.get(), pos, state);
    }
}
