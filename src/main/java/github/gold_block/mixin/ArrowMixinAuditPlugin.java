package github.gold_block.mixin;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import java.util.List;
import java.util.Set;

public class ArrowMixinAuditPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (mixinClassName.endsWith("SpearChargeMovementMixin")) {
            twilightdusk$checkMovementHook(targetClass, "$keepChargeInput");
            twilightdusk$checkMovementHook(targetClass, "$allowSprintWhileCharging");
            twilightdusk$checkMovementHook(targetClass, "$startSprintWhileCharging");
            return;
        }
        String suffix;
        if (mixinClassName.endsWith("KnightArrowArmorMixin") || mixinClassName.endsWith("KnightArrowPlayerArmorMixin")) {
            suffix = "$armorPenetration";
        } else if (mixinClassName.endsWith("KnightArrowEnchantmentMixin")) {
            suffix = "$enchantmentPenetration";
        } else if (mixinClassName.endsWith("PhantomArrowGravityMixin")) {
            suffix = "$halfGravity";
        } else if (mixinClassName.endsWith("GuiGraphicsMixin")) {
            suffix = "$guiModel";
        } else if (mixinClassName.endsWith("SpearPickMixin")) {
            suffix = "$spearEntityReach";
        } else {
            return;
        }
        for (MethodNode method : targetClass.methods) {
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.name.endsWith(suffix)) {
                    return;
                }
            }
        }
        if (targetClass.methods.stream().anyMatch(method -> method.name.endsWith(suffix))) return;
        System.err.println("twilight_dusk: optional hook handler missing: " + mixinClassName
                + " in " + targetClassName + "; this feature is inactive for the target.");
    }
    private static void twilightdusk$checkMovementHook(ClassNode targetClass, String suffix) {
        for (MethodNode method : targetClass.methods) {
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.name.endsWith(suffix)) {
                    return;
                }
            }
        }
        if (targetClass.methods.stream().anyMatch(method -> method.name.endsWith(suffix))) return;
        System.err.println("twilight_dusk: optional spear movement hook missing: " + suffix
                + " in " + targetClass.name + "; this movement feature is inactive.");
    }
}
