package github.gold_block.mixin;

import github.gold_block.client.ScepterModels;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {

    @WrapOperation(
            require = 0,
            method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;"
                    + "Lnet/minecraft/world/item/ItemStack;IIII)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getModel("
                            + "Lnet/minecraft/world/item/ItemStack;"
                            + "Lnet/minecraft/world/level/Level;"
                            + "Lnet/minecraft/world/entity/LivingEntity;"
                            + "I)Lnet/minecraft/client/resources/model/BakedModel;"))
    private BakedModel twilight_dusk$guiModel(ItemRenderer renderer, ItemStack stack, Level level,
                                              LivingEntity entity, int seed, Operation<BakedModel> original) {
        return ScepterModels.guiModel(stack, original.call(renderer, stack, level, entity, seed));
    }
}
