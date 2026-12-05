package github.gold_block.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public class CorrosionEffect extends MobEffect {

    private static final UUID ARMOR_UUID = UUID.fromString("8f4b2a51-2c6d-4f0e-9a3b-5d7c1e0f2b64");

    public CorrosionEffect() {
        super(MobEffectCategory.HARMFUL, 0x8a6a3a);
        this.addAttributeModifier(Attributes.ARMOR, ARMOR_UUID.toString(), -2.0D,
                AttributeModifier.Operation.ADDITION);
    }
}
