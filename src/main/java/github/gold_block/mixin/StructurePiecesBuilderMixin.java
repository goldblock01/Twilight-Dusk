package github.gold_block.mixin;

import github.gold_block.util.SortablePieceList;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Comparator;
import java.util.List;

@Mixin(StructurePiecesBuilder.class)
public abstract class StructurePiecesBuilderMixin implements SortablePieceList {

    @Shadow
    private List<StructurePiece> pieces;

    @Override
    public void twilightDusk$sortPieces(Comparator<StructurePiece> comparator) {
        this.pieces.sort(comparator);
    }
}
