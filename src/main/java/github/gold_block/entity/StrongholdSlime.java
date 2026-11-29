package github.gold_block.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class StrongholdSlime extends Slime {
    private static final int LARGE_SIZE = 4;
    private static final double HEALTH_PER_SQUARED_SIZE = 2.0;
    private static final double LARGE_HEALTH = LARGE_SIZE * LARGE_SIZE * HEALTH_PER_SQUARED_SIZE;
    private static final float MAX_HEALTH_SCALED_SIZE = 12.0F;
    private static final EntityDataAccessor<Float> HEALTH_SCALE = SynchedEntityData.defineId(
            StrongholdSlime.class, EntityDataSerializers.FLOAT);

    public StrongholdSlime(EntityType<? extends StrongholdSlime> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH_PER_SQUARED_SIZE);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HEALTH_SCALE, 1.0F);
    }

    @Override
    public void setSize(int size, boolean resetHealth) {
        super.setSize(size, false);
        int actualSize = this.getSize();
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(HEALTH_PER_SQUARED_SIZE * actualSize * actualSize);
        if (resetHealth) {
            this.setHealth(this.getMaxHealth());
        }
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            float maxHealth = this.getMaxHealth();
            float scale = 1.0F;
            if (maxHealth > LARGE_HEALTH) {
                float healthSize = (float) Math.sqrt(maxHealth / HEALTH_PER_SQUARED_SIZE);
                scale = Math.max(1.0F, Math.min(healthSize, MAX_HEALTH_SCALED_SIZE) / this.getSize());
            }
            // 额外最大生命值只放大实体外观和碰撞箱，分裂仍按基础体型计算。
            this.entityData.set(HEALTH_SCALE, scale);
        }
        super.tick();
    }

    public float getHealthScale() {
        return this.entityData.get(HEALTH_SCALE);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(this.getHealthScale());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (HEALTH_SCALE.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return this.isTiny() ? super.getDefaultLootTable() : BuiltInLootTables.EMPTY;
    }
}
