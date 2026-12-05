package github.gold_block.event;

import github.gold_block.Config;
import github.gold_block.TwilightDusk;
import github.gold_block.client.ScepterModels;
import github.gold_block.registry.ModItems;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ScepterRetextureEvents {

    private static final String[] TWILIGHT_SCEPTERS = {
            "fortification_scepter",
            "twilight_scepter",
            "zombie_scepter",
            "lifedrain_scepter"};

    private static final String BURST_SCEPTER = "burst_scepter";

    private static final String MODEL_3D_SUFFIX = "_3d";

    private static final String TWILIGHT_FOREST = "twilightforest";

    @SubscribeEvent
    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        boolean any3d = Config.scepter3dGui() || Config.scepter3dWorld();
        if (Config.scepterRetexture()) {
            for (String name : TWILIGHT_SCEPTERS) {
                event.register(own(name));
                if (any3d) {
                    event.register(threeD(name));
                }
            }
        }
        if (any3d) {
            event.register(threeD(BURST_SCEPTER));
        }
    }

    @SubscribeEvent
    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> models = event.getModels();
        ScepterModels.reset();

        boolean any3d = Config.scepter3dGui() || Config.scepter3dWorld();
        if (!any3d) {
            return;
        }
        boolean world3d = Config.scepter3dWorld();

        if (Config.scepterRetexture()) {
            for (String name : TWILIGHT_SCEPTERS) {
                apply(models, own(name), threeD(name), fromTwilightForest(name),
                        item(TWILIGHT_FOREST, name), world3d);
            }
        }
        apply(models, own(BURST_SCEPTER), threeD(BURST_SCEPTER), own(BURST_SCEPTER),
                ModItems.BURST_SCEPTER.get(), world3d);
    }

    private static void apply(Map<ResourceLocation, BakedModel> models,
                              ModelResourceLocation flat,
                              ModelResourceLocation threeD,
                              ModelResourceLocation target,
                              Item item,
                              boolean world3d) {
        BakedModel flatModel = models.get(flat);
        BakedModel threeDModel = models.get(threeD);
        if (flatModel == null && threeDModel == null) {
            return;
        }
        ScepterModels.put(item, flatModel, threeDModel);

        BakedModel chosen = world3d && threeDModel != null ? threeDModel : flatModel;
        if (chosen != null) {
            models.put(target, chosen);
        }
    }

    private static Item item(String namespace, String name) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace, name));
    }

    private static ModelResourceLocation own(String name) {
        return new ModelResourceLocation(new ResourceLocation(TwilightDusk.MODID, name), "inventory");
    }

    private static ModelResourceLocation threeD(String name) {
        return own(name + MODEL_3D_SUFFIX);
    }

    private static ModelResourceLocation fromTwilightForest(String name) {
        return new ModelResourceLocation(new ResourceLocation(TWILIGHT_FOREST, name), "inventory");
    }
}
