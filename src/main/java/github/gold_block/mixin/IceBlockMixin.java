package github.gold_block.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import github.gold_block.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.IceBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IceBlock.class)
public class IceBlockMixin {
    // Only the melt check needs silk-touch behavior. The loot table sees the actual tool.
    @WrapOperation(method = "playerDestroy", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getItemEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/item/ItemStack;)I"),
            require = 0)
    private int twilightDusk$keepHarvestedIceFrozen(Enchantment enchantment, ItemStack tool, Operation<Integer> original) {
        int level = original.call(enchantment, tool);
        return enchantment == Enchantments.SILK_TOUCH && tool.is(ModItems.FROSTY_PICK.get())
                ? Math.max(1, level) : level;
    }
}
