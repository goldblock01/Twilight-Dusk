package github.gold_block.mixin;

import github.gold_block.worldgen.CourtyardLandmark;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightforest.init.TFLandmark;
import twilightforest.util.LegacyLandmarkPlacements;

@Mixin(LegacyLandmarkPlacements.class)
public class LegacyLandmarkPlacementsMixin {

    @Inject(method = "pickVarietyLandmark", at = @At("RETURN"), cancellable = true, remap = false)
    private static void twilightDusk$courtyardFromNaga(int chunkX, int chunkZ, long seed, CallbackInfoReturnable<TFLandmark> cir) {
        TFLandmark picked = cir.getReturnValue();
        if ((picked == TFLandmark.NAGA_COURTYARD || picked == TFLandmark.LICH_TOWER) && CourtyardLandmark.replaceNaga(chunkX, chunkZ, seed)) {
            cir.setReturnValue(TFLandmark.QUEST_ISLAND);
        }
    }
}
