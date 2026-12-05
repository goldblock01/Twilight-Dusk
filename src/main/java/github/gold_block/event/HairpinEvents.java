package github.gold_block.event;

import github.gold_block.TwilightDusk;
import github.gold_block.registry.ModItems;
import github.gold_block.registry.ModTags;
import github.gold_block.util.CurioUtil;
import github.gold_block.util.DerivedDamageSource;
import github.gold_block.util.EventGuard;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID)
public final class HairpinEvents {

    private static final float REFLECT_RATIO = 0.5F;
    private static final float MAGIC_RESISTANCE = 0.4F;
    private static final float MAGIC_DAMAGE_BONUS = 0.1F;

    private HairpinEvents() {
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        EventGuard.run(() -> {
            LivingEntity victim = event.getEntity();
            if (victim.level().isClientSide()) {
                return;
            }
            DamageSource source = event.getSource();
            boolean magic = source.is(ModTags.MAGIC);
            if (magic && CurioUtil.isWearing(victim, ModItems.CRYSTAL_FLOWER_HAIRPIN.get())) {
                event.setAmount(event.getAmount() * (1.0F - MAGIC_RESISTANCE));
            }
            LivingEntity enemy = enemyOf(source);
            if (enemy != null && enemy != victim && magic
                    && CurioUtil.isWearing(enemy, ModItems.CRYSTAL_FLOWER_HAIRPIN.get())) {
                event.setAmount(event.getAmount() * (1.0F + MAGIC_DAMAGE_BONUS));
            }
            if (source instanceof DerivedDamageSource || enemy == null || enemy == victim) {
                return;
            }
            if (!CurioUtil.isWearing(victim, ModItems.THORNY_HAIRPIN.get()) || source.is(DamageTypes.THORNS)) {
                return;
            }
            float reflected = event.getAmount() * REFLECT_RATIO;
            if (reflected <= 0.0F) {
                return;
            }
            DamageSource thorns = new DerivedDamageSource(victim.damageSources().thorns(victim));
            int invulnerableTime = enemy.invulnerableTime;
            enemy.invulnerableTime = 0;
            try {
                enemy.hurt(thorns, reflected);
            } finally {
                if (enemy.invulnerableTime < invulnerableTime) {
                    enemy.invulnerableTime = invulnerableTime;
                }
            }
        });
    }

    private static LivingEntity enemyOf(DamageSource source) {
        if (source.getEntity() instanceof LivingEntity living) {
            return living;
        }
        return source.getDirectEntity() instanceof LivingEntity living ? living : null;
    }
}
