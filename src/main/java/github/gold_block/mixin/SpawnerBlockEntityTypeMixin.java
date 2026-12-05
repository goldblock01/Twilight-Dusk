package github.gold_block.mixin;

import github.gold_block.registry.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityType.class)
public class SpawnerBlockEntityTypeMixin {

	@Inject(method = "isValid", at = @At("HEAD"), cancellable = true)
	private void twilight_dusk$allowSinisterSpawner(BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this == BlockEntityType.MOB_SPAWNER && state.is(ModBlocks.SINISTER_SPAWNER.get())) {
			cir.setReturnValue(true);
		}
	}
}
