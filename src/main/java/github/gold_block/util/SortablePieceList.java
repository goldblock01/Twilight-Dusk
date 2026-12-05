package github.gold_block.util;

import net.minecraft.world.level.levelgen.structure.StructurePiece;

import java.util.Comparator;

public interface SortablePieceList {

    void twilightDusk$sortPieces(Comparator<StructurePiece> comparator);
}
