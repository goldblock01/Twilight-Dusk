package github.gold_block.client;

import github.gold_block.TwilightDusk;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, value = Dist.CLIENT)
public class TrophyRotation {

    private static final float PAUSED_ANGLE = -45.0F;
    private static int ticker = 0;
    private static float rotation = PAUSED_ANGLE;

    public static float get() {
        return Minecraft.getInstance().isPaused() ? PAUSED_ANGLE : rotation;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isPaused()) {
            return;
        }
        ticker = ticker >= 359 ? 0 : ticker + 1;
        rotation = ticker + minecraft.getFrameTime();
    }
}
