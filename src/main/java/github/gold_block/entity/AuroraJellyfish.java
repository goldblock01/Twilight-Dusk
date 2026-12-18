package github.gold_block.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class AuroraJellyfish extends AbstractFish {
    public float xBodyRot;
    public float xBodyRotO;
    public float zBodyRot;
    public float zBodyRotO;
    public float tentacleAngle;
    public float oldTentacleAngle;
    private float swimPhase;
    private float swimSpeed;

    public AuroraJellyfish(EntityType<? extends AuroraJellyfish> type, Level level) {
        super(type, level);
        this.swimSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.12F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractFish.createAttributes();
    }

    @Override
    public void tick() {
        super.tick();
        this.xBodyRotO = this.xBodyRot;
        this.zBodyRotO = this.zBodyRot;
        this.oldTentacleAngle = this.tentacleAngle;
        this.swimPhase += this.swimSpeed;
        if (this.swimPhase > Mth.TWO_PI) {
            this.swimPhase -= Mth.TWO_PI;
            if (this.random.nextInt(10) == 0) {
                this.swimSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.12F;
            }
        }
        this.tentacleAngle = this.swimPhase;
        if (this.isInWater()) {
            this.xBodyRot = Mth.sin(this.swimPhase) * 12.0F;
            this.zBodyRot = Mth.cos(this.swimPhase * 0.5F) * 6.0F;
        } else {
            this.xBodyRot = Mth.lerp(0.1F, this.xBodyRot, 0.0F);
            this.zBodyRot = Mth.lerp(0.1F, this.zBodyRot, 0.0F);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.getItemInHand(hand).is(Items.WATER_BUCKET)) {
            return InteractionResult.PASS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public ItemStack getBucketItemStack() {
        return ItemStack.EMPTY;
    }
}
