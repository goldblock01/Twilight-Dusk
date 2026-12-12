package github.gold_block.client;

import github.gold_block.TwilightDusk;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.resource.PathPackResources;

import java.nio.file.Path;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BuiltinResourcePacks {

    private static final String[][] PACKS = {
            {"twilight_dusk_redraw", "Twilight Dusk X Universal Retexture"},
            {"twilight_dusk_retexture", "Twilight Dusk Retexture"}
    };

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;

        IModFile modFile = ModList.get().getModFileById(TwilightDusk.MODID).getFile();

        event.addRepositorySource(consumer -> {
            for (String[] def : PACKS) {
                String packId = def[0];
                Pack pack = Pack.readMetaAndCreate(
                        packId,
                        Component.literal(def[1]),
                        false,
                        id -> new PathPackResources(id, true, modFile.getFilePath()) {
                            @Override
                            protected Path resolve(String... paths) {
                                String[] full = new String[paths.length + 2];
                                full[0] = "resourcepacks";
                                full[1] = packId;
                                System.arraycopy(paths, 0, full, 2, paths.length);
                                return modFile.findResource(full);
                            }
                        },
                        PackType.CLIENT_RESOURCES,
                        Pack.Position.TOP,
                        PackSource.BUILT_IN);
                if (pack != null) {
                    consumer.accept(pack);
                }
            }
        });
    }
}
