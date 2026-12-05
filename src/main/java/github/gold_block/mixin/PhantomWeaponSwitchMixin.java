package github.gold_block.mixin;

import github.gold_block.util.PhantomKnightEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import twilightforest.entity.ai.goal.PhantomUpdateFormationAndMoveGoal;
import twilightforest.entity.boss.KnightPhantom;

@Mixin(PhantomUpdateFormationAndMoveGoal.class)
public abstract class PhantomWeaponSwitchMixin {

    @Shadow(remap = false)
    @Final
    private KnightPhantom boss;

    @Redirect(method = "switchToNextFormation", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"), remap = false, require = 0)
    private int twilightdusk$fourthWeapon(net.minecraft.util.RandomSource random, int bound) {
        int roll = random.nextInt(bound + 1);
        if (roll == bound) {
            this.boss.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(PhantomKnightEquipment.spearItem()));
        }
        return roll;
    }
}
