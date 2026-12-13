package github.gold_block.item;

import github.gold_block.registry.ModTags;
import github.gold_block.util.PhantomTier;
import github.gold_block.util.Tooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.item.KnifeItem;

import java.util.List;

public class PhantomKnifeItem extends KnifeItem implements PhantomEnchantRestriction {

    public PhantomKnifeItem(Properties properties) {
        super(PhantomTier.PHANTOM, 1.0F, -2.0F, properties);
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return super.canApplyAtEnchantingTable(stack, enchantment)
                && !ForgeRegistries.ENCHANTMENTS.tags().getTag(ModTags.BANNED_ENCHANTS).contains(enchantment);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Tooltips.append(this, tooltip);
    }
}
