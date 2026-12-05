package github.gold_block.compat.curios;

import github.gold_block.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

public final class DeglusCuriosCompat {

    private DeglusCuriosCompat() {
    }

    public static void registerRenderer() {
        CuriosRendererRegistry.register(ModItems.DEGLUS_TROPHY.get(), DeglusTrophyCurioRenderer::new);
    }

    public static boolean isEquipped(LivingEntity entity) {
        return CuriosApi.getCuriosHelper()
                .findFirstCurio(entity, stack -> stack.is(ModItems.DEGLUS_TROPHY.get()))
                .map(result -> result.slotContext().visible())
                .orElse(false);
    }
}
