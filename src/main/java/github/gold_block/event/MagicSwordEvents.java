package github.gold_block.event;

import github.gold_block.TwilightDusk;
import github.gold_block.registry.ModItems;
import github.gold_block.registry.ModTags;
import github.gold_block.util.DerivedDamageSource;
import github.gold_block.util.EventGuard;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID)
public final class MagicSwordEvents {

    private static final float MAGIC_CONVERSION_RATIO = 0.25F;
    private static final float MAGIC_DAMAGE_REDUCTION = 0.2F;

    private MagicSwordEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        EventGuard.run(() -> {
            LivingEntity victim = event.getEntity();
            if (victim.level().isClientSide()) {
                return;
            }
            DamageSource source = event.getSource();
            defence(event, victim, source);
            if (source instanceof DerivedDamageSource) {
                return;
            }
            float converted = 0.0F;
            if (source.getDirectEntity() instanceof LivingEntity attacker && attacker != victim
                    && attacker.getMainHandItem().is(ModItems.MAGIC_SWORD.get())) {
                converted = attack(event);
            }
            settle(victim, source, converted);
        });
    }

    private static float attack(LivingHurtEvent event) {
        float converted = event.getAmount() * MAGIC_CONVERSION_RATIO;
        if (converted > 0.0F) {
            event.setAmount(event.getAmount() - converted);
        }
        return converted;
    }

    private static void settle(LivingEntity victim, DamageSource source, float converted) {
        if (converted <= 0.0F || !(source.getDirectEntity() instanceof LivingEntity attacker)) {
            return;
        }
        DamageSource strike = new DerivedDamageSource(attacker.damageSources().indirectMagic(attacker, attacker));
        int invulnerableTime = victim.invulnerableTime;
        victim.invulnerableTime = 0;
        victim.hurt(strike, converted);
        if (victim.invulnerableTime < invulnerableTime) {
            victim.invulnerableTime = invulnerableTime;
        }
    }

    private static void defence(LivingHurtEvent event, LivingEntity victim, DamageSource source) {
        if (source.is(ModTags.MAGIC) && victim.getMainHandItem().is(ModItems.MAGIC_SWORD.get())) {
            event.setAmount(event.getAmount() * (1.0F - MAGIC_DAMAGE_REDUCTION));
        }
    }
}
