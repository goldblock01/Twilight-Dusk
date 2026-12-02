package github.gold_block;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(TwilightDusk.MODID)
public final class TwilightDusk {
    public static final String MODID = "twilight_dusk";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TwilightDusk(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Twilight Dusk NeoForge 1.21.1 bootstrap loaded");
    }
}
