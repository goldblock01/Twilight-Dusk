package github.gold_block.compat;

import java.lang.reflect.Method;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;

public final class VanillaBackportCompat {
    public static final String MOD_ID = "vanillabackport";
    private static Method postPiercingAttack;

    private VanillaBackportCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded("vanillabackport");
    }

    public static void doPostPiercingAttack(ServerLevel level, LivingEntity user) {
        if (isLoaded()) {
            try {
                if (postPiercingAttack == null) {
                    Class<?> clazz = Class.forName("com.blackgear.vanillabackport.common.level.items.enchantment.EnchantmentUtils");
                    postPiercingAttack = clazz.getMethod("doPostPiercingAttack", ServerLevel.class, LivingEntity.class);
                }

                postPiercingAttack.invoke(null, level, user);
            } catch (ReflectiveOperationException var3) {
            }
        }
    }
}
