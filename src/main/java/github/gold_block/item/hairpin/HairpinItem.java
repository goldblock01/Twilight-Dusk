package github.gold_block.item.hairpin;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import github.gold_block.TwilightDusk;
import github.gold_block.util.Tooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

public class HairpinItem extends Item implements ICurioItem {

    public HairpinItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    protected Multimap<Attribute, AttributeModifier> modifiers(UUID slotUuid) {
        return HashMultimap.create();
    }

    protected static void add(Multimap<Attribute, AttributeModifier> map, UUID slotUuid,
                              Attribute attribute, String name, double amount) {
        String key = TwilightDusk.MODID + ":hairpin/" + name;
        UUID uuid = UUID.nameUUIDFromBytes((slotUuid + key).getBytes(StandardCharsets.UTF_8));
        map.put(attribute, new AttributeModifier(uuid, key, amount, AttributeModifier.Operation.ADDITION));
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
        return modifiers(uuid);
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Tooltips.append(this, tooltip);
    }
}
