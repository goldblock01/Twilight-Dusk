package github.gold_block.compat;

import github.gold_block.item.PhantomKnifeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

final class PhantomKnifeRegistrar {

    private PhantomKnifeRegistrar() {
    }

    static RegistryObject<Item> register(DeferredRegister<Item> items, Rarity rarity) {
        return items.register("phantom_knight_knife",
                () -> new PhantomKnifeItem(new Item.Properties().fireResistant().rarity(rarity)));
    }
}
