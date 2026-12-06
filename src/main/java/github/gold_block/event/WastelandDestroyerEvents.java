package github.gold_block.event;

import github.gold_block.TwilightDusk;
import github.gold_block.item.WastelandDestroyerItem;
import github.gold_block.registry.ModItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod;

@EventBusSubscriber(modid = "twilight_dusk")
public final class WastelandDestroyerEvents {
    private WastelandDestroyerEvents() {
    }

    @SubscribeEvent
    public static void onBreak(BreakEvent event) {
        if (event.getLevel() instanceof Level level && !level.isClientSide() && event.getPlayer().getMainHandItem().is((Item)ModItems.WASTELAND_DESTROYER.get())) {
            BlockState state = event.getState();
            if (WastelandDestroyerItem.needsForcedDrop(state)) {
                BlockPos pos = event.getPos();
                event.setCanceled(true);
                Block.popResource(level, pos, new ItemStack(state.getBlock().asItem()));
                level.setBlock(pos, level.getFluidState(pos).createLegacyBlock(), 3);
                event.getPlayer().getMainHandItem().mineBlock(level, state, pos, event.getPlayer());
            }
        }
    }
}
