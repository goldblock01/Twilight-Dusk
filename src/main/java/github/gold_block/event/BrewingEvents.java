package github.gold_block.event;

import github.gold_block.TwilightDusk;
import github.gold_block.registry.ModItems;
import github.gold_block.registry.ModPotions;
import github.gold_block.util.PotionIngredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BrewingEvents {

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Ingredient iron = Ingredient.of(ModItems.RUSTED_IRON_SHEET.get());
            BrewingRecipeRegistry.addRecipe(new BrewingRecipe(
                    new PotionIngredient(Potions.AWKWARD), iron,
                    PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.CORROSION.get())));
            BrewingRecipeRegistry.addRecipe(new BrewingRecipe(
                    new PotionIngredient(ModPotions.CORROSION.get()), Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.LONG_CORROSION.get())));
            BrewingRecipeRegistry.addRecipe(new BrewingRecipe(
                    new PotionIngredient(ModPotions.CORROSION.get()), Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.STRONG_CORROSION.get())));
        });
    }
}