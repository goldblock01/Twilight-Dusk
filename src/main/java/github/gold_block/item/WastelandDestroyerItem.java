package github.gold_block.item;

import github.gold_block.util.Tooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import twilightforest.init.TFBlocks;

import java.util.List;

public class WastelandDestroyerItem extends ShearsItem {

    private static final float THORNS_MULTIPLIER = 17.0F;
    private static final float HEDGE_MULTIPLIER = 17.0F;
    private static final float TOOL_MULTIPLIER = 2.0F;

    public WastelandDestroyerItem(Properties properties) {
        super(properties);
    }

    public static boolean isThorns(BlockState state) {
        return state.is(TFBlocks.BROWN_THORNS.get()) || state.is(TFBlocks.GREEN_THORNS.get())
                || state.is(TFBlocks.BURNT_THORNS.get()) || state.is(TFBlocks.THORN_ROSE.get());
    }

    public static boolean isHedge(BlockState state) {
        return state.is(TFBlocks.HEDGE.get());
    }

    public static boolean needsForcedDrop(BlockState state) {
        return state.is(TFBlocks.BROWN_THORNS.get()) || state.is(TFBlocks.GREEN_THORNS.get())
                || state.is(TFBlocks.BURNT_THORNS.get()) || isHedge(state);
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return super.isCorrectToolForDrops(state) || isThorns(state) || isHedge(state);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float speed = super.getDestroySpeed(stack, state);
        if (isThorns(state)) {
            return speed * THORNS_MULTIPLIER;
        }
        if (isHedge(state)) {
            return speed * HEDGE_MULTIPLIER;
        }
        return speed > 1.0F || isCorrectToolForDrops(state) ? speed * TOOL_MULTIPLIER : speed;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Tooltips.append(this, tooltip);
    }
}
