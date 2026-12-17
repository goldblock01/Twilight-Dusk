package github.gold_block.client.model.block.carpet;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraftforge.client.model.geometry.IGeometryLoader;

/**
 * 移植自暮色森林 1.21.1（twilightforest 4.8）的 RoyalRagsModelLoader。
 * 模型 JSON 里用 "loader": "twilight_dusk:royal_rags" 触发，材质键为 wool / wool_ctm。
 */
public class RoyalRagsModelLoader implements IGeometryLoader<UnbakedRoyalRagsModel> {

    public static final RoyalRagsModelLoader INSTANCE = new RoyalRagsModelLoader();

    public RoyalRagsModelLoader() {
    }

    @Override
    public UnbakedRoyalRagsModel read(JsonObject jsonObject, JsonDeserializationContext deserializationContext) throws JsonParseException {
        return new UnbakedRoyalRagsModel();
    }
}
