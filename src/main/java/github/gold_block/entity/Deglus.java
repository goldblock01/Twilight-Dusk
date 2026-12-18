package github.gold_block.entity;

import github.gold_block.Config;
import github.gold_block.entity.ai.DeglusCastGoal;
import github.gold_block.entity.ai.DeglusSummonGoal;
import github.gold_block.registry.ModEntities;
import github.gold_block.registry.ModItems;
import github.gold_block.registry.ModTags;
import github.gold_block.twilightlootr.impl.BossChestHandler;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;
import twilightforest.TFConfig;
import twilightforest.advancements.TFAdvancements;
import twilightforest.entity.monster.SkeletonDruid;
import twilightforest.init.TFEntities;

public class Deglus extends Monster {
    public static final String SUMMON_TAG = "TwilightDuskSummon";
    private final List<ServerPlayer> hurtBy = new ArrayList<>();
    private static final EntityDataAccessor<Boolean> PHASE_TWO = SynchedEntityData.defineId(Deglus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CAST_TICKS = SynchedEntityData.defineId(Deglus.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SUMMON_TICKS = SynchedEntityData.defineId(Deglus.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SPELL_TICKS = SynchedEntityData.defineId(Deglus.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MELEE_TICKS = SynchedEntityData.defineId(Deglus.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACID_RAIN_TICKS = SynchedEntityData.defineId(Deglus.class, EntityDataSerializers.INT);
    private static final int MELEE_WINDUP_TICKS = 5;
    private static final double MELEE_STRIKE_REACH_SQR = 9.0;
    private static final int ACID_RAIN_ANIMATION_TICKS = 50;
    private static final int ACID_RAIN_SPAWN_TICK = 20;
    @Nullable
    private LivingEntity pendingMeleeTarget;
    private int pendingMeleeTicks;
    private double pendingCloudX;
    private double pendingCloudY;
    private double pendingCloudZ;
    private boolean acidRainSpawned;
    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossBarColor.GREEN, BossBarOverlay.NOTCHED_10);
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState summonAnimationState = new AnimationState();
    public final AnimationState spellAnimationState = new AnimationState();
    public final AnimationState meleeAnimationState = new AnimationState();
    public final AnimationState acidRainAnimationState = new AnimationState();
    public int castCooldown;
    public int summonCooldown;

    public Deglus(EntityType<? extends Deglus> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        this.setPersistenceRequired();
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(Config.deglusMaxHealth());
        this.setHealth(this.getMaxHealth());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Config.deglusAttackDamage());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 320.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PHASE_TWO, false);
        this.entityData.define(CAST_TICKS, 0);
        this.entityData.define(SUMMON_TICKS, 0);
        this.entityData.define(SPELL_TICKS, 0);
        this.entityData.define(MELEE_TICKS, 0);
        this.entityData.define(ACID_RAIN_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new DeglusSummonGoal(this));
        this.goalSelector.addGoal(2, new DeglusCastGoal(this));
        this.goalSelector.addGoal(3, new PhaseTwoMeleeGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(9, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean isPhaseTwo() {
        return this.entityData.get(PHASE_TWO);
    }

    public boolean isCastAnimPlaying() {
        return this.entityData.get(CAST_TICKS) > 0;
    }

    public boolean isSummoning() {
        return this.entityData.get(SUMMON_TICKS) > 0;
    }

    public void setCastTicks(int ticks) {
        this.entityData.set(CAST_TICKS, ticks);
    }

    public void setSummonTicks(int ticks) {
        this.entityData.set(SUMMON_TICKS, ticks);
    }

    public void setSpellTicks(int ticks) {
        this.entityData.set(SPELL_TICKS, ticks);
    }

    public void setMeleeTicks(int ticks) {
        this.entityData.set(MELEE_TICKS, ticks);
    }

    public void setAcidRainTicks(int ticks) {
        this.entityData.set(ACID_RAIN_TICKS, ticks);
    }

    public boolean isCastingAcidRain() {
        return this.entityData.get(ACID_RAIN_TICKS) > 0;
    }

    public void beginAcidRain(double x, double y, double z) {
        this.setAcidRainTicks(ACID_RAIN_ANIMATION_TICKS);
        this.pendingCloudX = x;
        this.pendingCloudY = y;
        this.pendingCloudZ = z;
        this.acidRainSpawned = false;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                goetySound("prepare_summon", SoundEvents.EVOKER_PREPARE_SUMMON),
                SoundSource.HOSTILE, 1.2F, 0.9F);
    }

    private void spawnAcidRainCloud() {
        this.acidRainSpawned = true;
        Level level = this.level();
        AcidRainCloud cloud = new AcidRainCloud(level, this.pendingCloudX, this.pendingCloudY, this.pendingCloudZ, this);
        level.addFreshEntity(cloud);
        if (level instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 12; ++i) {
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.pendingCloudX + (this.getRandom().nextDouble() - 0.5D) * 3.0D,
                        this.pendingCloudY - this.getRandom().nextDouble() * 2.0D,
                        this.pendingCloudZ + (this.getRandom().nextDouble() - 0.5D) * 3.0D,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        level.playSound(null, this.pendingCloudX, this.pendingCloudY, this.pendingCloudZ,
                goetySound("necromancer_summon", SoundEvents.EVOKER_CAST_SPELL),
                SoundSource.HOSTILE, 1.4F, 0.7F);
    }

    public void beginMeleeWindup(LivingEntity target) {
        this.swing(InteractionHand.MAIN_HAND);
        this.pendingMeleeTarget = target;
        this.pendingMeleeTicks = MELEE_WINDUP_TICKS;
    }

    @Override
    public void swing(InteractionHand hand) {
        super.swing(hand);
        if (hand == InteractionHand.MAIN_HAND && this.isPhaseTwo() && !this.isBusy()
                && this.entityData.get(MELEE_TICKS) <= 0) {
            this.setMeleeTicks(16);
        }
    }

    public void decrementCastTicks() {
        this.entityData.set(CAST_TICKS, this.entityData.get(CAST_TICKS) - 1);
    }

    public boolean isBusy() {
        return this.isCastAnimPlaying() || this.isSummoning() || this.entityData.get(SPELL_TICKS) > 0 || this.isCastingAcidRain();
    }

    public boolean isIdleOrNoAnimation() {
        return !this.isBusy() && this.entityData.get(MELEE_TICKS) <= 0;
    }

    public float getAttackSpeed() {
        return 1.0F;
    }

    public int summonCap() {
        return 7;
    }

    public int countSummons() {
        AABB area = this.getBoundingBox().inflate(48.0D);
        return this.level().getEntitiesOfClass(Mob.class, area,
                mob -> mob.getPersistentData().getBoolean(SUMMON_TAG)).size();
    }

    public void beginSummon() {
        this.setSummonTicks(36);
        this.getNavigation().stop();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                goetySound("necromancer_summon", SoundEvents.WITHER_SKELETON_AMBIENT), SoundSource.HOSTILE, 1.4F, 0.8F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.idleAnimationState.animateWhen(!this.isBusy() && this.getDeltaMovement().horizontalDistanceSqr() < 0.0025D, this.tickCount);
            this.attackAnimationState.animateWhen(this.isCastAnimPlaying(), this.tickCount);
            this.summonAnimationState.animateWhen(this.isSummoning(), this.tickCount);
            this.spellAnimationState.animateWhen(this.entityData.get(SPELL_TICKS) > 0, this.tickCount);
            this.meleeAnimationState.animateWhen(this.entityData.get(MELEE_TICKS) > 0, this.tickCount);
            this.acidRainAnimationState.animateWhen(this.isCastingAcidRain(), this.tickCount);
            if (this.tickCount % 4 == 0 && this.isSummoning()) {
                this.level().addParticle(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 2.0D,
                        this.getY() + this.random.nextDouble() * 2.0D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 2.0D, 0.0D, 0.0D, 0.0D);
            }
            return;
        }

        if (this.castCooldown > 0) {
            this.castCooldown--;
        }
        if (this.summonCooldown > 0) {
            this.summonCooldown--;
        }
        if (this.entityData.get(SPELL_TICKS) > 0) {
            this.setSpellTicks(this.entityData.get(SPELL_TICKS) - 1);
        }
        if (this.entityData.get(MELEE_TICKS) > 0) {
            this.setMeleeTicks(this.entityData.get(MELEE_TICKS) - 1);
        }
        if (this.entityData.get(ACID_RAIN_TICKS) > 0) {
            int remaining = this.entityData.get(ACID_RAIN_TICKS) - 1;
            this.setAcidRainTicks(remaining);
            if (!this.acidRainSpawned && remaining <= ACID_RAIN_SPAWN_TICK) {
                this.spawnAcidRainCloud();
            }
        }
        if (this.pendingMeleeTicks > 0) {
            this.pendingMeleeTicks--;
            if (this.pendingMeleeTicks == 0 && this.pendingMeleeTarget != null) {
                LivingEntity victim = this.pendingMeleeTarget;
                this.pendingMeleeTarget = null;
                if (victim.isAlive() && this.distanceToSqr(victim) <= MELEE_STRIKE_REACH_SQR) {
                    this.doHurtTarget(victim);
                }
            }
        }
        if (this.entityData.get(SUMMON_TICKS) > 0) {
            this.setSummonTicks(this.entityData.get(SUMMON_TICKS) - 1);
            if (!this.isPhaseTwo()) {
                this.getNavigation().stop();
                this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            }
            if (this.entityData.get(SUMMON_TICKS) == 0) {
                this.finishSummon();
            }
        }

        if (this.tickCount % 60 == 0) {
            this.heal(this.isPhaseTwo() ? 2.0F : 1.0F);
        }
        if (this.tickCount % (this.isPhaseTwo() ? 120 : 200) == 0) {
            this.healDruids();
        }
        if (this.isPhaseTwo() && this.tickCount % 20 == 0) {
            this.strengthenMinions();
        }
        if (!this.isPhaseTwo() && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.enterPhaseTwo();
        }
        this.updateHeldItem();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    private void enterPhaseTwo() {
        this.entityData.set(PHASE_TWO, true);
        this.summonCooldown = 0;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                goetySound("necromancer_laugh", SoundEvents.WITHER_SKELETON_AMBIENT), SoundSource.HOSTILE, 2.0F, 0.6F);
        this.beginSummon();
    }

    private void updateHeldItem() {
        boolean holdSword = this.isPhaseTwo() && (!this.isBusy() || this.pendingMeleeTicks > 0);
        ItemStack current = this.getMainHandItem();
        if (holdSword) {
            if (current.getItem() != ModItems.WASTELAND_BLADE.get()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WASTELAND_BLADE.get()));
            }
        } else if (!current.isEmpty()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
    }

    private void finishSummon() {
        int total = Math.min(2 + this.random.nextInt(2), Math.max(0, this.summonCap() - this.countSummons()));
        for (int i = 0; i < total; i++) {
            Mob mob = this.randomSummon();
            if (mob != null) {
                this.placeSummon(mob);
            }
        }
        this.summonCooldown = 300;
        if (total > 0) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    goetySound("necromancer_summon", SoundEvents.WITHER_SKELETON_AMBIENT), SoundSource.HOSTILE, 1.6F, 0.9F);
        }
    }

    private Mob randomSummon() {
        return switch (this.random.nextInt(3)) {
            case 0 -> new GoblinDruid(ModEntities.GOBLIN_DRUID.get(), this.level());
            case 1 -> TFEntities.SKELETON_DRUID.get().create(this.level());
            default -> this.isPhaseTwo()
                    ? EntityType.CAVE_SPIDER.create(this.level())
                    : TFEntities.HEDGE_SPIDER.get().create(this.level());
        };
    }

    private void placeSummon(Mob mob) {
        double angle = this.random.nextDouble() * Math.PI * 2.0D;
        double radius = 3.0D + this.random.nextDouble() * 2.0D;
        double x = this.getX() + Math.cos(angle) * radius;
        double z = this.getZ() + Math.sin(angle) * radius;
        mob.moveTo(x, this.getY(), z, this.random.nextFloat() * 360.0F, 0.0F);
        mob.getPersistentData().putBoolean(SUMMON_TAG, true);
        mob.setPersistenceRequired();
        ForgeEventFactory.onFinalizeSpawn(mob, (ServerLevelAccessor) this.level(),
                this.level().getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        if (this.getTarget() != null) {
            mob.setTarget(this.getTarget());
        }
        this.level().addFreshEntity(mob);
    }

    private void healDruids() {
        List<GoblinDruid> druids = this.level().getEntitiesOfClass(GoblinDruid.class,
                this.getBoundingBox().inflate(16.0D), LivingEntity::isAlive);
        for (GoblinDruid druid : druids) {
            druid.heal(1.0F);
        }
    }

    private void strengthenMinions() {
        List<Mob> minions = this.level().getEntitiesOfClass(Mob.class,
                this.getBoundingBox().inflate(32.0D),
                mob -> mob.getPersistentData().getBoolean(SUMMON_TAG) && mob.isAlive());
        for (Mob mob : minions) {
            if (mob instanceof GoblinDruid || mob instanceof CaveSpider) {
                mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0), this);
            }
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return !TFConfig.COMMON_CONFIG.bossDropChests.get();
    }

    public void die(DamageSource cause) {
        super.die(cause);
        if (this.level() instanceof ServerLevel level) {
            for (ServerPlayer player : this.hurtBy) {
                TFAdvancements.HURT_BOSS.trigger(player, this);
            }

            if ((Boolean)TFConfig.COMMON_CONFIG.bossDropChests.get()) {
                BossChestHandler.placeBossChest(level, this.chestPos(level), this, cause);
            }
        }
    }

    private BlockPos chestPos(ServerLevel level) {
        BlockPos pos = this.blockPosition();
        for (int i = 0; i < 5 && level.isEmptyBlock(pos.below()); i++) {
            pos = pos.below();
        }
        return pos;
    }

    public boolean hurt(DamageSource source, float amount) {
        float multiplier = this.resistance(source);
        boolean hurt = super.hurt(source, amount * multiplier);
        if (hurt && source.getEntity() instanceof ServerPlayer player && !this.hurtBy.contains(player)) {
            this.hurtBy.add(player);
        }

        if (hurt && this.isPhaseTwo() && !this.level().isClientSide() && this.random.nextFloat() < 0.2F) {
            this.teleportNearTarget();
        }

        return hurt;
    }

    private float resistance(DamageSource source) {
        if (source.is(ModTags.MAGIC)) {
            return 0.15F;
        }
        ResourceLocation id = source.typeHolder().unwrapKey().map(ResourceKey::location).orElse(null);
        if (id == null) {
            return 1.0F;
        }
        if ("goety".equals(id.getNamespace())) {
            return 0.15F;
        }
        return id.getPath().contains("nature") ? 0.5F : 1.0F;
    }

    private void teleportNearTarget() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        for (int attempt = 0; attempt < 12; attempt++) {
            double x = target.getX() + (this.random.nextDouble() - 0.5D) * 5.0D;
            double z = target.getZ() + (this.random.nextDouble() - 0.5D) * 5.0D;
            BlockPos base = BlockPos.containing(x, target.getY(), z);
            for (int dy = 1; dy >= -2; dy--) {
                BlockPos pos = base.offset(0, dy, 0);
                if (this.level().isEmptyBlock(pos) && this.level().isEmptyBlock(pos.above())
                        && !this.level().isEmptyBlock(pos.below())) {
                    this.teleportTo(x, pos.getY(), z);
                    this.level().playSound(null, x, pos.getY(), z,
                            SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.2F);
                    return;
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean hit = super.doHurtTarget(entity);
        if (hit && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
        }
        return hit;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("PhaseTwo", this.isPhaseTwo());
        tag.putInt("SummonCooldown", this.summonCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(PHASE_TWO, tag.getBoolean("PhaseTwo"));
        this.summonCooldown = tag.getInt("SummonCooldown");
        if (this.isPhaseTwo()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WASTELAND_BLADE.get()));
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData spawnData,
                                        @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.setPersistenceRequired();
        return data;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected float getSoundVolume() {
        return 1.2F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return goetySound("necromancer_ambient", SoundEvents.SKELETON_AMBIENT);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return goetySound("necromancer_hurt", SoundEvents.SKELETON_HURT);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return goetySound("necromancer_death", SoundEvents.SKELETON_DEATH);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(goetySound("necromancer_step", SoundEvents.SKELETON_STEP), 0.25F, 1.0F);
    }

    private static SoundEvent goetySound(String name, SoundEvent fallback) {
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("goety", name));
        return sound != null ? sound : fallback;
    }

    private static class PhaseTwoMeleeGoal extends MeleeAttackGoal {
        private final Deglus boss;

        PhaseTwoMeleeGoal(Deglus boss) {
            super(boss, 1.1D, true);
            this.boss = boss;
        }

        @Override
        public boolean canUse() {
            return this.boss.isPhaseTwo() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.boss.isPhaseTwo() && super.canContinueToUse();
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity enemy, double distToEnemySqr) {
            if (distToEnemySqr <= this.getAttackReachSqr(enemy) && this.isTimeToAttack()) {
                this.resetAttackCooldown();
                this.boss.beginMeleeWindup(enemy);
            }
        }
    }
}
