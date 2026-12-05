package github.gold_block.event;

import github.gold_block.TwilightDusk;
import github.gold_block.world.structure.lich.StructureTemplateDefinitions;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID)
public final class ServerReloadEvents {

    private ServerReloadEvents() {
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(StructureTemplateDefinitions.INSTANCE);
    }
}
