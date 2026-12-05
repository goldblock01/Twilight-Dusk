package github.gold_block.client;

import github.gold_block.TwilightDusk;
import github.gold_block.client.model.FreeRotationModel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class FreeRotationModelEvents {

    private static final String FREE_ROTATION = "free_rotation";

    private FreeRotationModelEvents() {
    }

    @SubscribeEvent
    public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(FREE_ROTATION, FreeRotationModel.Loader.INSTANCE);
    }
}
