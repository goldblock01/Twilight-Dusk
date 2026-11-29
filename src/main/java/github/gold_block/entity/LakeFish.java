package github.gold_block.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public abstract class LakeFish extends Cod {
    private LakeFish(EntityType<? extends LakeFish> type, Level level) {
        super(type, level);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.getItemInHand(hand).is(Items.WATER_BUCKET)) {
            return InteractionResult.PASS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public ItemStack getBucketItemStack() {
        return ItemStack.EMPTY;
    }

    public static final class BlackCarp extends LakeFish {
        public BlackCarp(EntityType<? extends BlackCarp> type, Level level) {
            super(type, level);
        }
    }

    public static final class GlowCod extends LakeFish {
        public GlowCod(EntityType<? extends GlowCod> type, Level level) {
            super(type, level);
        }
    }
}
