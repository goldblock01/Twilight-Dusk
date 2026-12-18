package github.gold_block.magicpainting;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public record MagicPaintingSpec(int width, int height, List<Layer> layers, ResourceLocation backTexture) {
    public static final Codec<MagicPaintingSpec> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(MagicPaintingSpec::width),
            ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(MagicPaintingSpec::height),
            ExtraCodecs.nonEmptyList(Layer.CODEC.listOf()).fieldOf("layers").forGetter(MagicPaintingSpec::layers),
            ResourceLocation.CODEC.fieldOf("back_texture").forGetter(MagicPaintingSpec::backTexture)
    ).apply(instance, MagicPaintingSpec::new));

    public record Layer(String path, @Nullable Parallax parallax, @Nullable OpacityModifier opacityModifier,
                        boolean fullbright, boolean localLighting) {
        public static final Codec<Layer> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ExtraCodecs.NON_EMPTY_STRING.fieldOf("path").forGetter(Layer::path),
                Parallax.CODEC.optionalFieldOf("parallax").forGetter(layer -> Optional.ofNullable(layer.parallax())),
                OpacityModifier.CODEC.optionalFieldOf("opacity_modifier").forGetter(layer -> Optional.ofNullable(layer.opacityModifier())),
                Codec.BOOL.optionalFieldOf("fullbright", false).forGetter(Layer::fullbright),
                Codec.BOOL.optionalFieldOf("local_lighting", false).forGetter(Layer::localLighting)
        ).apply(instance, Layer::create));

        private static Layer create(String path, Optional<Parallax> parallax, Optional<OpacityModifier> opacityModifier,
                                    boolean fullbright, boolean localLighting) {
            return new Layer(path, parallax.orElse(null), opacityModifier.orElse(null), fullbright, localLighting);
        }

        public record Parallax(Type type, float multiplier, int width, int height) {
            public static final Codec<Parallax> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Type.CODEC.fieldOf("type").forGetter(Parallax::type),
                    Codec.FLOAT.fieldOf("multiplier").forGetter(Parallax::multiplier),
                    ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(Parallax::width),
                    ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(Parallax::height)
            ).apply(instance, Parallax::new));

            public enum Type implements StringRepresentable {
                VIEW_ANGLE("view_angle"),
                LINEAR_TIME("linear_time"),
                SINE_TIME("sine_time");

                public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);
                private final String name;

                Type(String name) {
                    this.name = name;
                }

                @Override
                public String getSerializedName() {
                    return this.name;
                }
            }
        }

        public record OpacityModifier(Type type, float multiplier, boolean invert, float min, float max,
                                      float from, float to, ItemStack item,
                                      Optional<MobEffectCategory> effectCategory) {
            public static final Codec<ItemStack> ITEM_STACK_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    ResourceLocation.CODEC.fieldOf("id").forGetter(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem())),
                    ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(ItemStack::getCount)
            ).apply(instance, (id, count) -> BuiltInRegistries.ITEM.getOptional(id)
                    .<ItemStack>map(item -> new ItemStack(item, count)).orElse(ItemStack.EMPTY)));

            public static final Codec<MobEffectCategory> CATEGORY_CODEC = Codec.STRING.comapFlatMap(name -> {
                        try {
                            return DataResult.success(MobEffectCategory.valueOf(name));
                        } catch (IllegalArgumentException ex) {
                            return DataResult.error(() -> "Unknown mob effect category: " + name);
                        }
                    },
                    MobEffectCategory::name);

            public static final Codec<OpacityModifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Type.CODEC.fieldOf("type").forGetter(OpacityModifier::type),
                    ExtraCodecs.POSITIVE_FLOAT.fieldOf("multiplier").forGetter(OpacityModifier::multiplier),
                    Codec.BOOL.fieldOf("invert").forGetter(OpacityModifier::invert),
                    Codec.FLOAT.fieldOf("min").forGetter(OpacityModifier::min),
                    Codec.FLOAT.fieldOf("max").forGetter(OpacityModifier::max),
                    Codec.FLOAT.optionalFieldOf("from").forGetter(modifier -> Float.isNaN(modifier.from()) ? Optional.empty() : Optional.of(modifier.from())),
                    Codec.FLOAT.optionalFieldOf("to").forGetter(modifier -> Float.isNaN(modifier.to()) ? Optional.empty() : Optional.of(modifier.to())),
                    ITEM_STACK_CODEC.optionalFieldOf("item_stack").forGetter(modifier -> modifier.item().isEmpty() ? Optional.empty() : Optional.of(modifier.item())),
                    CATEGORY_CODEC.optionalFieldOf("effect_category").forGetter(OpacityModifier::effectCategory)
            ).apply(instance, OpacityModifier::create));

            public OpacityModifier(Type type, float multiplier, boolean invert, float min, float max) {
                this(type, multiplier, invert, min, max, Float.NaN, Float.NaN, ItemStack.EMPTY, Optional.empty());
            }

            public OpacityModifier(Type type, float multiplier, boolean invert, float min, float max, float from, float to) {
                this(type, multiplier, invert, min, max, from, to, ItemStack.EMPTY, Optional.empty());
            }

            public OpacityModifier(Type type, float multiplier, boolean invert, float min, float max, ItemStack item) {
                this(type, multiplier, invert, min, max, Float.NaN, Float.NaN, item, Optional.empty());
            }

            public OpacityModifier(Type type, float multiplier, boolean invert, float min, float max, MobEffectCategory category) {
                this(type, multiplier, invert, min, max, Float.NaN, Float.NaN, ItemStack.EMPTY, Optional.of(category));
            }

            private static OpacityModifier create(Type type, float multiplier, boolean invert, float min, float max,
                                                  Optional<Float> from, Optional<Float> to, Optional<ItemStack> item,
                                                  Optional<MobEffectCategory> category) {
                if (type.usesRange() && (from.isEmpty() || to.isEmpty())) {
                    throw new NoSuchElementException("Range for opacity modifier is not defined!");
                }
                return new OpacityModifier(type, multiplier, invert, min, max, from.orElse(Float.NaN), to.orElse(Float.NaN),
                        item.orElse(ItemStack.EMPTY), category);
            }

            public enum Type implements StringRepresentable {
                DISTANCE("distance", true, true),
                WEATHER("weather", false, true),
                STORM("storm", false, true),
                LIGHTNING("lightning", false, false),
                DAY_TIME("day_time", true, true),
                SINE_TIME("sine_time", false, false),
                HEALTH("health", true, true),
                HUNGER("hunger", true, true),
                HOLDING_ITEM("holding_item", false, true),
                MOB_EFFECT_CATEGORY("mob_effect_category", false, true);

                public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);
                private final String name;
                private final boolean usesRange;
                private final boolean powerOfMultiplier;

                Type(String name, boolean usesRange, boolean powerOfMultiplier) {
                    this.name = name;
                    this.usesRange = usesRange;
                    this.powerOfMultiplier = powerOfMultiplier;
                }

                @Override
                public String getSerializedName() {
                    return this.name;
                }

                public boolean usesRange() {
                    return this.usesRange;
                }

                public boolean powerOfMultiplier() {
                    return this.powerOfMultiplier;
                }
            }
        }
    }

    public static MagicPaintingSpec loadBuiltin(String name) {
        try (InputStream in = MagicPaintingSpec.class.getResourceAsStream("/assets/twilight_dusk/magic_paintings/" + name + ".json")) {
            if (in == null) return null;
            JsonElement json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            return CODEC.decode(com.mojang.serialization.JsonOps.INSTANCE, json).result()
                    .map(com.mojang.datafixers.util.Pair::getFirst).orElse(null);
        } catch (Exception ex) {
            return null;
        }
    }
}
