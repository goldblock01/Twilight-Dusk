package github.gold_block.entity;

import github.gold_block.registry.ModEntities;
import github.gold_block.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class KnightArrow extends AbstractArrow {
    public KnightArrow(EntityType<? extends KnightArrow> type, Level level) {
        super(type, level);
    }

    public KnightArrow(Level level, LivingEntity shooter) {
        this(ModEntities.KNIGHT_ARROW.get(), shooter, level);
    }

    protected KnightArrow(EntityType<? extends KnightArrow> type, LivingEntity shooter, Level level) {
        super(type, shooter, level);
    }

    public double armorPenetration() {
        return 0.4D;
    }

    public double enchantmentPenetration() {
        return 0.1D;
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.KNIGHT_ARROW.get());
    }
}
