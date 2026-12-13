package github.gold_block.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;

public class PhantomUpgradeTemplateItem extends SmithingTemplateItem {

    private static final List<ResourceLocation> BASE_SLOTS = List.of(
            new ResourceLocation("item/empty_slot_sword"),
            new ResourceLocation("item/empty_slot_axe"),
            new ResourceLocation("item/empty_slot_pickaxe"),
            new ResourceLocation("item/empty_armor_slot_helmet"),
            new ResourceLocation("item/empty_armor_slot_chestplate"));

    private static final List<ResourceLocation> ADDITION_SLOTS = List.of(
            new ResourceLocation("item/empty_armor_slot_chestplate"));

    public PhantomUpgradeTemplateItem() {
        super(Component.translatable("tooltip.twilight_dusk.phantom_upgrade.applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable("tooltip.twilight_dusk.phantom_upgrade.ingredients").withStyle(ChatFormatting.BLUE),
                Component.translatable("tooltip.twilight_dusk.phantom_upgrade.description").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.twilight_dusk.phantom_upgrade.base_slot"),
                Component.translatable("tooltip.twilight_dusk.phantom_upgrade.additions_slot"),
                BASE_SLOTS, ADDITION_SLOTS);
    }
}
