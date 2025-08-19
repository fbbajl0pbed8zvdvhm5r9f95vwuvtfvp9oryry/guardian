package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.definitions.CopperGolemAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.CopperGolemRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.animal.coppergolem.CopperGolemState;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class CopperGolemModel extends EntityModel<CopperGolemRenderState> implements ArmedModel<CopperGolemRenderState> {
    private static final float MAX_WALK_ANIMATION_SPEED = 2.0F;
    private static final float WALK_ANIMATION_SCALE_FACTOR = 2.5F;
    private static final float Z_FIGHT_MITIGATION = 0.01F;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation walkWithItemAnimation;
    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation interactionGetItem;
    private final KeyframeAnimation interactionGetNoItem;
    private final KeyframeAnimation interactionDropItem;
    private final KeyframeAnimation interactionDropNoItem;

    public CopperGolemModel(ModelPart modelPart) {
        super(modelPart);
        this.body = modelPart.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.walkAnimation = CopperGolemAnimation.COPPER_GOLEM_WALK.bake(modelPart);
        this.walkWithItemAnimation = CopperGolemAnimation.COPPER_GOLEM_WALK_ITEM.bake(modelPart);
        this.idleAnimation = CopperGolemAnimation.COPPER_GOLEM_IDLE.bake(modelPart);
        this.interactionGetItem = CopperGolemAnimation.COPPER_GOLEM_CHEST_INTERACTION_NOITEM_GET.bake(modelPart);
        this.interactionGetNoItem = CopperGolemAnimation.COPPER_GOLEM_CHEST_INTERACTION_NOITEM_NOGET.bake(modelPart);
        this.interactionDropItem = CopperGolemAnimation.COPPER_GOLEM_CHEST_INTERACTION_ITEM_DROP.bake(modelPart);
        this.interactionDropNoItem = CopperGolemAnimation.COPPER_GOLEM_CHEST_INTERACTION_ITEM_NODROP.bake(modelPart);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition().transformed(partPose -> partPose.translated(0.0F, 24.0F, 0.0F));
        PartDefinition partDefinition = meshDefinition.getRoot();
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild(
            "body",
            CubeListBuilder.create().texOffs(0, 15).addBox(-4.0F, -6.0F, -3.0F, 8.0F, 6.0F, 6.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -5.0F, 0.0F)
        );
        partDefinition2.addOrReplaceChild(
            "head",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-4.0F, -5.0F, -5.0F, 8.0F, 5.0F, 10.0F, CubeDeformation.NONE)
                .texOffs(56, 0)
                .addBox(-1.0F, -2.0F, -6.0F, 2.0F, 3.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(37, 8)
                .addBox(-1.0F, -9.0F, -1.0F, 2.0F, 4.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(37, 0)
                .addBox(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -6.0F, 0.0F)
        );
        partDefinition2.addOrReplaceChild(
            "right_arm",
            CubeListBuilder.create().texOffs(36, 16).addBox(-3.0F, -1.0F, -2.0F, 3.0F, 10.0F, 4.0F, CubeDeformation.NONE),
            PartPose.offset(-4.0F, -6.0F, 0.0F)
        );
        partDefinition2.addOrReplaceChild(
            "left_arm",
            CubeListBuilder.create().texOffs(50, 16).addBox(0.0F, -1.0F, -2.0F, 3.0F, 10.0F, 4.0F, CubeDeformation.NONE),
            PartPose.offset(4.0F, -6.0F, 0.0F)
        );
        partDefinition.addOrReplaceChild(
            "right_leg",
            CubeListBuilder.create().texOffs(0, 27).addBox(-4.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -5.0F, 0.01F)
        );
        partDefinition.addOrReplaceChild(
            "left_leg",
            CubeListBuilder.create().texOffs(16, 27).addBox(0.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -5.0F, 0.0F)
        );
        return LayerDefinition.create(meshDefinition, 64, 64);
    }

    public static LayerDefinition createRunningPoseBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition().transformed(partPose -> partPose.translated(0.0F, 0.0F, 0.0F));
        PartDefinition partDefinition = meshDefinition.getRoot();
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild(
            "body",
            CubeListBuilder.create().texOffs(0, 15).addBox(-4.0F, -6.0F, -3.5F, 8.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-1.0F, -4.8F, 0.5F, 0.1208F, 0.0802F, -0.0674F)
        );
        partDefinition2.addOrReplaceChild(
            "head",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-4.0F, -5.0F, -5.0F, 8.0F, 5.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(56, 0)
                .addBox(-1.0F, -2.0F, -6.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(37, 8)
                .addBox(-1.0F, -9.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(37, 0)
                .addBox(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-0.3F, -5.6F, -2.0F)
        );
        partDefinition2.addOrReplaceChild(
            "right_arm",
            CubeListBuilder.create().texOffs(36, 16).addBox(-3.0F, -1.0F, -2.0F, 3.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-4.4F, -6.0F, -1.0F, 1.0036F, 0.0F, 0.0F)
        );
        partDefinition2.addOrReplaceChild(
            "left_arm",
            CubeListBuilder.create().texOffs(50, 16).addBox(0.0F, -1.0F, -2.0F, 3.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(3.6F, -6.0F, 0.0F, -0.8727F, 0.0F, 0.0F)
        );
        partDefinition.addOrReplaceChild(
            "right_leg",
            CubeListBuilder.create().texOffs(0, 27).addBox(-1.9F, 0.0F, -1.09F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-3.0F, -5.0F, -0.9F, -0.8727F, 0.0F, 0.0F)
        );
        partDefinition.addOrReplaceChild(
            "left_leg",
            CubeListBuilder.create().texOffs(16, 27).addBox(-2.1F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(1.0F, -5.0F, 0.0F, 0.7854F, 0.0F, 0.0F)
        );
        return LayerDefinition.create(meshDefinition, 64, 64);
    }

    public static LayerDefinition createSittingPoseBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition().transformed(partPose -> partPose.translated(0.0F, 0.0F, 0.0F));
        PartDefinition partDefinition = meshDefinition.getRoot();
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild(
            "body",
            CubeListBuilder.create()
                .texOffs(1, 15)
                .addBox(-3.0F, -5.3F, -2.325F, 6.0F, 7.2F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 15)
                .addBox(-3.9F, -3.0F, -3.525F, 8.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(2, 15)
                .addBox(-3.9F, -6.95F, -6.325F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -3.0F, 3.5F)
        );
        PartDefinition partDefinition3 = partDefinition2.addOrReplaceChild(
            "head",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-4.0F, -3.3F, -7.3F, 8.0F, 5.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(37, 8)
                .addBox(-1.0F, -7.0F, -2.9F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(37, 0)
                .addBox(-2.0F, -9.4F, -4.1F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -6.0F, -0.2F)
        );
        partDefinition3.addOrReplaceChild(
            "head_r1",
            CubeListBuilder.create().texOffs(54, -2).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, -0.8F, -3.5F, 0.0F, 1.5708F, 0.0F)
        );
        partDefinition3.addOrReplaceChild(
            "head_r2",
            CubeListBuilder.create().texOffs(56, 0).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(1.0F, 1.2F, -7.1F, 0.0F, 1.5708F, 0.0F)
        );
        PartDefinition partDefinition4 = partDefinition2.addOrReplaceChild(
            "right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, -11.0F, 1.0F, 0.4363F, 0.0F, 0.0F)
        );
        partDefinition4.addOrReplaceChild(
            "right_arm_r1",
            CubeListBuilder.create().texOffs(36, 16).addBox(-3.0F, -0.6321F, 2.1943F, 3.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, -6.5F, -1.0472F, 0.0F, 0.0F)
        );
        PartDefinition partDefinition5 = partDefinition2.addOrReplaceChild(
            "left_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, -10.0F, 3.0F, 0.4363F, 0.0F, 0.0F)
        );
        partDefinition5.addOrReplaceChild(
            "left_arm_r1",
            CubeListBuilder.create().texOffs(50, 16).addBox(0.0F, -0.3041F, -0.0176F, 3.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, -6.5F, -1.0472F, 0.0F, 0.0F)
        );
        PartDefinition partDefinition6 = partDefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2.0F, -3.0F, 3.5F));
        partDefinition6.addOrReplaceChild(
            "right_leg_r1",
            CubeListBuilder.create().texOffs(0, 27).addBox(-2.0F, 1.0F, 0.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, -1.0F, -3.3F, -1.5708F, 0.0F, 0.0F)
        );
        PartDefinition partDefinition7 = partDefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2.0F, -3.0F, 3.5F));
        partDefinition7.addOrReplaceChild(
            "left_leg_r1",
            CubeListBuilder.create().texOffs(16, 27).addBox(-2.0F, 1.0F, 0.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, -1.0F, -3.3F, -1.5708F, 0.0F, 0.0F)
        );
        return LayerDefinition.create(meshDefinition, 64, 64);
    }

    public static LayerDefinition createStarPoseBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition().transformed(partPose -> partPose.translated(0.0F, 0.0F, 0.0F));
        PartDefinition partDefinition = meshDefinition.getRoot();
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild(
            "body",
            CubeListBuilder.create().texOffs(0, 15).addBox(-4.0F, -6.0F, -3.0F, 8.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -5.0F, 0.0F)
        );
        partDefinition2.addOrReplaceChild(
            "head",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-4.0F, -5.0F, -5.0F, 8.0F, 5.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(56, 0)
                .addBox(-1.0F, -2.0F, -6.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(37, 8)
                .addBox(-1.0F, -9.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(37, 0)
                .addBox(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -6.0F, 0.0F)
        );
        PartDefinition partDefinition3 = partDefinition2.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-4.0F, -6.0F, 0.0F));
        partDefinition3.addOrReplaceChild(
            "right_arm_r1",
            CubeListBuilder.create().texOffs(36, 16).addBox(-1.5F, -5.0F, -2.0F, 3.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.9199F)
        );
        partDefinition3.addOrReplaceChild("rightItem", CubeListBuilder.create(), PartPose.offset(-1.0F, 7.4F, -1.0F));
        PartDefinition partDefinition4 = partDefinition2.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(4.0F, -6.0F, 0.0F));
        partDefinition4.addOrReplaceChild(
            "left_arm_r1",
            CubeListBuilder.create().texOffs(50, 16).addBox(-1.5F, -5.0F, -2.0F, 3.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0F, 0.0F, -1.9199F)
        );
        PartDefinition partDefinition5 = partDefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-3.0F, -5.0F, 0.0F));
        partDefinition5.addOrReplaceChild(
            "right_leg_r1",
            CubeListBuilder.create().texOffs(0, 27).addBox(-2.0F, -2.5F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.35F, 2.0F, 0.01F, 0.0F, 0.0F, 0.2618F)
        );
        PartDefinition partDefinition6 = partDefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.0F, -5.0F, 0.0F));
        partDefinition6.addOrReplaceChild(
            "left_leg_r1",
            CubeListBuilder.create().texOffs(16, 27).addBox(-2.0F, -2.5F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(1.65F, 2.0F, 0.0F, 0.0F, 0.0F, -0.2618F)
        );
        return LayerDefinition.create(meshDefinition, 64, 64);
    }

    public static LayerDefinition createEyesLayer() {
        return createBodyLayer().apply(meshDefinition -> {
            meshDefinition.getRoot().retainPartsAndChildren(Set.of("eyes"));
            return meshDefinition;
        });
    }

    public void poseStatue(Direction direction) {
        this.root.y = 0.0F;
        this.root.yRot = direction.getOpposite().toYRot() * (float) (Math.PI / 180.0);
        this.root.zRot = (float) Math.PI;
    }

    public void setupAnim(CopperGolemRenderState copperGolemRenderState) {
        super.setupAnim(copperGolemRenderState);
        this.head.xRot = copperGolemRenderState.xRot * (float) (Math.PI / 180.0);
        this.head.yRot = copperGolemRenderState.yRot * (float) (Math.PI / 180.0);
        if (copperGolemRenderState.rightHandItem.isEmpty() && copperGolemRenderState.leftHandItem.isEmpty()) {
            this.walkAnimation.applyWalk(copperGolemRenderState.walkAnimationPos, copperGolemRenderState.walkAnimationSpeed, 2.0F, 2.5F);
        } else {
            this.walkWithItemAnimation.applyWalk(copperGolemRenderState.walkAnimationPos, copperGolemRenderState.walkAnimationSpeed, 2.0F, 2.5F);
            this.poseHeldItemArmsIfStill();
        }

        this.idleAnimation.apply(copperGolemRenderState.idleAnimationState, copperGolemRenderState.ageInTicks);
        this.interactionGetItem.apply(copperGolemRenderState.interactionGetItem, copperGolemRenderState.ageInTicks);
        this.interactionGetNoItem.apply(copperGolemRenderState.interactionGetNoItem, copperGolemRenderState.ageInTicks);
        this.interactionDropItem.apply(copperGolemRenderState.interactionDropItem, copperGolemRenderState.ageInTicks);
        this.interactionDropNoItem.apply(copperGolemRenderState.interactionDropNoItem, copperGolemRenderState.ageInTicks);
    }

    public void translateToHand(CopperGolemRenderState copperGolemRenderState, HumanoidArm humanoidArm, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        ModelPart modelPart = humanoidArm == HumanoidArm.RIGHT ? this.rightArm : this.leftArm;
        modelPart.translateAndRotate(poseStack);
        if (copperGolemRenderState.copperGolemState.equals(CopperGolemState.IDLE)) {
            poseStack.mulPose(Axis.YP.rotationDegrees(humanoidArm == HumanoidArm.RIGHT ? -90.0F : 90.0F));
            poseStack.translate(0.0F, 0.0F, 0.125F);
        } else {
            poseStack.scale(0.55F, 0.55F, 0.55F);
            poseStack.translate(-0.125F, 0.3125F, -0.1875F);
        }
    }

    public void applyBlockOnHeadTransform(BlockState blockState, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head.translateAndRotate(poseStack);
        if (blockState.getBlock() instanceof AbstractSkullBlock) {
            poseStack.scale(1.001F, 1.001F, 1.001F);
            poseStack.translate(-0.5, 0.8125, 0.4325);
        } else if (blockState.getBlock() instanceof AbstractBannerBlock) {
            poseStack.translate(-0.5, 0.0, 0.5);
        } else if (blockState.getBlock() instanceof CopperGolemStatueBlock) {
            poseStack.translate(0.5, -1.5625, 0.5);
        } else {
            poseStack.scale(0.999F, 0.999F, 0.999F);
            poseStack.translate(0.5, 0.0, -0.5);
        }

        if (!Block.isFaceFull(blockState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO), Direction.DOWN)) {
            poseStack.translate(0.0, -0.75, 0.0);
        } else {
            poseStack.translate(0.0, 0.0625, 0.0);
        }
    }

    private void poseHeldItemArmsIfStill() {
        this.rightArm.xRot = Math.min(this.rightArm.xRot, -0.87266463F);
        this.leftArm.xRot = Math.min(this.leftArm.xRot, -0.87266463F);
        this.rightArm.yRot = Math.min(this.rightArm.yRot, -0.1134464F);
        this.leftArm.yRot = Math.max(this.leftArm.yRot, 0.1134464F);
        this.rightArm.zRot = Math.min(this.rightArm.zRot, -0.064577185F);
        this.leftArm.zRot = Math.max(this.leftArm.zRot, 0.064577185F);
    }
}

