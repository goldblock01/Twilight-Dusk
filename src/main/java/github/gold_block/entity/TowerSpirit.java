package github.gold_block.entity;

import github.gold_block.item.BurstScepterItem;
import github.gold_block.item.SpiritHarnessItem;
import github.gold_block.registry.ModEntities;
import github.gold_block.registry.ModItems;
import github.gold_block.registry.ModSounds;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity.MoveFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags.Biomes;
import net.minecraftforge.common.Tags;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFItems;
import twilightforest.world.registration.TFGenerationSettings;

public class TowerSpirit extends Animal {
    private static final TagKey<Block> AVOIDS = TagKey.create(Registries.BLOCK, new ResourceLocation("twilight_dusk", "tower_spirit_avoids"));
    private static final TagKey<Item> HARNESSES = TagKey.create(Registries.ITEM, new ResourceLocation("minecraft", "harnesses"));
    private static final ResourceLocation GOETY_FOCUS = new ResourceLocation("goety", "fireball_focus");
    private int stillTimeout;
    private boolean ascending;
    private boolean tickingAge;
    public static final int FIRE_COOLDOWN_MAX = 40;
    private static final EntityDataAccessor<Boolean> DATA_STILL = SynchedEntityData.defineId(TowerSpirit.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_CHARGE = SynchedEntityData.defineId(TowerSpirit.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FIRE_COOLDOWN = SynchedEntityData.defineId(TowerSpirit.class, EntityDataSerializers.INT);

    public TowerSpirit(EntityType<? extends TowerSpirit> type, Level level) {
        super(type, level);
        this.moveControl = new SpiritMoveControl();
        this.setNoGravity(true);
    }

    public static Builder createAttributes() {
        return createMobAttributes()
            .add(Attributes.MAX_HEALTH, 30.0)
            .add(Attributes.FOLLOW_RANGE, 64.0)
            .add(Attributes.FLYING_SPEED, 0.1)
            .add(Attributes.MOVEMENT_SPEED, 0.1);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0) {
            @Override public boolean canUse() { return isBaby() && super.canUse(); }
            @Override public boolean canContinueToUse() { return isBaby() && super.canContinueToUse(); }
        });
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25,
                Ingredient.of(Items.SNOWBALL, twilightforest.init.TFItems.CARMINITE.get(),
                        twilightforest.init.TFBlocks.CARMINITE_BLOCK.get().asItem()), false) {
            @Override public boolean canUse() { return isBaby() && super.canUse(); }
            @Override public boolean canContinueToUse() { return isBaby() && super.canContinueToUse(); }
        });
        this.goalSelector.addGoal(4, new BabyFollowGoal(false));
        this.goalSelector.addGoal(5, new BabyFollowGoal(true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 1.0) {
            @Override public boolean canUse() { return isBaby() && super.canUse(); }
            @Override public boolean canContinueToUse() { return isBaby() && super.canContinueToUse(); }
        });
        this.goalSelector.addGoal(3, new FloatGoal(this) {
            @Override public boolean canUse() { return !isBaby() && !isVehicle() && !staysStill() && super.canUse(); }
        });
        this.goalSelector.addGoal(4, new SnowballTemptGoal());
        this.goalSelector.addGoal(5, new WanderGoal());
    }

    private static final EntityDataAccessor<Boolean> DATA_SCEPTER_FED =
            SynchedEntityData.defineId(TowerSpirit.class, EntityDataSerializers.BOOLEAN);
    @Override protected void defineSynchedData() {
        super.defineSynchedData(); entityData.define(DATA_STILL, false);
        entityData.define(DATA_SCEPTER_FED, false);
        entityData.define(DATA_CHARGE, 0);
        entityData.define(DATA_FIRE_COOLDOWN, 0);
    }

    @Override public AgeableMob getBreedOffspring(ServerLevel level,
            AgeableMob partner) { return ModEntities.TOWER_SPIRIT.get().create(level); }

    @Override public boolean canFallInLove() { return false; }

    @Override public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override public boolean canBreatheUnderwater() { return isBaby() || super.canBreatheUnderwater(); }

    @Override public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(isBaby() ? 0.95F : 4.0F, isBaby() ? 0.95F : 4.0F);
    }

    @Override protected float getStandingEyeHeight(Pose pose,
            EntityDimensions dimensions) { return dimensions.height * 0.65F; }

    @Override protected Component getTypeName() {
        return Component.translatable(isBaby()
                ? "entity.twilight_dusk.tower_ghastling" : "entity.twilight_dusk.tower_spirit");
    }

    @Override protected PathNavigation createNavigation(Level level) {
        var navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false); navigation.setCanFloat(true); navigation.setCanPassDoors(true);
        return navigation;
    }

    @Override protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        this.moveControl = isBaby() ? new BabyMoveControl() : new SpiritMoveControl();
        refreshDimensions();
    }

    @Override public void setAge(int age) {
        if (tickingAge && getAge() < 0) return;
        super.setAge(age);
    }

    @Override public void ageUp(int seconds, boolean forced) { }

    public boolean hasHarness() {
        return this.getItemBySlot(EquipmentSlot.CHEST).is(HARNESSES);
    }

    private float harnessSpeedScale() {
        ItemStack harness = getItemBySlot(EquipmentSlot.CHEST);
        if (!(harness.getItem() instanceof SpiritHarnessItem)) return 1.0F;
        BlockPos biomePos = blockPosition();
        if (harness.is(ModItems.ALPHA_YETI_FUR_HARNESS.get())) {
            return level().getBiome(biomePos).is(Tags.Biomes.IS_COLD) ? 1.25F : 1.0F;
        }
        if (harness.is(ModItems.NAGA_SCALE_HARNESS.get())) {
            return level().dimension().equals(TFGenerationSettings.DIMENSION_KEY)
                    || level().getBiome(biomePos).is(BiomeTags.IS_FOREST) ? 1.25F : 1.0F;
        }
        return 1.0F;
    }

    public ResourceLocation getHarnessTexture() {
        ItemStack harness = this.getItemBySlot(EquipmentSlot.CHEST);
        if (!this.hasHarness()) {
            return null;
        } else if (harness.getItem() instanceof SpiritHarnessItem spiritHarness) {
            return new ResourceLocation("twilight_dusk", "textures/entity/harness/" + spiritHarness.texture() + "_harness.png");
        } else {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(harness.getItem());
            return id == null ? null : new ResourceLocation("minecraft", "textures/entity/ghast/harness/" + id.getPath() + ".png");
        }
    }

    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isBaby() && stack.is(((Block)TFBlocks.CARMINITE_BLOCK.get()).asItem())) {
            if (this.level() instanceof ServerLevel server) {
                this.setAge(0);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                server.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + this.getBbHeight() / 2.0F, this.getZ(), 15, 0.5, 0.5, 0.5, 0.02);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!isBaby() && !hasScepter() && stack.getItem() instanceof BurstScepterItem) {
            if (!level().isClientSide) {
                entityData.set(DATA_SCEPTER_FED, true);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                playSound(ModSounds.SPIRIT_GOGGLES_UP.get(), 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!isBaby() && !hasScepter() && isFireballFocus(stack)) {
            if (!this.level().isClientSide) {
                entityData.set(DATA_SCEPTER_FED, true);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                playSound(ModSounds.SPIRIT_GOGGLES_UP.get(), 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!isBaby() && stack.is(HARNESSES) && !hasHarness()) {
            if (!level().isClientSide) {
                setItemSlot(EquipmentSlot.CHEST, stack.copyWithCount(1));
                setDropChance(EquipmentSlot.CHEST, 2.0F);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                playSound(ModSounds.SPIRIT_HARNESS_EQUIP.get(), 1, 1);
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
        } else if (!this.isBaby() && this.hasHarness() && stack.is(Items.SHEARS)) {
            if (this.isVehicle()) {
                return InteractionResult.PASS;
            } else {
                if (!this.level().isClientSide) {
                    this.spawnAtLocation(this.getItemBySlot(EquipmentSlot.CHEST));
                    this.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                    stack.hurtAndBreak(1, player, owner -> owner.broadcastBreakEvent(hand));
                    this.playSound((SoundEvent)ModSounds.SPIRIT_HARNESS_UNEQUIP.get(), 1.0F, 1.0F);
                }

                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        } else if (!this.isBaby() && this.hasHarness() && !player.isSecondaryUseActive() && this.canAddPassenger(player)) {
            if (!this.level().isClientSide) {
                player.startRiding(this);
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
        } else {
            return super.mobInteract(player, hand);
        }
    }

    @Override protected boolean canAddPassenger(Entity passenger) {
        return !isBaby() && hasHarness() && passenger instanceof Player && getPassengers().size() < 4;
    }

    @Override public LivingEntity getControllingPassenger() {
        return hasHarness() && !isBaby() && !staysStill() && getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override protected void addPassenger(Entity passenger) {
        boolean first = !isVehicle(); super.addPassenger(passenger);
        stillTimeout = 0;
        entityData.set(DATA_STILL, false);
        if (!level().isClientSide && first) playSound(ModSounds.SPIRIT_GOGGLES_DOWN.get(), 1, 1);
    }

    @Override protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        stillTimeout = 10;
        entityData.set(DATA_STILL, true);
        stopHoverMotion();
        if (!level().isClientSide && !isVehicle()) playSound(ModSounds.SPIRIT_GOGGLES_UP.get(), 1, 1);
    }

    private void stopHoverMotion() {
        ascending = false;
        setXxa(0); setYya(0); setZza(0);
        setDeltaMovement(Vec3.ZERO);
        getNavigation().stop();
        moveControl.setWantedPosition(getX(), getY(), getZ(), 0);
    }

    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STILL.equals(key) && staysStill()) stopHoverMotion();
    }

    protected void positionRider(Entity passenger, MoveFunction move) {
        int seat = this.getPassengers().indexOf(passenger);
        if (seat >= 0) {
            double[][] offsets = new double[][]{{0.0, 1.8}, {-1.8, 0.0}, {0.0, -1.8}, {1.8, 0.0}};
            Vec3 offset = new Vec3(seat < offsets.length ? offsets[seat][0] : 0.0, 3.75, seat < offsets.length ? offsets[seat][1] : 0.0)
                .yRot(-this.getYRot() * (float) (Math.PI / 180.0));
            move.accept(passenger, this.getX() + offset.x, this.getY() + offset.y + passenger.getMyRidingOffset(), this.getZ() + offset.z);
        }
    }

    @Override public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return new Vec3(getX(), getY() + getBbHeight() + 0.05, getZ());
    }

    @Override public boolean canBeCollidedWith() { return !isBaby() && isAlive(); }

    @Override public boolean canCollideWith(Entity other) {
        return !isBaby() && other instanceof Player && !isPassengerOfSameVehicle(other);
    }
    @Override public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() != null && getPassengers().contains(source.getEntity())) return false;
        return super.hurt(source, amount);
    }
    private static boolean isFireballFocus(ItemStack stack) {
        return ModList.get().isLoaded("goety") && stack.is(ForgeRegistries.ITEMS.getValue(GOETY_FOCUS));
    }

    public boolean hasScepter() { return entityData.get(DATA_SCEPTER_FED); }
    public boolean isCharging() { return entityData.get(DATA_CHARGE) > 0; }
    public int getFireCooldown() { return entityData.get(DATA_FIRE_COOLDOWN); }

    public void fire(Player player, float yaw, float pitch) {
        if (isBaby() || !hasScepter() || getFireCooldown() > 0 || !isVehicle()) {
            return;
        }
        if (player.getRootVehicle() != this) {
            return;
        }
        float pitchRad = pitch * Mth.DEG_TO_RAD;
        float yawRad = yaw * Mth.DEG_TO_RAD;
        Vec3 look = new Vec3(-Mth.sin(yawRad) * Mth.cos(pitchRad),
                -Mth.sin(pitchRad), Mth.cos(yawRad) * Mth.cos(pitchRad));
        Vec3 eye = player.getEyePosition();
        Vec3 far = eye.add(look.scale(64.0D));
        Vec3 target;
        LivingEntity aimed = findAimedEntity(player, eye, far);
        if (aimed != null) {
            target = aimed.getBoundingBox().getCenter();
        } else {
            HitResult hit = level().clip(new ClipContext(eye, far,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            target = hit.getType() == HitResult.Type.MISS ? far : hit.getLocation();
        }
        Vec3 mouth = new Vec3(getX() + look.x * 4.0D, getY(0.5D) + 0.5D, getZ() + look.z * 4.0D);
        if (target.distanceToSqr(mouth) < 4.0D) target = eye.add(look.scale(24.0D));
        Vec3 direction = target.subtract(mouth).normalize();
        SpiritFireball fireball = new SpiritFireball(level(), player, direction);
        fireball.setPos(mouth);
        level().addFreshEntity(fireball);
        playSound(net.minecraft.sounds.SoundEvents.GHAST_SHOOT, 2.0F, 1.0F);
        entityData.set(DATA_CHARGE, 12);
        entityData.set(DATA_FIRE_COOLDOWN, FIRE_COOLDOWN_MAX);
    }

    private LivingEntity findAimedEntity(Player player, Vec3 eye, Vec3 far) {
        AABB search = player.getBoundingBox().expandTowards(far.subtract(eye)).inflate(1.0D);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level().getEntitiesOfClass(LivingEntity.class, search,
                e -> e != player && e != this && e.isAlive() && !e.isSpectator())) {
            Vec3 hit = entity.getBoundingBox().inflate(0.3D).clip(eye, far).orElse(null);
            if (hit != null) {
                double dist = eye.distanceToSqr(hit);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = entity;
                }
            }
        }
        return best;
    }

    public void setAscending(boolean ascending) { this.ascending = ascending; }

    @Override protected Vec3 getRiddenInput(Player player, Vec3 input) {
        float forward = player.zza;
        float pitch = player.getXRot() * Mth.DEG_TO_RAD;
        double multiplier = forward < 0 ? -0.5 : forward > 0 ? 1 : 0;
        double vertical = -Math.sin(pitch) * multiplier + (ascending ? 0.5 : 0);
        return new Vec3(player.xxa, vertical, Math.cos(pitch) * multiplier)
                .scale(3.9F * getAttributeValue(Attributes.MOVEMENT_SPEED));
    }

    @Override protected float getRiddenSpeed(Player player) { return (float) getAttributeValue(Attributes.FLYING_SPEED) * 5 / 3; }

    @Override protected void tickRidden(Player player, Vec3 input) {
        float yaw = getYRot() + Mth.wrapDegrees(player.getYRot() - getYRot()) * 0.08F;
        setRot(yaw, player.getXRot() * 0.5F); yBodyRot = yaw; yHeadRot = yaw;
    }

    public boolean staysStill() { return entityData.get(DATA_STILL); }

    @Override
    public void aiStep() {
        tickingAge = true;
        try { super.aiStep(); } finally { tickingAge = false; }
        if (this.level().isClientSide) return;
        if (getFireCooldown() > 0) entityData.set(DATA_FIRE_COOLDOWN, getFireCooldown() - 1);
        if (entityData.get(DATA_CHARGE) > 0) entityData.set(DATA_CHARGE, entityData.get(DATA_CHARGE) - 1);
        if (this.stillTimeout > 0 && this.tickCount > 60) this.stillTimeout--;
        AABB box = this.getBoundingBox();
        AABB above = new AABB(box.minX - 1, box.maxY, box.minZ - 1,
                box.maxX + 1, box.maxY + box.getYsize() / 2, box.maxZ + 1);
        if (!isBaby() && !this.level().getEntitiesOfClass(Player.class, above, p -> !p.isSpectator() && p.getRootVehicle() != this).isEmpty()) {
            this.stillTimeout = 10;
        }
        entityData.set(DATA_STILL, this.stillTimeout > 0);
        if (this.staysStill()) {
            this.setDeltaMovement(Vec3.ZERO);
            this.getNavigation().stop();
            this.setYRot(this.getYRot() - wrapQuarterTurn(this.getYRot()));
        }
        if (!this.isLeashed() && !this.isVehicle() && (!this.hasRestriction()
                || !this.getRestrictCenter().closerThan(this.blockPosition(), 80))) {
            this.restrictTo(this.blockPosition(), 64);
        }
        if (this.isAlive() && this.hurtTime == 0 && this.getHealth() < this.getMaxHealth()) {
            BlockPos pos = this.blockPosition();
            boolean precipitation = this.level().isRaining() && this.level().canSeeSky(pos)
                    && this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY()
                    && this.level().getBiome(pos).value().getPrecipitationAt(pos)
                    != Biome.Precipitation.NONE;
            boolean fast = this.level().dimensionType().hasSkyLight() && (this.getY() >= 192.0 || precipitation);
            if (this.tickCount % (fast ? 20 : 600) == 0) this.heal(1.0F);
        }
    }

    private static float wrapQuarterTurn(float angle) {
        float wrapped = angle % 90.0F;
        if (wrapped >= 45) wrapped -= 90;
        if (wrapped < -45) wrapped += 90;
        return wrapped;
    }

    @Override
    public void travel(Vec3 input) {
        if (!isBaby() && staysStill()) {
            setDeltaMovement(Vec3.ZERO);
            calculateEntityAnimation(false);
            return;
        }
        if (this.isControlledByLocalInstance()) {
            this.moveRelative((float) this.getAttributeValue(Attributes.FLYING_SPEED) * 5.0F / 3.0F * harnessSpeedScale(), input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.91));
        }
        this.calculateEntityAnimation(false);
    }

    @Override protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) { }

    @Override public boolean onClimbable() { return false; }

    @Override protected SoundEvent getAmbientSound() { return isBaby() ? ModSounds.GHASTLING_AMBIENT.get() : ModSounds.TOWER_SPIRIT_AMBIENT.get(); }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return isBaby() ? ModSounds.GHASTLING_HURT.get() : ModSounds.TOWER_SPIRIT_HURT.get(); }

    @Override protected SoundEvent getDeathSound() { return isBaby() ? ModSounds.GHASTLING_DEATH.get() : ModSounds.TOWER_SPIRIT_DEATH.get(); }

    @Override public SoundSource getSoundSource() { return SoundSource.NEUTRAL; }

    @Override public float getVoicePitch() { return 1.0F; }

    @Override protected boolean shouldStayCloseToLeashHolder() { return false; }

    @Override public boolean removeWhenFarAway(double distance) { return false; }

    @Override public int getMaxSpawnClusterSize() { return 1; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("StillTimeout", this.stillTimeout);
        tag.putBoolean("ScepterFed", this.hasScepter());
        if (this.hasRestriction()) tag.putLong("WanderCenter", this.getRestrictCenter().asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.stillTimeout = Mth.clamp(tag.getInt("StillTimeout"), 0, 10);
        entityData.set(DATA_SCEPTER_FED, tag.getBoolean("ScepterFed"));
        if (tag.contains("WanderCenter")) this.restrictTo(BlockPos.of(tag.getLong("WanderCenter")), 64);
        this.setNoGravity(true);
        entityData.set(DATA_STILL, this.stillTimeout > 0);
        this.moveControl = isBaby() ? new BabyMoveControl() : new SpiritMoveControl();
    }

    private boolean isTemptingFood(ItemStack stack) {
        return stack.is(Items.SNOWBALL) || stack.is(twilightforest.init.TFItems.CARMINITE.get())
                || stack.is(twilightforest.init.TFBlocks.CARMINITE_BLOCK.get().asItem());
    }

    public double getPassengerCameraDistance() { return Math.max(8.0, getBbWidth() * 2.0); }

    private class BabyFollowGoal extends Goal {
        private final boolean adult;
        private LivingEntity target;

        BabyFollowGoal(boolean adult) {
            this.adult = adult;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override public boolean canUse() {
            if (!isBaby() || isLeashed() || isPassenger()) return false;
            var box = getBoundingBox().inflate(16);
            target = adult
                    ? level().getEntitiesOfClass(TowerSpirit.class, box,
                            spirit -> spirit != TowerSpirit.this && spirit.isAlive() && !spirit.isBaby()
                                    && distanceToSqr(spirit) <= 256 && getSensing().hasLineOfSight(spirit))
                            .stream().min(Comparator.comparingDouble(TowerSpirit.this::distanceToSqr)).orElse(null)
                    : level().getEntitiesOfClass(Player.class, box,
                            player -> player.isAlive() && !player.isSpectator() && distanceToSqr(player) <= 256
                                    && getSensing().hasLineOfSight(player))
                            .stream().min(Comparator.comparingDouble(TowerSpirit.this::distanceToSqr)).orElse(null);
            return target != null && distanceToSqr(target) > 9;
        }

        @Override public boolean canContinueToUse() {
            return isBaby() && !isLeashed() && !isPassenger() && target != null && target.isAlive()
                    && (!(target instanceof Player player) || !player.isSpectator())
                    && distanceToSqr(target) > 9 && distanceToSqr(target) <= 256
                    && getSensing().hasLineOfSight(target);
        }

        @Override public void tick() {
            getLookControl().setLookAt(target, 10, 40);
            getNavigation().moveTo(target, 1.1);
        }

        @Override public void stop() {
            target = null;
            getNavigation().stop();
        }
    }

    private class BabyMoveControl extends MoveControl {
        BabyMoveControl() { super(TowerSpirit.this); }

        @Override public void tick() {
            setXxa(0); setYya(0); setZza(0);
            if (operation != Operation.MOVE_TO || isPassenger()) {
                setDeltaMovement(getDeltaMovement().scale(0.8));
                return;
            }
            operation = Operation.WAIT;
            Vec3 delta = new Vec3(wantedX - getX(), wantedY - getY(), wantedZ - getZ());
            if (delta.lengthSqr() < 0.04) {
                setDeltaMovement(getDeltaMovement().scale(0.5));
                return;
            }
            double speed = getAttributeValue(Attributes.FLYING_SPEED) * speedModifier * 3;
            Vec3 velocity = delta.normalize().scale(Math.min(speed, delta.length()));
            setDeltaMovement(getDeltaMovement().lerp(velocity, 0.25));
            float yaw = -(float) Mth.atan2(delta.x, delta.z) * Mth.RAD_TO_DEG;
            setYRot(getYRot() + Mth.wrapDegrees(yaw - getYRot()) * 0.2F);
            yBodyRot = getYRot(); yHeadRot = getYRot();
        }
    }

    private class SnowballTemptGoal extends Goal {
        private Player player;

        SnowballTemptGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        private boolean holdsSnowball(Player p) {
            return p.isAlive() && !p.isSpectator() && (isTemptingFood(p.getMainHandItem())
                    || isTemptingFood(p.getOffhandItem()) || !hasHarness()
                    && (p.getMainHandItem().getItem() instanceof SpiritHarnessItem
                    || p.getOffhandItem().getItem() instanceof SpiritHarnessItem));
        }

        @Override public boolean canUse() {
            if (isBaby() || isVehicle() || staysStill()) return false;
            this.player = level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(16), this::holdsSnowball)
                    .stream().filter(p -> distanceToSqr(p) <= 256)
                    .min(Comparator.comparingDouble(p -> distanceToSqr(p))).orElse(null);
            return this.player != null;
        }

        @Override public boolean canContinueToUse() {
            return !isBaby() && !isVehicle() && !staysStill() && this.player != null && this.player.isAlive()
                    && this.holdsSnowball(this.player) && distanceToSqr(this.player) <= 256;
        }

        @Override public void tick() {
            getLookControl().setLookAt(this.player, 10, 40);
            if (distanceToSqr(this.player) > 49) {
                moveControl.setWantedPosition(this.player.getX(), this.player.getY() + 0.5, this.player.getZ(), 1);
            } else {
                setDeltaMovement(getDeltaMovement().scale(0.5));
                moveControl.setWantedPosition(getX(), getY(), getZ(), 1);
            }
        }

        @Override public void stop() { this.player = null; }
    }

    private class SpiritMoveControl extends MoveControl {
        private int floatDuration;

        SpiritMoveControl() { super(TowerSpirit.this); }

        @Override public void tick() {
            if (isVehicle() || staysStill()) { this.operation = Operation.WAIT; setDeltaMovement(Vec3.ZERO); return; }
            if (this.operation != Operation.MOVE_TO || this.floatDuration-- > 0) return;
            this.floatDuration += random.nextInt(5) + 2;
            Vec3 delta = new Vec3(this.wantedX - getX(), this.wantedY - getY(), this.wantedZ - getZ());
            if (delta.lengthSqr() < 1) { this.operation = Operation.WAIT; return; }
            if (delta.lengthSqr() > 4096) { this.operation = Operation.WAIT; return; }
            Vec3 step = delta.normalize();
            AABB box = getBoundingBox();
            for (int i = 1; i <= Mth.ceil(delta.length()); i++) {
                AABB next = box.move(step.scale(i));
                if (!level().hasChunksAt(BlockPos.containing(next.minX, next.minY, next.minZ),
                        BlockPos.containing(next.maxX, next.maxY, next.maxZ))) {
                    this.operation = Operation.WAIT; return;
                }
                if (!level().noCollision(TowerSpirit.this, next)) { this.operation = Operation.WAIT; return; }
                for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(next.minX, next.minY, next.minZ),
                        BlockPos.containing(next.maxX, next.maxY, next.maxZ))) {
                    var state = level().getBlockState(pos);
                    if (!state.getFluidState().isEmpty() || state.is(AVOIDS)) {
                        this.operation = Operation.WAIT; return;
                    }
                }
            }
            setDeltaMovement(getDeltaMovement().add(step.scale(getAttributeValue(Attributes.FLYING_SPEED) * 5 / 3 * harnessSpeedScale())));
            float yaw = -(float) Mth.atan2(delta.x, delta.z) * Mth.RAD_TO_DEG;
            setYRot(yaw);
            yBodyRot = yaw;
            yHeadRot = yaw;
        }
    }

    private class WanderGoal extends Goal {
        WanderGoal() { this.setFlags(EnumSet.of(Flag.MOVE)); }

        @Override public boolean canUse() {
            if (isBaby() || isVehicle() || staysStill()) return false;
            if (!moveControl.hasWanted()) return true;
            double distance = new Vec3(moveControl.getWantedX(), moveControl.getWantedY(), moveControl.getWantedZ())
                    .distanceToSqr(position());
            return distance < 1 || distance > 3600;
        }

        @Override public boolean canContinueToUse() { return false; }

        @Override public void start() {
            Vec3 target = position();
            for (int i = 0; i < 64; i++) {
                Vec3 candidate = position().add((random.nextFloat() * 2 - 1) * 16,
                        (random.nextFloat() * 2 - 1) * 16, (random.nextFloat() * 2 - 1) * 16);
                if (hasRestriction() && !isWithinRestriction(BlockPos.containing(candidate))) continue;
                BlockPos pos = BlockPos.containing(candidate);
                if (!level().hasChunkAt(pos) || !level().isEmptyBlock(pos)) continue;
                target = candidate;
                boolean nearBlock = false;
                for (var direction : Direction.values()) {
                    for (int n = 1; n < 16; n++) {
                        BlockPos neighbor = pos.relative(direction, n);
                        if (!level().hasChunkAt(neighbor)) break;
                        if (!level().isEmptyBlock(neighbor)) { nearBlock = true; break; }
                    }
                    if (nearBlock) break;
                }
                if (nearBlock) {
                    moveControl.setWantedPosition(target.x, target.y, target.z, 1);
                    return;
                }
            }
            BlockPos pos = BlockPos.containing(target);
            if (!level().hasChunkAt(pos)) return;
            int surface = level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
            if (surface < target.y && surface > level().getMinBuildHeight()) {
                target = new Vec3(target.x, getY() - Math.abs(getY() - target.y), target.z);
            }
            moveControl.setWantedPosition(target.x, target.y, target.z, 1);
        }
    }
}
