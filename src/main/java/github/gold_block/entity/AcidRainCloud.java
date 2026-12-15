package github.gold_block.entity;

import github.gold_block.registry.ModEffects;
import github.gold_block.registry.ModEntities;
import github.gold_block.registry.ModParticles;
import github.gold_block.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class AcidRainCloud extends Entity {

    private static final EntityDataAccessor<Float> RADIUS =
            SynchedEntityData.defineId(AcidRainCloud.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(AcidRainCloud.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> OWNER_ID =
            SynchedEntityData.defineId(AcidRainCloud.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFE =
            SynchedEntityData.defineId(AcidRainCloud.class, EntityDataSerializers.INT);

    private static final float DEFAULT_RADIUS = 3.0F;
    private static final int DEFAULT_LIFE = 200;
    private static final int DAMAGE_INTERVAL = 10;
    private static final float DAMAGE = 1.5F;
    private static final int VENOM_TICKS = 60;
    private static final int CORROSION_TICKS = 40;

    public AcidRainCloud(EntityType<? extends AcidRainCloud> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public AcidRainCloud(Level level, double x, double y, double z, @Nullable LivingEntity owner) {
        this(ModEntities.ACID_RAIN_CLOUD.get(), level);
        this.setPos(x, y, z);
        this.setRadius(DEFAULT_RADIUS);
        this.setLife(DEFAULT_LIFE);
        if (owner != null) {
            this.setOwner(owner);
        }
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(RADIUS, DEFAULT_RADIUS);
        this.entityData.define(OWNER_UUID, Optional.empty());
        this.entityData.define(OWNER_ID, -1);
        this.entityData.define(LIFE, DEFAULT_LIFE);
    }

    public float getRadius() {
        return this.entityData.get(RADIUS);
    }

    public void setRadius(float radius) {
        this.entityData.set(RADIUS, Mth.clamp(radius, 0.0F, 32.0F));
    }

    public int getLife() {
        return this.entityData.get(LIFE);
    }

    public void setLife(int life) {
        this.entityData.set(LIFE, life);
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.entityData.get(OWNER_UUID).orElse(null);
    }

    public void setOwner(@Nullable LivingEntity owner) {
        if (owner != null) {
            this.entityData.set(OWNER_UUID, Optional.of(owner.getUUID()));
            this.entityData.set(OWNER_ID, owner.getId());
        }
    }

    @Nullable
    public LivingEntity getOwner() {
        UUID uuid = this.getOwnerUUID();
        if (uuid == null) {
            return null;
        }
        if (this.level().isClientSide) {
            int id = this.entityData.get(OWNER_ID);
            return id < 0 ? null : this.level().getEntity(id) instanceof LivingEntity living ? living : null;
        }
        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(uuid);
            return entity instanceof LivingEntity living ? living : null;
        }
        return null;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(this.getRadius() * 2.0F, 0.5F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (RADIUS.equals(key)) {
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            this.refreshDimensions();
            this.setPos(x, y, z);
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        this.setDeltaMovement(Vec3.ZERO);
        if (this.getLife() <= 0) {
            this.discard();
            return;
        }
        this.setLife(this.getLife() - 1);
        this.spawnCloudParticles();
        this.spawnRainParticles();
        if (this.tickCount % DAMAGE_INTERVAL == 0) {
            this.hurtBelow();
        }
    }

    private void spawnCloudParticles() {
        float radius = this.getRadius();
        float area = (float) Math.PI * radius * radius;
        for (int i = 0; (float) i < area; ++i) {
            float angle = this.random.nextFloat() * ((float) Math.PI * 2F);
            float distance = Mth.sqrt(this.random.nextFloat()) * radius;
            double x = this.getX() + Mth.cos(angle) * distance;
            double z = this.getZ() + Mth.sin(angle) * distance;
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ModParticles.SPELL_CLOUD.get(), x, this.getY(), z, 1,
                        0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    private void spawnRainParticles() {
        float radius = this.getRadius();
        float area = (float) Math.PI * radius * radius;
        for (int i = 0; (float) i < area; ++i) {
            float angle = this.random.nextFloat() * ((float) Math.PI * 2F);
            float distance = Mth.sqrt(this.random.nextFloat()) * radius;
            double x = this.getX() + Mth.cos(angle) * distance;
            double z = this.getZ() + Mth.sin(angle) * distance;
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ModParticles.ACID_DROPLET.get(), x, this.getY(), z, 1,
                        0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    private void hurtBelow() {
        AABB below = this.getBoundingBox().move(0.0D, -16.0D, 0.0D).inflate(0.0D, 16.0D, 0.0D);
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, below)) {
            if (living.getType().is(ModTags.ACID_RAIN_IMMUNE)) {
                continue;
            }
            if (!living.isAlive() || !this.hasClearPath(living)) {
                continue;
            }
            DamageSource source = this.level().damageSources().magic();
            if (living.hurt(source, DAMAGE)) {
                MobEffect acidVenom = ModList.get().isLoaded("goety") ? goetyVenom() : null;
                if (acidVenom != null) {
                    living.addEffect(new MobEffectInstance(acidVenom, VENOM_TICKS));
                }
                living.addEffect(new MobEffectInstance(ModEffects.CORROSION.get(), CORROSION_TICKS));
            }
        }
    }

    private static MobEffect goetyVenom() {
        return BuiltInRegistries.MOB_EFFECT.get(new ResourceLocation("goety", "acid_venom"));
    }

    private boolean hasClearPath(LivingEntity living) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int baseY = Mth.floor(living.getY()) + 1;
        int topY = Mth.floor(this.getY());
        for (int y = baseY; y < topY; ++y) {
            pos.set(Mth.floor(living.getX()), y, Mth.floor(living.getZ()));
            if (this.level().getBlockState(pos).blocksMotion()) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setRadius(tag.contains("Radius") ? tag.getFloat("Radius") : DEFAULT_RADIUS);
        this.setLife(tag.contains("Life") ? tag.getInt("Life") : DEFAULT_LIFE);
        if (tag.hasUUID("Owner")) {
            this.entityData.set(OWNER_UUID, Optional.of(tag.getUUID("Owner")));
        }
        if (tag.contains("OwnerId")) {
            this.entityData.set(OWNER_ID, tag.getInt("OwnerId"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Radius", this.getRadius());
        tag.putInt("Life", this.getLife());
        if (this.getOwnerUUID() != null) {
            tag.putUUID("Owner", this.getOwnerUUID());
        }
        tag.putInt("OwnerId", this.entityData.get(OWNER_ID));
    }

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
