package github.gold_block.event;

import github.gold_block.Config;
import java.util.Map;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent.ModifyBakingResult;
import net.minecraftforge.client.event.ModelEvent.RegisterAdditional;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = "twilight_dusk", value = Dist.CLIENT, bus = Bus.MOD)
public class SpearModelEvents {
    private static final String[] SPEARS = new String[]{"knight_spear", "phantom_knight_spear"};
    private static final String VERTICAL_SUFFIX = "_vertical";

    @SubscribeEvent
    public static void registerAdditional(RegisterAdditional event) {
        if (Config.spearVerticalModel()) {
            for (String name : SPEARS) {
                event.register(vertical(name));
            }
        }
    }

    @SubscribeEvent
    public static void modifyBakingResult(ModifyBakingResult event) {
        if (Config.spearVerticalModel()) {
            Map<ResourceLocation, BakedModel> models = event.getModels();

            for (String name : SPEARS) {
                ModelResourceLocation target = inventory(name);
                BakedModel vertical = models.get(vertical(name));
                if (vertical != null) {
                    models.put(target, vertical);
                }
            }
        }
    }

    private static ModelResourceLocation inventory(String name) {
        return new ModelResourceLocation(new ResourceLocation("twilight_dusk", name), "inventory");
    }

    private static ModelResourceLocation vertical(String name) {
        return inventory(name + "_vertical");
    }
}
