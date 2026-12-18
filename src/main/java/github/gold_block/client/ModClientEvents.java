package github.gold_block.client;

import github.gold_block.TwilightDusk;
import github.gold_block.client.particle.AcidDropletParticle;
import github.gold_block.client.particle.SpellCloudParticle;
import github.gold_block.item.flask.FlaskBehavior;
import github.gold_block.item.flask.FlaskTooltip;
import github.gold_block.registry.ModBlockEntities;
import github.gold_block.registry.ModBlocks;
import github.gold_block.registry.ModEntities;
import github.gold_block.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.FrogRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import twilightforest.client.renderer.entity.CustomProjectileTextureRenderer;
import twilightforest.client.renderer.entity.DefaultArrowRenderer;
import twilightforest.init.TFEntities;
import twilightforest.init.TFItems;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SPELL_CLOUD.get(), SpellCloudParticle.ColorProvider::new);
        event.registerSpriteSet(ModParticles.ACID_DROPLET.get(), AcidDropletParticle.Provider::new);
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GoblinDruidRenderer.LAYER, GoblinDruidModel::createBodyLayer);
        event.registerLayerDefinition(DeglusRenderer.LAYER, DeglusModel::createBodyLayer);
        event.registerLayerDefinition(TowerSpiritRenderer.LAYER, TowerSpiritModel::createBodyLayer);
        event.registerLayerDefinition(SpiritHarnessLayer.LAYER, SpiritHarnessLayer::createLayer);
        event.registerLayerDefinition(DeglusTrophyRenderer.HEAD_LAYER, DeglusTrophyModel::createHeadLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GOBLIN_DRUID.get(), GoblinDruidRenderer::new);
        event.registerEntityRenderer(ModEntities.STRONGHOLD_SLIME.get(), StrongholdSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.DEGLUS.get(), DeglusRenderer::new);
        event.registerEntityRenderer(ModEntities.WILDMANCER_BOLT.get(),
                ctx -> new CustomProjectileTextureRenderer(ctx, WILDMANCER_BOLT_TEXTURE));
        event.registerEntityRenderer(ModEntities.TOWER_SPIRIT.get(), TowerSpiritRenderer::new);
        event.registerEntityRenderer(ModEntities.SUNSET_ELF.get(), SunsetElfRenderer::new);
        event.registerEntityRenderer(ModEntities.DUSK_FROG.get(), FrogRenderer::new);
        event.registerEntityRenderer(ModEntities.KNIGHT_ARROW.get(), DefaultArrowRenderer::new);
        event.registerEntityRenderer(ModEntities.PHANTOM_KNIGHT_ARROW.get(), DefaultArrowRenderer::new);
        event.registerEntityRenderer(ModEntities.DUSK_TADPOLE.get(), DuskTadpoleRenderer::new);
        event.registerEntityRenderer(TFEntities.SNOW_QUEEN.get(), AbaiQueenRenderer::new);
        event.registerEntityRenderer(ModEntities.LOYAL_ABAI.get(), LoyalAbaiRenderer::new);
        event.registerEntityRenderer(ModEntities.BURST_BOLT.get(),
                ctx -> new CustomProjectileTextureRenderer(ctx, BURST_BOLT_TEXTURE));
        event.registerEntityRenderer(ModEntities.SPIRIT_FIREBALL.get(), SpiritFireballRenderer::new);
        event.registerEntityRenderer(ModEntities.ACID_RAIN_CLOUD.get(), AcidRainCloudRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DEGLUS_TROPHY.get(), DeglusTrophyRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(FlaskTooltip.class, FlaskTooltipComponent::new);
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        MagicPaintingAtlas.instance = new MagicPaintingAtlas(Minecraft.getInstance().getTextureManager());
        event.registerReloadListener(MagicPaintingAtlas.instance);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.DUSK_FROGSPAWN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SINISTER_SPAWNER.get(), RenderType.cutout());
            if (net.minecraftforge.fml.ModList.get().isLoaded("curios")) {
                github.gold_block.compat.curios.DeglusCuriosCompat.registerRenderer();
            }
        });
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        ItemProperties.register(TFItems.BRITTLE_FLASK.get(), POTION_LEVEL,
                (stack, level, entity, seed) -> FlaskBehavior.modelLevel(stack));
        ItemProperties.register(TFItems.GREATER_FLASK.get(), POTION_LEVEL,
                (stack, level, entity, seed) -> FlaskBehavior.modelLevel(stack));
    }

    private static final ResourceLocation POTION_LEVEL = new ResourceLocation("twilightforest", "potion_level");
    private static final ResourceLocation BURST_BOLT_TEXTURE =
            new ResourceLocation(TwilightDusk.MODID, "textures/entity/burst_bolt.png");
    private static final ResourceLocation WILDMANCER_BOLT_TEXTURE =
            new ResourceLocation(TwilightDusk.MODID, "textures/entity/deglus/wildmancer_bolt.png");
}
