package github.gold_block.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public class AddItemModifier extends LootModifier {

    public static final Codec<AddItemModifier> CODEC = RecordCodecBuilder.create(instance ->
            LootModifier.codecStart(instance).and(instance.group(
                    ResourceLocation.CODEC.fieldOf("item").forGetter(AddItemModifier::item),
                    Codec.INT.optionalFieldOf("count", 1).forGetter(AddItemModifier::count),
                    Codec.INT.optionalFieldOf("count_max", 0).forGetter(AddItemModifier::countMax),
                    Codec.BOOL.optionalFieldOf("looting", false).forGetter(AddItemModifier::looting)
            )).apply(instance, AddItemModifier::new));

    private final ResourceLocation item;
    private final int count;
    private final int countMax;
    private final boolean looting;

    public AddItemModifier(LootItemCondition[] conditions, ResourceLocation item, int count, int countMax, boolean looting) {
        super(conditions);
        this.item = item;
        this.count = count;
        this.countMax = countMax;
        this.looting = looting;
    }

    public ResourceLocation item() {
        return this.item;
    }

    public int count() {
        return this.count;
    }

    public int countMax() {
        return this.countMax;
    }

    public boolean looting() {
        return this.looting;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!ForgeRegistries.ITEMS.containsKey(this.item)) {
            return generatedLoot;
        }
        Item registeredItem = ForgeRegistries.ITEMS.getValue(this.item);
        int amount = this.count;
        if (this.countMax > this.count) {
            amount += context.getRandom().nextInt(this.countMax - this.count + 1);
        }
        if (this.looting) {
            amount += context.getRandom().nextInt(context.getLootingModifier() + 1);
        }
        generatedLoot.add(new ItemStack(registeredItem, amount));
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
