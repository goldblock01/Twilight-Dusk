package github.gold_block.mixin;

import github.gold_block.worldgen.CourtyardMapMarkers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.TFMagicMapData;
import twilightforest.item.MagicMapItem;
import twilightforest.world.registration.TFGenerationSettings;

@Mixin(MapItem.class)
public class MagicMapInventoryTickMixin {

    @Inject(method = "inventoryTick", at = @At("TAIL"))
    private void twilightDusk$addCourtyardMarkers(ItemStack stack, Level level, Entity entity, int slot, boolean selected, CallbackInfo ci) {
        if (!(stack.getItem() instanceof MagicMapItem)) return;
        if (!(level instanceof ServerLevel server)) return;
        if (!server.dimension().equals(TFGenerationSettings.DIMENSION_KEY)) return;

        TFMagicMapData data = MagicMapItem.getData(stack, level);
        if (data == null || !data.dimension.equals(level.dimension())) return;

        CourtyardMapMarkers.addMarkers(server, data);
    }
}
