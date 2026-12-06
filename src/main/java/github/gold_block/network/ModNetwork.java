package github.gold_block.network;

import github.gold_block.TwilightDusk;
import github.gold_block.client.CourtyardForceFieldClient;
import github.gold_block.item.KnightSpearItem;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent.Context;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry.ChannelBuilder;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = ChannelBuilder.named(new ResourceLocation("twilight_dusk", "main"))
        .networkProtocolVersion(() -> "1")
        .clientAcceptedVersions("1"::equals)
        .serverAcceptedVersions("1"::equals)
        .simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(ModNetwork.SpearJabPacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder(ModNetwork.SpearJabPacket::encode)
            .decoder(ModNetwork.SpearJabPacket::decode)
            .consumerMainThread(ModNetwork.SpearJabPacket::handle)
            .add();
        CHANNEL.messageBuilder(ModNetwork.CourtyardForceFieldPacket.class, 1, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(ModNetwork.CourtyardForceFieldPacket::encode)
            .decoder(ModNetwork.CourtyardForceFieldPacket::decode)
            .consumerMainThread(ModNetwork.CourtyardForceFieldPacket::handle)
            .add();
    }

    public record CourtyardForceFieldPacket(boolean active, BoundingBox box) {
        public static void encode(ModNetwork.CourtyardForceFieldPacket packet, FriendlyByteBuf buf) {
            buf.writeBoolean(packet.active);
            if (packet.active && packet.box != null) {
                buf.writeInt(packet.box.minX());
                buf.writeInt(packet.box.minY());
                buf.writeInt(packet.box.minZ());
                buf.writeInt(packet.box.maxX());
                buf.writeInt(packet.box.maxY());
                buf.writeInt(packet.box.maxZ());
            }
        }

        public static ModNetwork.CourtyardForceFieldPacket decode(FriendlyByteBuf buf) {
            boolean active = buf.readBoolean();
            BoundingBox box = active ? new BoundingBox(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt()) : null;
            return new ModNetwork.CourtyardForceFieldPacket(active, box);
        }

        public static void handle(ModNetwork.CourtyardForceFieldPacket packet, Supplier<Context> context) {
            Context ctx = context.get();
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CourtyardForceFieldClient.set(packet.active, packet.box));
            ctx.setPacketHandled(true);
        }
    }

    public record SpearJabPacket() {
        public static final ModNetwork.SpearJabPacket INSTANCE = new ModNetwork.SpearJabPacket();

        public static void encode(ModNetwork.SpearJabPacket packet, FriendlyByteBuf buf) {
        }

        public static SpearJabPacket decode(FriendlyByteBuf buf) {
            return INSTANCE;
        }

        public static void handle(ModNetwork.SpearJabPacket packet, Supplier<Context> context) {
            Context ctx = context.get();
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                ItemStack stack = player.getMainHandItem();
                if (stack.getItem() instanceof KnightSpearItem spear && KnightSpearItem.isAttackReady(player)) {
                    spear.performJab(player, stack);
                }
            }

            ctx.setPacketHandled(true);
        }
    }
}
