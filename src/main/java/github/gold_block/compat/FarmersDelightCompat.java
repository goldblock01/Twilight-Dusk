package github.gold_block.compat;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class FarmersDelightCompat {

    public static final String MOD_ID = "farmersdelight";

    private FarmersDelightCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static RegistryObject<Item> registerKnife(DeferredRegister<Item> items, Rarity rarity) {
        if (!isLoaded()) {
            return null;
        }
        return PhantomKnifeRegistrar.register(items, rarity);
    }
}
