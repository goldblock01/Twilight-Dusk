package github.gold_block.entity;

import github.gold_block.Config;
import github.gold_block.registry.ModEffects;
import github.gold_block.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.fml.ModList;
import twilightforest.entity.projectile.TFThrowable;

public class WildmancerBolt extends TFThrowable {

    private static final int EFFECT_TICKS = 100;
    private static final int MAX_LIFETIME_TICKS = 100;

    private boolean loadedFromSave;

    public WildmancerBolt(EntityType<? extends WildmancerBolt> type, Level level) {
        super(type, level);
    }

    public WildmancerBolt(Level level, LivingEntity thrower) {
        super(ModEntities.WILDMANCER_BOLT.get(), level, thrower);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide() && (this.loadedFromSave || this.tickCount >= MAX_LIFETIME_TICKS)) {
            this.discard();
            return;
        }
        super.tick();
        if (this.level().isClientSide() && !this.isRemoved()) {
            this.makeTrail(ParticleTypes.HAPPY_VILLAGER, 1);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.loadedFromSave = true;
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide()) {
            return;
        }
        Entity entity = result.getEntity();
        if (entity instanceof Deglus || entity.getPersistentData().getBoolean(Deglus.SUMMON_TAG)) {
            this.discard();
            return;
        }
        Entity owner = this.getOwner();
        LivingEntity caster = owner instanceof LivingEntity living ? living : null;
        if (entity instanceof LivingEntity target) {
            target.hurt(this.level().damageSources().indirectMagic(this, owner), Config.deglusSpellDamage());
            if (target.isAlive()) {
                target.addEffect(new MobEffectInstance(ModEffects.CORROSION.get(), EFFECT_TICKS, 0), caster);
                MobEffect poison = ModList.get().isLoaded("goety") ? goetyVenom() : MobEffects.POISON;
                if (poison != null) {
                    target.addEffect(new MobEffectInstance(poison, EFFECT_TICKS, 0), caster);
                }
            }
        }
        this.discard();
    }

    private static MobEffect goetyVenom() {
        return BuiltInRegistries.MOB_EFFECT.get(new ResourceLocation("goety", "acid_venom"));
    }
}
