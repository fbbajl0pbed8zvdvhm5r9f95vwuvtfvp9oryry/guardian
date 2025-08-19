package net.minecraft.client.render.entity.model;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractBannerBlock;
import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CopperGolemStatueBlock;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.animation.Animation;
import net.minecraft.client.render.entity.animation.CopperGolemAnimations;
import net.minecraft.client.render.entity.state.CopperGolemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.CopperGolemState;
import net.minecraft.util.Arm;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.EmptyBlockView;

@Environment(EnvType.CLIENT)
public class CopperGolemEntityModel extends EntityModel<CopperGolemEntityRenderState> implements ModelWithArms<CopperGolemEntityRenderState> {
    private static final float field_61668 = 2.0F;
    private static final float field_61669 = 2.5F;
    private static final float field_61670 = 0.01F;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart field_62210;
    private final Animation walkingWithoutItemAnimation;
    private final Animation walkingWithItemAnimation;
    private final Animation spinHeadAnimation;
    private final Animation gettingItemAnimation;
    private final Animation gettingNoItemAnimation;
    private final Animation droppingItemAnimation;
    private final Animation droppingNoItemAnimation;

    public CopperGolemEntityModel(ModelPart modelPart) {
        super(modelPart);
        this.body = modelPart.getChild(EntityModelPartNames.BODY);
        this.head = this.body.getChild(EntityModelPartNames.HEAD);
        this.rightArm = this.body.getChild(EntityModelPartNames.RIGHT_ARM);
        this.field_62210 = this.body.getChild(EntityModelPartNames.LEFT_ARM);
        this.walkingWithoutItemAnimation = CopperGolemAnimations.WALKING_WITHOUT_ITEM.createAnimation(modelPart);
        this.walkingWithItemAnimation = CopperGolemAnimations.WALKING_WITH_ITEM.createAnimation(modelPart);
        this.spinHeadAnimation = CopperGolemAnimations.SPIN_HEAD.createAnimation(modelPart);
        this.gettingItemAnimation = CopperGolemAnimations.GETTING_ITEM.createAnimation(modelPart);
        this.gettingNoItemAnimation = CopperGolemAnimations.GETTING_NO_ITEM.createAnimation(modelPart);
        this.droppingItemAnimation = CopperGolemAnimations.DROPPING_ITEM.createAnimation(modelPart);
        this.droppingNoItemAnimation = CopperGolemAnimations.DROPPING_NO_ITEM.createAnimation(modelPart);
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData().transform(transform -> transform.moveOrigin(0.0F, 24.0F, 0.0F));
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData modelPartData2 = modelPartData.addChild(
            EntityModelPartNames.BODY,
            ModelPartBuilder.create().uv(0, 15).cuboid(-4.0F, -6.0F, -3.0F, 8.0F, 6.0F, 6.0F, Dilation.NONE),
            ModelTransform.origin(0.0F, -5.0F, 0.0F)
        );
        modelPartData2.addChild(
            EntityModelPartNames.HEAD,
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-4.0F, -5.0F, -5.0F, 8.0F, 5.0F, 10.0F, Dilation.NONE)
                .uv(56, 0)
                .cuboid(-1.0F, -2.0F, -6.0F, 2.0F, 3.0F, 2.0F, Dilation.NONE)
                .uv(37, 8)
                .cuboid(-1.0F, -9.0F, -1.0F, 2.0F, 4.0F, 2.0F, Dilation.NONE)
                .uv(37, 0)
                .cuboid(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F, Dilation.NONE),
            ModelTransform.origin(0.0F, -6.0F, 0.0F)
        );
        modelPartData2.addChild(
            EntityModelPartNames.RIGHT_ARM,
            ModelPartBuilder.create().uv(36, 16).cuboid(-3.0F, -1.0F, -2.0F, 3.0F, 10.0F, 4.0F, Dilation.NONE),
            ModelTransform.origin(-4.0F, -6.0F, 0.0F)
        );
        modelPartData2.addChild(
            EntityModelPartNames.LEFT_ARM,
            ModelPartBuilder.create().uv(50, 16).cuboid(0.0F, -1.0F, -2.0F, 3.0F, 10.0F, 4.0F, Dilation.NONE),
            ModelTransform.origin(4.0F, -6.0F, 0.0F)
        );
        modelPartData.addChild(
            EntityModelPartNames.RIGHT_LEG,
            ModelPartBuilder.create().uv(0, 27).cuboid(-4.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, Dilation.NONE),
            ModelTransform.origin(0.0F, -5.0F, 0.01F)
        );
        modelPartData.addChild(
            EntityModelPartNames.LEFT_LEG,
            ModelPartBuilder.create().uv(16, 27).cuboid(0.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, Dilation.NONE),
            ModelTransform.origin(0.0F, -5.0F, 0.0F)
        );
        return TexturedModelData.of(modelData, 64, 64);
    }

    public static TexturedModelData getRunningTexturedModelData() {
        ModelData modelData = new ModelData().transform(transform -> transform.moveOrigin(0.0F, 0.0F, 0.0F));
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData modelPartData2 = modelPartData.addChild(
            EntityModelPartNames.BODY,
            ModelPartBuilder.create().uv(0, 15).cuboid(-4.0F, -6.0F, -3.5F, 8.0F, 6.0F, 6.0F, new Dilation(0.0F)),
            ModelTransform.of(-1.0F, -4.8F, 0.5F, 0.1208F, 0.0802F, -0.0674F)
        );
        modelPartData2.addChild(
            EntityModelPartNames.HEAD,
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-4.0F, -5.0F, -5.0F, 8.0F, 5.0F, 10.0F, new Dilation(0.0F))
                .uv(56, 0)
                .cuboid(-1.0F, -2.0F, -6.0F, 2.0F, 3.0F, 2.0F, new Dilation(0.0F))
                .uv(37, 8)
                .cuboid(-1.0F, -9.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F))
                .uv(37, 0)
                .cuboid(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.origin(-0.3F, -5.6F, -2.0F)
        );
        modelPartData2.addChild(
            EntityModelPartNames.RIGHT_ARM,
            ModelPartBuilder.create().uv(36, 16).cuboid(-3.0F, -1.0F, -2.0F, 3.0F, 10.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(-4.4F, -6.0F, -1.0F, 1.0036F, 0.0F, 0.0F)
        );
        modelPartData2.addChild(
            EntityModelPartNames.LEFT_ARM,
            ModelPartBuilder.create().uv(50, 16).cuboid(0.0F, -1.0F, -2.0F, 3.0F, 10.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(3.6F, -6.0F, 0.0F, -0.8727F, 0.0F, 0.0F)
        );
        modelPartData.addChild(
            EntityModelPartNames.RIGHT_LEG,
            ModelPartBuilder.create().uv(0, 27).cuboid(-1.9F, 0.0F, -1.09F, 4.0F, 5.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(-3.0F, -5.0F, -0.9F, -0.8727F, 0.0F, 0.0F)
        );
        modelPartData.addChild(
            EntityModelPartNames.LEFT_LEG,
            ModelPartBuilder.create().uv(16, 27).cuboid(-2.1F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(1.0F, -5.0F, 0.0F, 0.7854F, 0.0F, 0.0F)
        );
        return TexturedModelData.of(modelData, 64, 64);
    }

    public static TexturedModelData getSittingTexturedModelData() {
        ModelData modelData = new ModelData().transform(transform -> transform.moveOrigin(0.0F, 0.0F, 0.0F));
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData modelPartData2 = modelPartData.addChild(
            EntityModelPartNames.BODY,
            ModelPartBuilder.create()
                .uv(1, 15)
                .cuboid(-3.0F, -5.3F, -2.325F, 6.0F, 7.2F, 4.0F, new Dilation(0.0F))
                .uv(0, 15)
                .cuboid(-3.9F, -3.0F, -3.525F, 8.0F, 6.0F, 6.0F, new Dilation(0.0F))
                .uv(2, 15)
                .cuboid(-3.9F, -6.95F, -6.325F, 8.0F, 7.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.origin(0.0F, -3.0F, 3.5F)
        );
        ModelPartData modelPartData3 = modelPartData2.addChild(
            EntityModelPartNames.HEAD,
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-4.0F, -3.3F, -7.3F, 8.0F, 5.0F, 10.0F, new Dilation(0.0F))
                .uv(37, 8)
                .cuboid(-1.0F, -7.0F, -2.9F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F))
                .uv(37, 0)
                .cuboid(-2.0F, -9.4F, -4.1F, 4.0F, 4.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.origin(0.0F, -6.0F, -0.2F)
        );
        modelPartData3.addChild(
            "head_r1",
            ModelPartBuilder.create().uv(54, -2).cuboid(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(0.0F, -0.8F, -3.5F, 0.0F, 1.5708F, 0.0F)
        );
        modelPartData3.addChild(
            "head_r2",
            ModelPartBuilder.create().uv(56, 0).cuboid(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 2.0F, new Dilation(0.0F)),
            ModelTransform.of(1.0F, 1.2F, -7.1F, 0.0F, 1.5708F, 0.0F)
        );
        ModelPartData modelPartData4 = modelPartData2.addChild(
            EntityModelPartNames.RIGHT_ARM, ModelPartBuilder.create(), ModelTransform.of(-4.0F, -11.0F, 1.0F, 0.4363F, 0.0F, 0.0F)
        );
        modelPartData4.addChild(
            "right_arm_r1",
            ModelPartBuilder.create().uv(36, 16).cuboid(-3.0F, -0.6321F, 2.1943F, 3.0F, 10.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(0.0F, 0.0F, -6.5F, -1.0472F, 0.0F, 0.0F)
        );
        ModelPartData modelPartData5 = modelPartData2.addChild(
            EntityModelPartNames.LEFT_ARM, ModelPartBuilder.create(), ModelTransform.of(4.0F, -10.0F, 3.0F, 0.4363F, 0.0F, 0.0F)
        );
        modelPartData5.addChild(
            "left_arm_r1",
            ModelPartBuilder.create().uv(50, 16).cuboid(0.0F, -0.3041F, -0.0176F, 3.0F, 10.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(0.0F, 0.0F, -6.5F, -1.0472F, 0.0F, 0.0F)
        );
        ModelPartData modelPartData6 = modelPartData.addChild(
            EntityModelPartNames.RIGHT_LEG, ModelPartBuilder.create(), ModelTransform.origin(-2.0F, -3.0F, 3.5F)
        );
        modelPartData6.addChild(
            "right_leg_r1",
            ModelPartBuilder.create().uv(0, 27).cuboid(-2.0F, 1.0F, 0.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(0.0F, -1.0F, -3.3F, -1.5708F, 0.0F, 0.0F)
        );
        ModelPartData modelPartData7 = modelPartData.addChild(
            EntityModelPartNames.LEFT_LEG, ModelPartBuilder.create(), ModelTransform.origin(2.0F, -3.0F, 3.5F)
        );
        modelPartData7.addChild(
            "left_leg_r1",
            ModelPartBuilder.create().uv(16, 27).cuboid(-2.0F, 1.0F, 0.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(0.0F, -1.0F, -3.3F, -1.5708F, 0.0F, 0.0F)
        );
        return TexturedModelData.of(modelData, 64, 64);
    }

    public static TexturedModelData getStarTexturedModelData() {
        ModelData modelData = new ModelData().transform(transform -> transform.moveOrigin(0.0F, 0.0F, 0.0F));
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData modelPartData2 = modelPartData.addChild(
            EntityModelPartNames.BODY,
            ModelPartBuilder.create().uv(0, 15).cuboid(-4.0F, -6.0F, -3.0F, 8.0F, 6.0F, 6.0F, new Dilation(0.0F)),
            ModelTransform.origin(0.0F, -5.0F, 0.0F)
        );
        modelPartData2.addChild(
            EntityModelPartNames.HEAD,
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-4.0F, -5.0F, -5.0F, 8.0F, 5.0F, 10.0F, new Dilation(0.0F))
                .uv(56, 0)
                .cuboid(-1.0F, -2.0F, -6.0F, 2.0F, 3.0F, 2.0F, new Dilation(0.0F))
                .uv(37, 8)
                .cuboid(-1.0F, -9.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F))
                .uv(37, 0)
                .cuboid(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.origin(0.0F, -6.0F, 0.0F)
        );
        ModelPartData modelPartData3 = modelPartData2.addChild(
            EntityModelPartNames.RIGHT_ARM, ModelPartBuilder.create(), ModelTransform.origin(-4.0F, -6.0F, 0.0F)
        );
        modelPartData3.addChild(
            "right_arm_r1",
            ModelPartBuilder.create().uv(36, 16).cuboid(-1.5F, -5.0F, -2.0F, 3.0F, 10.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.9199F)
        );
        modelPartData3.addChild("rightItem", ModelPartBuilder.create(), ModelTransform.origin(-1.0F, 7.4F, -1.0F));
        ModelPartData modelPartData4 = modelPartData2.addChild(
            EntityModelPartNames.LEFT_ARM, ModelPartBuilder.create(), ModelTransform.origin(4.0F, -6.0F, 0.0F)
        );
        modelPartData4.addChild(
            "left_arm_r1",
            ModelPartBuilder.create().uv(50, 16).cuboid(-1.5F, -5.0F, -2.0F, 3.0F, 10.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(-1.0F, 1.0F, 0.0F, 0.0F, 0.0F, -1.9199F)
        );
        ModelPartData modelPartData5 = modelPartData.addChild(
            EntityModelPartNames.RIGHT_LEG, ModelPartBuilder.create(), ModelTransform.origin(-3.0F, -5.0F, 0.0F)
        );
        modelPartData5.addChild(
            "right_leg_r1",
            ModelPartBuilder.create().uv(0, 27).cuboid(-2.0F, -2.5F, -2.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(0.35F, 2.0F, 0.01F, 0.0F, 0.0F, 0.2618F)
        );
        ModelPartData modelPartData6 = modelPartData.addChild(
            EntityModelPartNames.LEFT_LEG, ModelPartBuilder.create(), ModelTransform.origin(1.0F, -5.0F, 0.0F)
        );
        modelPartData6.addChild(
            "left_leg_r1",
            ModelPartBuilder.create().uv(16, 27).cuboid(-2.0F, -2.5F, -2.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.of(1.65F, 2.0F, 0.0F, 0.0F, 0.0F, -0.2618F)
        );
        return TexturedModelData.of(modelData, 64, 64);
    }

    public static TexturedModelData getEyesTexturedModelData() {
        return getTexturedModelData().transform(transform -> {
            transform.getRoot().resetChildrenExcept(Set.of("eyes"));
            return transform;
        });
    }

    public void setAnglesForFacing(Direction facing) {
        this.root.originY = 0.0F;
        this.root.yaw = facing.getOpposite().getPositiveHorizontalDegrees() * (float) (Math.PI / 180.0);
        this.root.roll = (float) Math.PI;
    }

    public void setAngles(CopperGolemEntityRenderState copperGolemEntityRenderState) {
        super.setAngles(copperGolemEntityRenderState);
        this.head.pitch = copperGolemEntityRenderState.pitch * (float) (Math.PI / 180.0);
        this.head.yaw = copperGolemEntityRenderState.relativeHeadYaw * (float) (Math.PI / 180.0);
        if (copperGolemEntityRenderState.rightHandItemState.isEmpty() && copperGolemEntityRenderState.leftHandItemState.isEmpty()) {
            this.walkingWithoutItemAnimation
                .applyWalking(copperGolemEntityRenderState.limbSwingAnimationProgress, copperGolemEntityRenderState.limbSwingAmplitude, 2.0F, 2.5F);
        } else {
            this.walkingWithItemAnimation
                .applyWalking(copperGolemEntityRenderState.limbSwingAnimationProgress, copperGolemEntityRenderState.limbSwingAmplitude, 2.0F, 2.5F);
            this.method_73467();
        }

        this.spinHeadAnimation.apply(copperGolemEntityRenderState.spinHeadAnimationState, copperGolemEntityRenderState.age);
        this.gettingItemAnimation.apply(copperGolemEntityRenderState.gettingItemAnimationState, copperGolemEntityRenderState.age);
        this.gettingNoItemAnimation.apply(copperGolemEntityRenderState.gettingNoItemAnimationState, copperGolemEntityRenderState.age);
        this.droppingItemAnimation.apply(copperGolemEntityRenderState.droppingItemAnimationState, copperGolemEntityRenderState.age);
        this.droppingNoItemAnimation.apply(copperGolemEntityRenderState.droppingNoItemAnimationState, copperGolemEntityRenderState.age);
    }

    public void setArmAngle(CopperGolemEntityRenderState copperGolemEntityRenderState, Arm arm, MatrixStack matrixStack) {
        this.root.applyTransform(matrixStack);
        this.body.applyTransform(matrixStack);
        ModelPart modelPart = arm == Arm.RIGHT ? this.rightArm : this.field_62210;
        modelPart.applyTransform(matrixStack);
        if (copperGolemEntityRenderState.copperGolemState.equals(CopperGolemState.IDLE)) {
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(arm == Arm.RIGHT ? -90.0F : 90.0F));
            matrixStack.translate(0.0F, 0.0F, 0.125F);
        } else {
            matrixStack.scale(0.55F, 0.55F, 0.55F);
            matrixStack.translate(-0.125F, 0.3125F, -0.1875F);
        }
    }

    public void transformMatricesForBlock(BlockState state, MatrixStack matrices) {
        this.root.applyTransform(matrices);
        this.body.applyTransform(matrices);
        this.head.applyTransform(matrices);
        if (state.getBlock() instanceof AbstractSkullBlock) {
            matrices.scale(1.001F, 1.001F, 1.001F);
            matrices.translate(-0.5, 0.8125, 0.4325);
        } else if (state.getBlock() instanceof AbstractBannerBlock) {
            matrices.translate(-0.5, 0.0, 0.5);
        } else if (state.getBlock() instanceof CopperGolemStatueBlock) {
            matrices.translate(0.5, -1.5625, 0.5);
        } else {
            matrices.scale(0.999F, 0.999F, 0.999F);
            matrices.translate(0.5, 0.0, -0.5);
        }

        if (!Block.isFaceFullSquare(state.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN), Direction.DOWN)) {
            matrices.translate(0.0, -0.75, 0.0);
        } else {
            matrices.translate(0.0, 0.0625, 0.0);
        }
    }

    private void method_73467() {
        this.rightArm.pitch = Math.min(this.rightArm.pitch, -0.87266463F);
        this.field_62210.pitch = Math.min(this.field_62210.pitch, -0.87266463F);
        this.rightArm.yaw = Math.min(this.rightArm.yaw, -0.1134464F);
        this.field_62210.yaw = Math.max(this.field_62210.yaw, 0.1134464F);
        this.rightArm.roll = Math.min(this.rightArm.roll, -0.064577185F);
        this.field_62210.roll = Math.max(this.field_62210.roll, 0.064577185F);
    }
}

