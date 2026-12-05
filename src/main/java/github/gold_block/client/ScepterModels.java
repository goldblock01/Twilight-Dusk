package github.gold_block.client;

import github.gold_block.Config;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.IdentityHashMap;
import java.util.Map;

public final class ScepterModels {

    private static final Map<Item, BakedModel> FLAT = new IdentityHashMap<>();

    private static final Map<Item, BakedModel> THREE_D = new IdentityHashMap<>();

    private ScepterModels() {
    }

    public static void reset() {
        FLAT.clear();
        THREE_D.clear();
    }

    public static void put(Item item, BakedModel flat, BakedModel threeD) {
        if (item == null) {
            return;
        }
        if (flat != null) {
            FLAT.put(item, flat);
        }
        if (threeD != null) {
            THREE_D.put(item, threeD);
        }
    }

    public static BakedModel guiModel(ItemStack stack, BakedModel fallback) {
        Item item = stack.getItem();
        BakedModel flat = FLAT.get(item);
        if (flat == null) {
            return fallback;
        }
        if (!Config.scepter3dGui()) {
            return flat;
        }
        BakedModel threeD = THREE_D.get(item);
        return threeD != null ? threeD : fallback;
    }
}
