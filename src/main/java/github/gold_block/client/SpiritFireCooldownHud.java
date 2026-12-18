package github.gold_block.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import github.gold_block.TwilightDusk;
import github.gold_block.entity.TowerSpirit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SpiritFireCooldownHud {
    private static final ItemStack ICON = new ItemStack(Items.FIRE_CHARGE);
    private static final ResourceLocation GRAY = new ResourceLocation(TwilightDusk.MODID, "textures/gui/spirit_fire_cooldown.png");

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) return;
        if (!mc.options.getCameraType().isFirstPerson()) return;
        if (!(player.getVehicle() instanceof TowerSpirit spirit)) return;
        if (spirit.isBaby() || !spirit.hasScepter()) return;

        GuiGraphics gui = event.getGuiGraphics();
        int x = event.getWindow().getGuiScaledWidth() / 2 - 32;
        int y = event.getWindow().getGuiScaledHeight() / 2 - 8;

        int cooldown = spirit.getFireCooldown();
        if (cooldown <= 0) {
            gui.renderItem(ICON, x, y);
            return;
        }

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        gui.blit(GRAY, x, y, 0, 0, 16, 16, 16, 16);

        int restored = Math.round(16.0F * (1.0F - (float) cooldown / TowerSpirit.FIRE_COOLDOWN_MAX));
        if (restored > 0) {
            gui.enableScissor(x, y, x + 16, y + restored);
            gui.renderItem(ICON, x, y);
            gui.disableScissor();
        }
    }
}
