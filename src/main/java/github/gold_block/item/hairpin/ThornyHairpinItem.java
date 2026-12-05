package github.gold_block.item.hairpin;

import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public class ThornyHairpinItem extends HairpinItem {

    public ThornyHairpinItem(Properties properties) {
        super(properties);
    }

    @Override
    protected Multimap<Attribute, AttributeModifier> modifiers(UUID slotUuid) {
        Multimap<Attribute, AttributeModifier> map = super.modifiers(slotUuid);
        add(map, slotUuid, Attributes.ARMOR, "armor", 1.0D);
        return map;
    }
}
