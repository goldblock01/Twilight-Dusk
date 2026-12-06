package github.gold_block.event;

import github.gold_block.TwilightDusk;
import github.gold_block.network.ModNetwork;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.network.PacketDistributor;
import twilightforest.TwilightForestMod;
import twilightforest.util.LandmarkUtil;
import twilightforest.util.PlayerHelper;

@EventBusSubscriber(modid = "twilight_dusk")
public final class CourtyardProgressionEvents {
    private static final ResourceLocation REQUIRED_ADVANCEMENT = TwilightForestMod.prefix("progress_naga");
    private static final ResourceLocation COURTYARD = TwilightDusk.prefix("wildmancer_courtyard");
    private static final Set<UUID> PROTECTED = new HashSet<>();

    private CourtyardProgressionEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerTick(PlayerTickEvent event) {
        if (event.phase == Phase.END && !event.player.level().isClientSide()) {
            ServerPlayer player = (ServerPlayer)event.player;
            BoundingBox box = protectedBox(player, player.blockPosition());
            if (box == null) {
                if (PROTECTED.remove(player.getUUID())) {
                    send(player, new ModNetwork.CourtyardForceFieldPacket(false, null));
                }
            } else {
                if (PROTECTED.add(player.getUUID()) || player.tickCount % 20 == 0) {
                    send(player, new ModNetwork.CourtyardForceFieldPacket(true, box));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerLoggedOutEvent event) {
        PROTECTED.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onBreakBlock(BreakEvent event) {
        if (isProtected(event.getPlayer(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(RightClickBlock event) {
        if (isProtected(event.getEntity(), event.getPos())) {
            event.setUseBlock(Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity living = event.getEntity();
        if (living instanceof Enemy && event.getSource().getEntity() instanceof Player player && isProtected(player, living.blockPosition())) {
            event.setCanceled(true);
        }
    }

    private static boolean isProtected(Player player, BlockPos pos) {
        if (!(player.level() instanceof ServerLevel level && !player.getAbilities().instabuild && !player.isSpectator())) {
            return false;
        } else if (!LandmarkUtil.isProgressionEnforced(level)) {
            return false;
        } else if (PlayerHelper.doesPlayerHaveRequiredAdvancements(player, new ResourceLocation[]{REQUIRED_ADVANCEMENT})) {
            return false;
        } else {
            Structure structure = structure(level);
            if (structure == null) {
                return false;
            } else {
                StructureStart start = level.structureManager().getStructureWithPieceAt(pos, structure);
                return start.isValid() && start.getBoundingBox().isInside(pos);
            }
        }
    }

    private static BoundingBox protectedBox(Player player, BlockPos pos) {
        if (!(player.level() instanceof ServerLevel level && !player.getAbilities().instabuild && !player.isSpectator())) {
            return null;
        } else if (!LandmarkUtil.isProgressionEnforced(level)) {
            return null;
        } else if (PlayerHelper.doesPlayerHaveRequiredAdvancements(player, new ResourceLocation[]{REQUIRED_ADVANCEMENT})) {
            return null;
        } else {
            Structure structure = structure(level);
            if (structure == null) {
                return null;
            } else {
                StructureStart start = level.structureManager().getStructureAt(pos, structure);
                return start.isValid() && start.getBoundingBox().isInside(pos) ? start.getBoundingBox() : null;
            }
        }
    }

    private static Structure structure(Level level) {
        Registry<Structure> structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        return (Structure)structures.get(COURTYARD);
    }

    private static void send(ServerPlayer player, ModNetwork.CourtyardForceFieldPacket packet) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
