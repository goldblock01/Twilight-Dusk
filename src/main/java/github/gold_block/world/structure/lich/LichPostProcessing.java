package github.gold_block.world.structure.lich;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;

public final class LichPostProcessing {

	private LichPostProcessing() {
	}

	public static void mark(LevelReader level, BlockPos pos) {
		ChunkAccess chunk = level.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
		if (chunk instanceof ProtoChunk proto) {
			proto.markPosForPostprocessing(pos);
		}
	}
}
