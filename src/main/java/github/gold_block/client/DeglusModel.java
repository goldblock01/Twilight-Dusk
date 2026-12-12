package github.gold_block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import github.gold_block.client.animation.AcidRainAnimation;
import github.gold_block.client.animation.DeglusAnimations;
import github.gold_block.entity.Deglus;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class DeglusModel extends HierarchicalModel<Deglus> implements ArmedModel {
    private final ModelPart root;
    private final ModelPart skeleton;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart cape;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart staff;
    private final ModelPart rightPauldron;

    public DeglusModel(ModelPart root) {
        this.root = root;
        this.skeleton = root.getChild("skeleton");
        this.body = this.skeleton.getChild("body");
        ModelPart skeleton = this.skeleton;
        ModelPart body = this.body;
        this.head = body.getChild("head");
        this.cape = body.getChild("cape");
        this.rightArm = body.getChild("right_arm");
        this.leftArm = body.getChild("left_arm");
        this.rightLeg = skeleton.getChild("right_leg");
        this.leftLeg = skeleton.getChild("left_leg");
        this.staff = this.rightArm.getChild("staff");
        this.rightPauldron = this.rightArm.getChild("right_pauldron");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition skeleton = root.addOrReplaceChild("skeleton", CubeListBuilder.create(), PartPose.offset(0F, 24F, 0F));
        PartDefinition body = skeleton.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4F, -12F, -2F, 8F, 12F, 4F)
        , PartPose.offsetAndRotation(0F, -12F, 0F, 0F, -0.2618F, 0F));
        PartDefinition body_1 = body.addOrReplaceChild("body_1", CubeListBuilder.create()
                .texOffs(0, 31).addBox(-1F, -3F, -1F, 2F, 3F, 5F, new CubeDeformation(-0.2F))
        , PartPose.offsetAndRotation(3.6F, 0.7F, -1.4F, 1.4111F, 0.8217F, 0.1147F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F)
        , PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0.2618F, 0F));
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, -9.75F, -4F, 8F, 8F, 8F, new CubeDeformation(0.5F))
        , PartPose.offset(0F, 0F, 0F));
        PartDefinition horns = hat.addOrReplaceChild("horns", CubeListBuilder.create()
                .texOffs(23, 65).addBox(-9F, -38F, 0.4F, 18F, 8F, 0F)
        , PartPose.offset(0F, 24F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-1F, -2F, -1F, 2F, 12F, 2F)
        , PartPose.offsetAndRotation(-5F, -10F, 0F, -1.3963F, 0.2618F, 0F));
        PartDefinition staff = right_arm.addOrReplaceChild("staff", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 10F, 5.5F, 1.4399F, 0F, 0F));
        PartDefinition handle = staff.addOrReplaceChild("handle", CubeListBuilder.create()
                .texOffs(60, 39).addBox(-1.5F, -16F, -19F, 1F, 24F, 1F)
        , PartPose.offset(1F, 7F, 19F));
        PartDefinition staff_group = staff.addOrReplaceChild("staff_group", CubeListBuilder.create()
                .texOffs(56, 47).addBox(-1.5F, -19F, -21F, 1F, 2F, 1F)
                .texOffs(56, 47).addBox(-1.5F, -19F, -17F, 1F, 2F, 1F)
                .texOffs(48, 56).addBox(-1.5F, -17F, -21F, 1F, 1F, 5F)
        , PartPose.offset(1F, 7F, 19F));
        PartDefinition deer_skull = staff_group.addOrReplaceChild("deer_skull", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-2F, -4F, -5F, 5F, 4F, 6F, new CubeDeformation(-0.2F))
                .texOffs(16, 74).addBox(-2F, -3F, -8.4F, 5F, 3F, 4F, new CubeDeformation(-0.3F))
                .texOffs(0, 75).addBox(-2.1F, -4.4F, -0.8F, 1F, 1F, 2F, new CubeDeformation(-0.2F))
                .texOffs(1, 75).mirror().addBox(2.1F, -4.4F, -0.8F, 1F, 1F, 2F, new CubeDeformation(-0.2F)).mirror(false)
        , PartPose.offsetAndRotation(-2F, -18F, -17.9F, 1.2969F, 0.2947F, -0.0814F));
        PartDefinition deer_skull_2 = deer_skull.addOrReplaceChild("deer_skull_2", CubeListBuilder.create()
                .texOffs(35, 66).addBox(0F, -8.5F, -5F, 0F, 9F, 12F)
        , PartPose.offsetAndRotation(-1.5604F, -4.1F, -1.3158F, -0.1304F, 0.0114F, 0.0865F));
        PartDefinition deer_skull_3 = deer_skull.addOrReplaceChild("deer_skull_3", CubeListBuilder.create()
                .texOffs(35, 66).addBox(0F, -8.5F, -5F, 0F, 9F, 12F)
        , PartPose.offsetAndRotation(2.5396F, -4.1F, -1.3158F, -0.1304F, -0.0114F, -0.0865F));
        PartDefinition wreath = staff_group.addOrReplaceChild("wreath", CubeListBuilder.create(), PartPose.offset(-6F, 5.4F, -24.9F));
        PartDefinition wreath_4 = wreath.addOrReplaceChild("wreath_4", CubeListBuilder.create()
                .texOffs(22, 56).addBox(-2.5F, -0.5F, -1F, 6F, 1F, 6F)
        , PartPose.offsetAndRotation(4.9571F, -23.8717F, 4.0467F, -0.2739F, 0.2947F, -0.0814F));
        PartDefinition wreath_5 = wreath.addOrReplaceChild("wreath_5", CubeListBuilder.create()
                .texOffs(0, 96).addBox(-1F, -3F, -1F, 4F, 3F, 0F)
        , PartPose.offsetAndRotation(2.6916F, -21.1303F, 9.4565F, -0.1671F, 0.2601F, -0.2017F));
        PartDefinition wreath_6 = wreath.addOrReplaceChild("wreath_6", CubeListBuilder.create()
                .texOffs(9, 92).addBox(-1F, -4F, -1F, 4F, 4F, 0F)
        , PartPose.offsetAndRotation(7.3596F, -20.8308F, 10.5743F, -0.1333F, -0.9353F, 0.104F));
        PartDefinition wreath_7 = wreath.addOrReplaceChild("wreath_7", CubeListBuilder.create()
                .texOffs(16, 96).addBox(-1F, -4F, -1F, 5F, 4F, 0F)
        , PartPose.offsetAndRotation(9.5785F, -22.0066F, 6.186F, -1.3182F, -1.4893F, 1.3139F));
        PartDefinition wreath_8 = wreath.addOrReplaceChild("wreath_8", CubeListBuilder.create()
                .texOffs(9, 96).addBox(-1F, -4F, -1F, 4F, 4F, 0F)
        , PartPose.offsetAndRotation(1.883F, -21.4134F, 8.4F, -1.2615F, -1.4182F, 1.1718F));
        PartDefinition wreath_9 = wreath.addOrReplaceChild("wreath_9", CubeListBuilder.create()
                .texOffs(0, 92).addBox(-1F, -4F, -1F, 4F, 4F, 0F)
        , PartPose.offsetAndRotation(2.7645F, -22.4813F, 4.4147F, -0.3443F, -1.26F, 0.1168F));
        PartDefinition staffhead = staff.addOrReplaceChild("staffhead", CubeListBuilder.create(), PartPose.offset(1F, 7F, 19F));
        PartDefinition right_pauldron = right_arm.addOrReplaceChild("right_pauldron", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-3F, -4F, -4F, 5F, 5F, 6F)
                .texOffs(5, 60).mirror().addBox(-2.772F, -0.7181F, -3.552F, 5F, 5F, 6F, new CubeDeformation(-0.3F)).mirror(false)
        , PartPose.offsetAndRotation(0F, 0F, 1F, 1.0472F, -0.0873F, -0.2618F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(42, 16).mirror().addBox(-1F, -2F, -1F, 2F, 12F, 2F).mirror(false)
        , PartPose.offsetAndRotation(5F, -10F, 0F, 0F, 0F, -0.0873F));
        PartDefinition leftItem = left_arm.addOrReplaceChild("leftItem", CubeListBuilder.create(), PartPose.offset(-1F, 7F, 1F));
        PartDefinition left_pauldron = left_arm.addOrReplaceChild("left_pauldron", CubeListBuilder.create()
                .texOffs(5, 48).mirror().addBox(-2F, -4F, -4F, 5F, 5F, 6F).mirror(false)
                .texOffs(0, 60).addBox(-1.655F, -1.0264F, -3.9659F, 5F, 5F, 6F, new CubeDeformation(-0.3F))
        , PartPose.offset(0F, 0F, 1F));
        PartDefinition pants = body.addOrReplaceChild("pants", CubeListBuilder.create()
                .texOffs(16, 32).addBox(-4F, 0F, -2F, 8F, 12F, 4F)
        , PartPose.offset(0F, 0F, 0F));
        PartDefinition middle = pants.addOrReplaceChild("middle", CubeListBuilder.create()
                .texOffs(40, 36).addBox(-1F, 0F, 0F, 2F, 10F, 0F)
        , PartPose.offset(0F, 0F, -2F));
        PartDefinition cape = body.addOrReplaceChild("cape", CubeListBuilder.create(), PartPose.offset(0F, -12F, 1F));
        PartDefinition right_leg = skeleton.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-1F, 0F, -1F, 2F, 12F, 2F)
        , PartPose.offsetAndRotation(-2F, -12F, 0F, 0F, 0F, 0.0436F));
        PartDefinition left_leg = skeleton.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(2, 16).mirror().addBox(-1F, 0F, -1F, 2F, 12F, 2F).mirror(false)
        , PartPose.offsetAndRotation(2F, -12F, 0F, 0F, 0F, -0.1309F));
        return LayerDefinition.create(mesh, 64, 100);
    }

    @Override
    public void setupAnim(Deglus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        if (!entity.isDeadOrDying()) {
            this.animateHeadLookTarget(netHeadYaw, headPitch);
        }
        boolean holdStaff = !entity.isPhaseTwo() || entity.isBusy();
        if (!holdStaff) {
            this.rightArm.xRot = 0.0F;
            this.rightArm.yRot = 0.0F;
            this.rightArm.zRot = 0.0F;
            this.rightPauldron.xRot = 0.0F;
            this.rightPauldron.yRot = 0.0F;
            this.rightPauldron.zRot = 0.0F;
        }
        this.animate(entity.idleAnimationState, DeglusAnimations.ALERT, ageInTicks);
        if (this.riding) {
            this.rightLeg.xRot = -1.4137167F;
            this.rightLeg.yRot = ((float) Math.PI / 10F);
            this.rightLeg.zRot = 0.07853982F;
            this.leftLeg.xRot = -1.4137167F;
            this.leftLeg.yRot = (-(float) Math.PI / 10F);
            this.leftLeg.zRot = -0.07853982F;
        } else {
            if (!entity.isIdleOrNoAnimation()) {
                this.animateWalk(entity, limbSwing, limbSwingAmount);
            } else {
                this.animateWalk(DeglusAnimations.WALK, limbSwing, limbSwingAmount, 2.5F, 20.0F);
            }
        }
        if (!holdStaff && !this.riding && !entity.isBusy()) {
            this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.8F * limbSwingAmount;
            this.rightArm.yRot = 0.0F;
            this.rightArm.zRot = 0.0F;
            this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 0.8F * limbSwingAmount;
        }
        this.animate(entity.attackAnimationState, DeglusAnimations.ATTACK, ageInTicks, entity.getAttackSpeed());
        this.animate(entity.summonAnimationState, DeglusAnimations.SUMMON, ageInTicks);
        this.animate(entity.spellAnimationState, DeglusAnimations.SPELL, ageInTicks);
        this.animate(entity.meleeAnimationState, DeglusAnimations.MELEE, ageInTicks);
        this.animate(entity.acidRainAnimationState, AcidRainAnimation.ACID_RAIN, ageInTicks);
        this.staff.visible = holdStaff;
    }

    private void animateWalk(Deglus entity, float limbSwing, float limbSwingAmount) {
        this.cape.xRot = 0.1745F + Mth.abs(Mth.cos(limbSwing * 0.6662F) * 0.7F * limbSwingAmount);
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount * 0.5F;
    }

    private void animateHeadLookTarget(float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
    }

    @Override
    public void translateToHand(HumanoidArm side, PoseStack poseStack) {
        this.skeleton.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        ModelPart arm = side == HumanoidArm.RIGHT ? this.rightArm : this.leftArm;
        arm.translateAndRotate(poseStack);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
