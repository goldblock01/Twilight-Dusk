package github.gold_block.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.stream.Stream;

public class PotionIngredient extends Ingredient {

    private final Potion potion;
    private final ItemStack[] items;

    public PotionIngredient(Potion potion) {
        super(Stream.empty());
        this.potion = potion;
        this.items = new ItemStack[]{PotionUtils.setPotion(new ItemStack(Items.POTION), potion)};
    }

    @Override
    public boolean test(ItemStack stack) {
        return stack != null && stack.is(Items.POTION) && PotionUtils.getPotion(stack) == this.potion;
    }

    @Override
    public ItemStack[] getItems() {
        return this.items;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }
}