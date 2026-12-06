package github.gold_block.client;

import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import twilightforest.client.renderer.TFWeatherRenderer;

@OnlyIn(Dist.CLIENT)
public final class CourtyardForceFieldClient {
    private static boolean active;

    private CourtyardForceFieldClient() {
    }

    public static void set(boolean active, BoundingBox box) {
        CourtyardForceFieldClient.active = active;
        TFWeatherRenderer.setProtectedBox(active ? box : null);
    }

    public static boolean isActive() {
        return active;
    }
}
