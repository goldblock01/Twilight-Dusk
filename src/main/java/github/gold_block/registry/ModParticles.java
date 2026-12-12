package github.gold_block.registry;

import github.gold_block.TwilightDusk;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, TwilightDusk.MODID);

    public static final RegistryObject<SimpleParticleType> SPELL_CLOUD =
            PARTICLE_TYPES.register("spell_cloud", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> ACID_DROPLET =
            PARTICLE_TYPES.register("acid_droplet", () -> new SimpleParticleType(true));
}
