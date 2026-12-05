package github.gold_block.util;

import github.gold_block.Config;
import github.gold_block.item.KnightSpearItem;
import github.gold_block.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;
import twilightforest.entity.boss.KnightPhantom;
import twilightforest.init.TFItems;

public final class PhantomKnightEquipment {

    private PhantomKnightEquipment() {
    }

    public static void upgrade(KnightPhantom knight) {
        if (clientSide(knight)) {
            return;
        }
        ItemStack held = knight.getMainHandItem();
        if (isSpear(held)) {
            if (Config.phantomKnightSpearUpgrade()) {
                knight.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.PHANTOM_KNIGHT_SPEAR.get()));
            }
            return;
        }
        if (!Config.phantomKnightTools()) {
            return;
        }
        Item phantom = phantomTool(held);
        if (phantom != null) {
            knight.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(phantom));
        }
    }

    public static void assignSpear(KnightPhantom knight) {
        if (clientSide(knight) || knight.getNumber() % 4 != 3) {
            return;
        }
        Item spear = spearItem();
        if (knight.getMainHandItem().is(spear)) {
            return;
        }
        knight.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(spear));
    }

    public static boolean holds(KnightPhantom knight, RegistryObject<Item> weapon) {
        return knight.getMainHandItem().is(weapon.get());
    }

    public static boolean isSpear(ItemStack stack) {
        return stack.getItem() instanceof KnightSpearItem;
    }

    public static Item phantomOf(ItemStack weapon) {
        if (isSpear(weapon)) {
            return Config.phantomKnightSpearRetexture() ? ModItems.PHANTOM_KNIGHT_SPEAR.get() : null;
        }
        return phantomTool(weapon);
    }

    public static Item spearItem() {
        return Config.phantomKnightSpearUpgrade()
                ? ModItems.PHANTOM_KNIGHT_SPEAR.get() : ModItems.KNIGHT_SPEAR.get();
    }

    private static Item phantomTool(ItemStack weapon) {
        if (weapon.is(TFItems.KNIGHTMETAL_SWORD.get())) {
            return ModItems.PHANTOM_SWORD.get();
        }
        if (weapon.is(TFItems.KNIGHTMETAL_AXE.get())) {
            return ModItems.PHANTOM_AXE.get();
        }
        if (weapon.is(TFItems.KNIGHTMETAL_PICKAXE.get())) {
            return ModItems.PHANTOM_PICKAXE.get();
        }
        return null;
    }

    private static boolean clientSide(KnightPhantom knight) {
        return knight.level() != null && knight.level().isClientSide();
    }
}
