package github.gold_block.event;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import github.gold_block.TwilightDusk;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.Deserializers;
import github.gold_block.mixin.LootPoolEntriesAccessor;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import twilightforest.init.TFItems;
import java.util.Arrays;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TwilightDusk.MODID)
public final class TowerFlaskLootEvents {
    private static final ResourceLocation TOWER_ROOM = new ResourceLocation("twilightforest", "chests/tower_room");
    private static final Gson GSON = Deserializers.createLootTableSerializer().create();

    private TowerFlaskLootEvents() { }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!TOWER_ROOM.equals(event.getName())) return;
        JsonObject table = GSON.toJsonTree(event.getTable()).getAsJsonObject();
        if (!table.has("pools") || !table.get("pools").isJsonArray()) {
            TwilightDusk.LOGGER.warn("No pools in {}: flask entries were not added", TOWER_ROOM);
            return;
        }
        for (var element : table.getAsJsonArray("pools")) {
            if (!element.isJsonObject()) continue;
            JsonObject poolJson = element.getAsJsonObject();
            if (!poolJson.has("entries") || !poolJson.get("entries").isJsonArray()) continue;
            JsonArray entries = poolJson.getAsJsonArray("entries");
            int potions = 0;
            boolean sword = false;
            boolean hasFlasks = false;
            for (var entry : entries) {
                if (!entry.isJsonObject()) continue;
                JsonObject item = entry.getAsJsonObject();
                if (!item.has("name") || !item.get("name").isJsonPrimitive()
                        || !item.get("name").getAsJsonPrimitive().isString()) continue;
                String name = item.get("name").getAsString();
                if (name.equals("minecraft:potion")) potions++;
                if (name.equals("minecraft:golden_sword")) sword = true;
                if (name.equals("twilightforest:brittle_flask") || name.equals("twilightforest:greater_flask")) hasFlasks = true;
            }
            if (potions < 4 || !sword) continue;
            if (hasFlasks) return;
            if (!poolJson.has("name") || !poolJson.get("name").isJsonPrimitive()
                    || !poolJson.get("name").getAsJsonPrimitive().isString()) continue;
            LootPool pool = event.getTable().getPool(poolJson.get("name").getAsString());
            if (!(pool instanceof LootPoolEntriesAccessor access)) {
                TwilightDusk.LOGGER.warn("Potion pool unavailable in {}: flask entries were not added", TOWER_ROOM);
                return;
            }
            LootPoolEntryContainer[] current = access.twilight_dusk$getEntries();
            LootPoolEntryContainer[] extended = Arrays.copyOf(current, current.length + 2);
            extended[current.length] = LootItem.lootTableItem(TFItems.BRITTLE_FLASK.get()).setWeight(1).build();
            extended[current.length + 1] = LootItem.lootTableItem(TFItems.GREATER_FLASK.get()).setWeight(1).build();
            access.twilight_dusk$setEntries(extended);
            return;
        }
        TwilightDusk.LOGGER.warn("No matching potion pool in {}: flask entries were not added", TOWER_ROOM);
    }

}
