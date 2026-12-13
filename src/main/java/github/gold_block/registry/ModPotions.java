package github.gold_block.registry;

import github.gold_block.TwilightDusk;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModPotions {

    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(ForgeRegistries.POTIONS, TwilightDusk.MODID);

    public static final RegistryObject<Potion> CORROSION = POTIONS.register("corrosion",
            () -> new Potion(new MobEffectInstance(ModEffects.CORROSION.get(), 900)));

    public static final RegistryObject<Potion> LONG_CORROSION = POTIONS.register("long_corrosion",
            () -> new Potion("corrosion", new MobEffectInstance(ModEffects.CORROSION.get(), 1800)));

    public static final RegistryObject<Potion> STRONG_CORROSION = POTIONS.register("strong_corrosion",
            () -> new Potion("corrosion", new MobEffectInstance(ModEffects.CORROSION.get(), 432, 1)));
}