package github.gold_block.client;

import github.gold_block.TwilightDusk;
import github.gold_block.client.model.block.carpet.RoyalRagsModelLoader;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 注册加冕地毯的 CTM 模型加载器（twilight_dusk:royal_rags）。
 * 与 FreeRotationModelEvents 同一写法（按当前命名空间注册）。
 */
@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CarpetModelEvents {

    private static final String ROYAL_RAGS = "royal_rags";

    private CarpetModelEvents() {
    }

    @SubscribeEvent
    public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(ROYAL_RAGS, RoyalRagsModelLoader.INSTANCE);
    }
}
