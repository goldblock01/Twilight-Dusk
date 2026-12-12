package github.gold_block.entity;

import github.gold_block.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public class SunsetElf extends Allay {

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(SunsetElf.class, EntityDataSerializers.INT);
    public static final int VARIANT_COUNT = 4;

    private static final float CRYSTAL_CHANCE = 0.10F;
    private static final int REGENERATION_TICKS = 200;
    private static final long INTERACTION_COOLDOWN = 300L;

    private long crystalReadyAt;

    public SunsetElf(EntityType<? extends SunsetElf> type, Level level) {
        super(type, level);
        this.entityData.set(DATA_VARIANT, this.random.nextInt(VARIANT_COUNT));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_VARIANT, 0);
    }

    public int getVariant() {
        return this.entityData.get(DATA_VARIANT);
    }

    public static boolean checkSunsetElfSpawnRules(EntityType<SunsetElf> type, LevelAccessor level,
                                                  MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON)
                && level.getRawBrightness(pos, 0) > 8;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.tickCount % 4 == 0) {
            for (int i = 0; i < 2; i++) {
                double px = this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
                double py = this.getY() + this.random.nextDouble() * this.getBbHeight();
                double pz = this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
                this.level().addParticle(ParticleTypes.END_ROD, px, py, pz, 0.0D, 0.02D, 0.0D);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).is(Items.AMETHYST_BLOCK)) {
            return InteractionResult.PASS;
        }
        if (level().isClientSide) {
            return InteractionResult.sidedSuccess(true);
        }
        long now = level().getGameTime();
        if (now < this.crystalReadyAt) {
            return InteractionResult.CONSUME;
        }
        this.crystalReadyAt = now + INTERACTION_COOLDOWN;
        player.getItemInHand(hand).shrink(1);
        if (this.random.nextFloat() < CRYSTAL_CHANCE) {
            ItemStack reward = new ItemStack(ModItems.SUNSET_CRYSTAL.get());
            if (!player.getInventory().add(reward)) {
                spawnAtLocation(reward);
            }
        } else {
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGENERATION_TICKS, 0));
        }
        return InteractionResult.sidedSuccess(false);
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public boolean wantsToPickUp(ItemStack stack) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.getVariant());
        tag.putLong("CrystalReadyAt", this.crystalReadyAt);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Variant", 99)) {
            this.entityData.set(DATA_VARIANT, Math.floorMod(tag.getInt("Variant"), VARIANT_COUNT));
        }
        if (tag.contains("CrystalReadyAt", 99)) {
            this.crystalReadyAt = tag.getLong("CrystalReadyAt");
        }
    }
}
