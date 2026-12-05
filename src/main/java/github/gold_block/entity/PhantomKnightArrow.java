package github.gold_block.entity;

import github.gold_block.registry.ModEntities;
import github.gold_block.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PhantomKnightArrow extends KnightArrow {
    private boolean restoringPierceLevel;

    public PhantomKnightArrow(EntityType<? extends PhantomKnightArrow> type, Level level) {
        super(type, level);
        super.setPierceLevel((byte) 2);
    }

    public PhantomKnightArrow(Level level, LivingEntity shooter) {
        super(ModEntities.PHANTOM_KNIGHT_ARROW.get(), shooter, level);
        super.setPierceLevel((byte) 2);
    }

    @Override
    public double armorPenetration() {
        return 0.5D;
    }

    @Override
    public double enchantmentPenetration() {
        return 0.15D;
    }

    @Override
    public void setPierceLevel(byte level) {
        int effective = restoringPierceLevel || level <= 0 ? level : Math.min(127, level + 2);
        super.setPierceLevel((byte) effective);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        restoringPierceLevel = true;
        try {
            super.readAdditionalSaveData(tag);
        } finally {
            restoringPierceLevel = false;
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.PHANTOM_KNIGHT_ARROW.get());
    }
}
