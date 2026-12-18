package github.gold_block.magicpainting;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import github.gold_block.TwilightDusk;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import twilightforest.util.MagicPaintingVariant;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class MagicPaintingManager {
    private static final ResourceLocation DEFAULT_BACK = TwilightDusk.prefix("magic_paintings/back");
    private static final Map<MagicPaintingVariant, MagicPaintingSpec> SPECS =
            Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<String, Optional<MagicPaintingSpec>> BUILTIN_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    public static final Codec<MagicPaintingVariant> CODEC = new Codec<>() {
        @Override
        public <T> DataResult<Pair<MagicPaintingVariant, T>> decode(DynamicOps<T> ops, T input) {
            Optional<Pair<MagicPaintingSpec, T>> modern = MagicPaintingSpec.CODEC.decode(ops, input).result();
            if (modern.isPresent()) {
                return DataResult.success(Pair.of(fromSpec(modern.get().getFirst()), modern.get().getSecond()));
            }
            DataResult<Pair<MagicPaintingVariant, T>> legacy = MagicPaintingVariant.CODEC.decode(ops, input);
            Optional<Pair<MagicPaintingVariant, T>> legacyPair = legacy.result();
            if (legacyPair.isPresent()) {
                return DataResult.success(Pair.of(upgradeLegacy(legacyPair.get().getFirst()), legacyPair.get().getSecond()));
            }
            return legacy;
        }

        @Override
        public <T> DataResult<T> encode(MagicPaintingVariant input, DynamicOps<T> ops, T prefix) {
            MagicPaintingSpec spec = SPECS.get(input);
            if (spec == null) {
                spec = fromLegacy(input);
            }
            return MagicPaintingSpec.CODEC.encode(spec, ops, prefix);
        }
    };

    private MagicPaintingManager() {
    }

    public static MagicPaintingSpec getSpec(MagicPaintingVariant variant) {
        MagicPaintingSpec spec = SPECS.get(variant);
        if (spec == null) {
            spec = fromLegacy(variant);
            SPECS.put(variant, spec);
        }
        return spec;
    }

    public static MagicPaintingSpec fromLegacy(MagicPaintingVariant variant) {
        List<MagicPaintingSpec.Layer> layers = new ArrayList<>();
        for (MagicPaintingVariant.Layer layer : variant.layers()) {
            layers.add(fromLegacyLayer(layer));
        }
        return new MagicPaintingSpec(variant.width(), variant.height(), List.copyOf(layers), DEFAULT_BACK);
    }

    public static MagicPaintingVariant fromSpec(MagicPaintingSpec spec) {
        List<MagicPaintingVariant.Layer> layers = new ArrayList<>();
        for (MagicPaintingSpec.Layer layer : spec.layers()) {
            layers.add(toLegacyLayer(layer));
        }
        MagicPaintingVariant variant = new MagicPaintingVariant(spec.width(), spec.height(), List.copyOf(layers));
        SPECS.put(variant, spec);
        return variant;
    }

    private static MagicPaintingVariant upgradeLegacy(MagicPaintingVariant legacy) {
        String builtin = legacyBuiltin(legacy);
        if (builtin != null) {
            MagicPaintingSpec spec = loadBuiltin(builtin);
            if (spec != null) {
                return fromSpec(spec);
            }
        }
        SPECS.put(legacy, fromLegacy(legacy));
        return legacy;
    }

    @Nullable
    private static String legacyBuiltin(MagicPaintingVariant legacy) {
        boolean terrain = false;
        boolean gems = false;
        boolean volcanic = false;
        for (MagicPaintingVariant.Layer layer : legacy.layers()) {
            switch (layer.path()) {
                case "terrain" -> terrain = true;
                case "gems" -> gems = true;
                case "volcanic_lands" -> volcanic = true;
                default -> {
                }
            }
        }
        if (volcanic) return "lucid_lands";
        if (terrain && gems) return "darkness";
        return null;
    }

    @Nullable
    private static MagicPaintingSpec loadBuiltin(String name) {
        return BUILTIN_CACHE.computeIfAbsent(name, key -> Optional.ofNullable(MagicPaintingSpec.loadBuiltin(key))).orElse(null);
    }

    private static MagicPaintingVariant.Layer toLegacyLayer(MagicPaintingSpec.Layer layer) {
        MagicPaintingVariant.Layer.Parallax parallax = null;
        if (layer.parallax() != null) {
            MagicPaintingSpec.Layer.Parallax source = layer.parallax();
            parallax = new MagicPaintingVariant.Layer.Parallax(
                    MagicPaintingVariant.Layer.Parallax.Type.valueOf(source.type().name()),
                    source.multiplier(), source.width(), source.height());
        }
        MagicPaintingVariant.Layer.OpacityModifier modifier = null;
        if (layer.opacityModifier() != null) {
            MagicPaintingSpec.Layer.OpacityModifier source = layer.opacityModifier();
            MagicPaintingVariant.Layer.OpacityModifier.Type type = legacyModifierType(source.type());
            if (type != null) {
                modifier = new MagicPaintingVariant.Layer.OpacityModifier(type, source.multiplier(), source.invert());
            }
        }
        return new MagicPaintingVariant.Layer(layer.path(), parallax, modifier, layer.fullbright());
    }

    @Nullable
    private static MagicPaintingVariant.Layer.OpacityModifier.Type legacyModifierType(MagicPaintingSpec.Layer.OpacityModifier.Type type) {
        return switch (type) {
            case DISTANCE -> MagicPaintingVariant.Layer.OpacityModifier.Type.DISTANCE;
            case WEATHER, STORM -> MagicPaintingVariant.Layer.OpacityModifier.Type.WEATHER;
            case LIGHTNING -> MagicPaintingVariant.Layer.OpacityModifier.Type.LIGHTNING;
            case DAY_TIME -> MagicPaintingVariant.Layer.OpacityModifier.Type.DAY_TIME;
            case SINE_TIME -> MagicPaintingVariant.Layer.OpacityModifier.Type.SINE_TIME;
            default -> null;
        };
    }

    private static MagicPaintingSpec.Layer fromLegacyLayer(MagicPaintingVariant.Layer layer) {
        MagicPaintingSpec.Layer.Parallax parallax = null;
        if (layer.parallax() != null) {
            MagicPaintingVariant.Layer.Parallax source = layer.parallax();
            parallax = new MagicPaintingSpec.Layer.Parallax(
                    MagicPaintingSpec.Layer.Parallax.Type.valueOf(source.type().name()),
                    source.multiplier(), source.width(), source.height());
        }
        MagicPaintingSpec.Layer.OpacityModifier modifier = null;
        if (layer.opacityModifier() != null) {
            modifier = fromLegacyModifier(layer.opacityModifier());
        }
        return new MagicPaintingSpec.Layer(layer.path(), parallax, modifier, layer.fullbright(), false);
    }

    @Nullable
    private static MagicPaintingSpec.Layer.OpacityModifier fromLegacyModifier(MagicPaintingVariant.Layer.OpacityModifier legacy) {
        float multiplier = legacy.multiplier();
        float abs = Math.abs(multiplier);
        boolean invert = legacy.invert();
        return switch (legacy.type()) {
            case DISTANCE -> new MagicPaintingSpec.Layer.OpacityModifier(MagicPaintingSpec.Layer.OpacityModifier.Type.DISTANCE,
                    1.0F, false, 0.0F, 1.0F, invert ? multiplier - 1.0F : multiplier, invert ? multiplier : multiplier + 1.0F);
            case WEATHER -> new MagicPaintingSpec.Layer.OpacityModifier(MagicPaintingSpec.Layer.OpacityModifier.Type.STORM,
                    abs <= 0.0F ? 1.0F : abs, invert, 0.0F, 1.0F);
            case LIGHTNING -> new MagicPaintingSpec.Layer.OpacityModifier(MagicPaintingSpec.Layer.OpacityModifier.Type.LIGHTNING,
                    abs <= 0.0F ? 1.0F : abs, invert, 0.0F, 1.0F);
            case DAY_TIME, DAY_TIME_SHARP -> new MagicPaintingSpec.Layer.OpacityModifier(MagicPaintingSpec.Layer.OpacityModifier.Type.DAY_TIME,
                    Math.max(0.001F, multiplier), false, 0.0F, 1.0F, invert ? 12000.0F : 0.0F, invert ? 0.0F : 12000.0F);
            case SINE_TIME -> new MagicPaintingSpec.Layer.OpacityModifier(MagicPaintingSpec.Layer.OpacityModifier.Type.SINE_TIME,
                    abs <= 0.0F ? 1.0F : abs, invert, 0.0F, 1.0F);
        };
    }
}
