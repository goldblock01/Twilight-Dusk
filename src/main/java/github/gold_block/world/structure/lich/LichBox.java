package github.gold_block.world.structure.lich;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class LichBox {

	private LichBox() {
	}

	@Nullable
	public static BoundingBox getIntersectionOfSBBs(BoundingBox box1, BoundingBox box2) {
		if (!box1.intersects(box2)) {
			return null;
		}

		return new BoundingBox(
			Math.max(box1.minX(), box2.minX()),
			Math.max(box1.minY(), box2.minY()),
			Math.max(box1.minZ(), box2.minZ()),
			Math.min(box1.maxX(), box2.maxX()),
			Math.min(box1.maxY(), box2.maxY()),
			Math.min(box1.maxZ(), box2.maxZ()));
	}

	public static BoundingBox clone(BoundingBox box) {
		return new BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
	}

	public static BoundingBox cloneWithAdjustments(BoundingBox box, int x1, int y1, int z1, int x2, int y2, int z2) {
		return new BoundingBox(box.minX() + x1, box.minY() + y1, box.minZ() + z1, box.maxX() + x2, box.maxY() + y2, box.maxZ() + z2);
	}

	public static BoundingBox extrusionFrom(BoundingBox box, Direction direction, int length) {
		return extrusionFrom(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ(), direction, length);
	}

	public static BoundingBox extrusionFrom(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, Direction direction, int length) {
		return switch (direction) {
			case WEST -> new BoundingBox(minX - length, minY, minZ, minX - 1, maxY, maxZ);
			case EAST -> new BoundingBox(maxX + 1, minY, minZ, maxX + length, maxY, maxZ);
			case DOWN -> new BoundingBox(minX, minY - length, minZ, maxX, minY - 1, maxZ);
			case UP -> new BoundingBox(minX, maxY + 1, minZ, maxX, maxY + length, maxZ);
			case NORTH -> new BoundingBox(minX, minY, minZ - length, maxX, maxY, minZ - 1);
			case SOUTH -> new BoundingBox(minX, minY, maxZ + 1, maxX, maxY, maxZ + length);
		};
	}

	public static int getSpan(BoundingBox box, Direction.Axis axis) {
		return switch (axis) {
			case X -> box.getXSpan();
			case Y -> box.getYSpan();
			case Z -> box.getZSpan();
		};
	}

	public static BoundingBox safeRetract(BoundingBox box, Direction direction, int length) {
		int span = getSpan(box, direction.getAxis());

		if (span <= length) {
			return box;
		}

		return switch (direction) {
			case WEST -> cloneWithAdjustments(box, length, 0, 0, 0, 0, 0);
			case EAST -> cloneWithAdjustments(box, 0, 0, 0, -length, 0, 0);
			case DOWN -> cloneWithAdjustments(box, 0, length, 0, 0, 0, 0);
			case UP -> cloneWithAdjustments(box, 0, 0, 0, 0, -length, 0);
			case NORTH -> cloneWithAdjustments(box, 0, 0, length, 0, 0, 0);
			case SOUTH -> cloneWithAdjustments(box, 0, 0, 0, 0, 0, -length);
		};
	}

	public static BlockPos bottomCenterOf(BoundingBox box) {
		return new BlockPos(
			box.minX() + (box.maxX() - box.minX() + 1) / 2, box.minY(), box.minZ() + (box.maxZ() - box.minZ() + 1) / 2
		);
	}

	public static BlockPos clampedInside(BoundingBox box, BlockPos toClamp) {
		return new BlockPos(Mth.clamp(toClamp.getX(), box.minX(), box.maxX()), Mth.clamp(toClamp.getY(), box.minY(), box.maxY()), Mth.clamp(toClamp.getZ(), box.minZ(), box.maxZ()));
	}

	public static int greatestAxalDistance(BoundingBox box, BlockPos pos) {
		BlockPos clamped = clampedInside(box, pos);
		return Math.max(Math.max(Math.abs(clamped.getX() - pos.getX()), Math.abs(clamped.getY() - pos.getY())), Math.abs(clamped.getZ() - pos.getZ()));
	}

	public static int horizontalManhattanDistance(BoundingBox box, BlockPos pos) {
		int xClamped = Mth.clamp(pos.getX(), box.minX(), box.maxX());
		int zClamped = Mth.clamp(pos.getZ(), box.minZ(), box.maxZ());
		return Math.abs(xClamped - pos.getX()) + Math.abs(zClamped - pos.getZ());
	}

	public static BoundingBox wrappedCoordinates(int padding, BlockPos pos1, BlockPos pos2) {
		int minX = Math.min(pos1.getX(), pos2.getX()) - padding;
		int minY = Math.min(pos1.getY(), pos2.getY()) - padding;
		int minZ = Math.min(pos1.getZ(), pos2.getZ()) - padding;
		int maxX = Math.max(pos1.getX(), pos2.getX()) + padding;
		int maxY = Math.max(pos1.getY(), pos2.getY()) + padding;
		int maxZ = Math.max(pos1.getZ(), pos2.getZ()) + padding;

		return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}

	public static BlockPos lerpPosInside(BoundingBox box, Direction.Axis axis, float delta) {
		BlockPos center = box.getCenter();

		return switch (axis) {
			case X -> new BlockPos(Mth.lerpInt(delta, box.minX(), box.maxX()), center.getY(), center.getZ());
			case Y -> new BlockPos(center.getX(), Mth.lerpInt(delta, box.minY(), box.maxY()), center.getZ());
			case Z -> new BlockPos(center.getX(), center.getY(), Mth.lerpInt(delta, box.minZ(), box.maxZ()));
		};
	}

	public static BoundingBox setY(BoundingBox box, int minY, int maxY) {
		return new BoundingBox(box.minX(), minY, box.minZ(), box.maxX(), maxY, box.maxZ());
	}

	public static List<StructurePiece> piecesOf(StructurePiecesBuilder builder) {
		return builder.build().pieces();
	}

	public static BoundingBox inflate(BoundingBox box, int x, int y, int z) {
		return new BoundingBox(box.minX() - x, box.minY() - y, box.minZ() - z, box.maxX() + x, box.maxY() + y, box.maxZ() + z);
	}
}
