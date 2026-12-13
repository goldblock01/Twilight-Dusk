package github.gold_block.mixin;

import github.gold_block.Config;
import github.gold_block.TwilightDusk;
import github.gold_block.world.structure.lich.JigsawPlaceContext;
import github.gold_block.world.structure.lich.LichTowerFoyer;
import github.gold_block.world.structure.lich.LichTowerUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightforest.world.components.structures.type.LichTowerStructure;

@Mixin(LichTowerStructure.class)
public class LichTowerStructureMixin {

    @Inject(method = "getFirstPiece", at = @At("HEAD"), cancellable = true, remap = false)
    private void twilightDusk$newTower(Structure.GenerationContext context, RandomSource random,
                                       ChunkPos chunkPos, int x, int y, int z,
                                       CallbackInfoReturnable<StructurePiece> cir) {

        if (!Config.lichTowerRenovation()) {
            return;
        }

        Direction direction = Rotation.getRandom(random).rotate(Direction.SOUTH);
        BlockPos placePos = new BlockPos(x, LichTowerUtil.adjustForTerrain(context, x, z, 32, 4), z).relative(direction, 24);
        FrontAndTop oriented = FrontAndTop.fromFrontAndTop(Direction.UP, direction);

        JigsawPlaceContext placeContext = JigsawPlaceContext.pickPlaceableJunction(placePos, BlockPos.ZERO, oriented,
                context.structureTemplateManager(), TwilightDusk.prefix("lich_tower/tower_foyer"), "twilightforest:lich_tower/vestibule", random);

        cir.setReturnValue(placeContext == null ? null : new LichTowerFoyer(context.structureTemplateManager(), placeContext, true, random.nextBoolean()));
    }
}
