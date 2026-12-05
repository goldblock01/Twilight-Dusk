package github.gold_block.client;

import github.gold_block.TwilightDusk;
import github.gold_block.compat.curios.DeglusCuriosCompat;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import github.gold_block.registry.ModItems;

import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, value = Dist.CLIENT)
public final class TrophyHeadHider {

    private static final Map<EntityModel<?>, ModelPart[]> HIDDEN = new WeakHashMap<>();

    private TrophyHeadHider() {
    }

    @SubscribeEvent
    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        EntityModel<?> model = event.getRenderer().getModel();
        if (!(model instanceof HumanoidModel<?> humanoid) || !wearsTrophy(event.getEntity())) {
            return;
        }
        HIDDEN.put(model, new ModelPart[]{humanoid.head, humanoid.hat});
        humanoid.head.visible = false;
        humanoid.hat.visible = false;
    }

    @SubscribeEvent
    public static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
        ModelPart[] parts = HIDDEN.remove(event.getRenderer().getModel());
        if (parts == null) {
            return;
        }
        parts[0].visible = true;
        if (parts[1] != null) {
            parts[1].visible = true;
        }
    }

    private static boolean wearsTrophy(LivingEntity entity) {
        if (entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.DEGLUS_TROPHY.get())) {
            return true;
        }
        return ModList.get().isLoaded("curios") && DeglusCuriosCompat.isEquipped(entity);
    }
}
