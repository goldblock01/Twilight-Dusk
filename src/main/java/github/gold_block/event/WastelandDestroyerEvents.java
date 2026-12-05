package github.gold_block.event;

import github.gold_block.TwilightDusk;
import github.gold_block.item.WastelandDestroyerItem;
import github.gold_block.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID)
public final class WastelandDestroyerEvents {

    private static UUID hedgeBreaker;
    private static long hedgeBreakTime = -1L;

    private WastelandDestroyerEvents() {
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()
                || !event.getPlayer().getMainHandItem().is(ModItems.WASTELAND_DESTROYER.get())) {
            return;
        }
        BlockState state = event.getState();
        if (WastelandDestroyerItem.isHedge(state)) {
            hedgeBreaker = event.getPlayer().getUUID();
            hedgeBreakTime = level.getGameTime();
        }
        if (!WastelandDestroyerItem.needsForcedDrop(state)) {
            return;
        }
        BlockPos pos = event.getPos();
        event.setCanceled(true);
        Block.popResource(level, pos, new ItemStack(state.getBlock().asItem()));
        level.setBlock(pos, level.getFluidState(pos).createLegacyBlock(), 3);
        event.getPlayer().getMainHandItem().mineBlock(level, state, pos, event.getPlayer());
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()
                || !event.getSource().is(DamageTypes.CACTUS)
                || !player.getMainHandItem().is(ModItems.WASTELAND_DESTROYER.get())) {
            return;
        }
        Level level = player.level();
        if (player.getUUID().equals(hedgeBreaker) && level.getGameTime() - hedgeBreakTime <= 1) {
            event.setCanceled(true);
            return;
        }
        BlockPos pos = player.blockPosition();
        for (BlockPos around : new BlockPos[]{
                pos, pos.below(), pos.above(),
                pos.north(), pos.south(), pos.east(), pos.west()}) {
            if (WastelandDestroyerItem.isHedge(level.getBlockState(around))) {
                event.setCanceled(true);
                return;
            }
        }
        HitResult hit = player.pick(4.5D, 1.0F, false);
        if (hit instanceof BlockHitResult blockHit
                && WastelandDestroyerItem.isHedge(level.getBlockState(blockHit.getBlockPos()))) {
            event.setCanceled(true);
        }
    }
}
