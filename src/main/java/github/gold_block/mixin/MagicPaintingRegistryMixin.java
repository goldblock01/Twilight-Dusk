package github.gold_block.mixin;

import com.mojang.serialization.Codec;
import github.gold_block.magicpainting.MagicPaintingManager;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.registries.DataPackRegistryEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import twilightforest.TwilightForestMod;
import twilightforest.init.custom.MagicPaintingVariants;

@Mixin(TwilightForestMod.class)
public class MagicPaintingRegistryMixin {

    @Redirect(method = "setRegistriesForDatapack", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/registries/DataPackRegistryEvent$NewRegistry;dataPackRegistry(Lnet/minecraft/core/ResourceKey;Lcom/mojang/serialization/Codec;Lcom/mojang/serialization/Codec;)V"))
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void twilightDusk$usePaintingCodec(DataPackRegistryEvent.NewRegistry event, ResourceKey<? extends Registry<?>> key,
                                               Codec<?> fileCodec, Codec<?> networkCodec) {
        if (MagicPaintingVariants.REGISTRY_KEY.equals(key)) {
            event.dataPackRegistry(MagicPaintingVariants.REGISTRY_KEY, MagicPaintingManager.CODEC, MagicPaintingManager.CODEC);
        } else {
            event.dataPackRegistry((ResourceKey) key, (Codec) fileCodec, (Codec) networkCodec);
        }
    }
}
