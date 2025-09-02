package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11890;
import net.minecraft.class_11901;
import net.minecraft.class_11902;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.client.render.entity.feature.Deadmau5FeatureRenderer;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.feature.PlayerHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.feature.ShoulderParrotFeatureRenderer;
import net.minecraft.client.render.entity.feature.StuckArrowsFeatureRenderer;
import net.minecraft.client.render.entity.feature.StuckStingersFeatureRenderer;
import net.minecraft.client.render.entity.feature.TridentRiptideFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EquipmentModelData;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class PlayerEntityRenderer<AvatarlikeEntity extends class_11890 & class_11901>
    extends LivingEntityRenderer<AvatarlikeEntity, PlayerEntityRenderState, PlayerEntityModel> {
    public PlayerEntityRenderer(EntityRendererFactory.Context ctx, boolean slim) {
        super(ctx, new PlayerEntityModel(ctx.getPart(slim ? EntityModelLayers.PLAYER_SLIM : EntityModelLayers.PLAYER), slim), 0.5F);
        this.addFeature(
            new ArmorFeatureRenderer<>(
                this,
                EquipmentModelData.mapToEntityModel(
                    slim ? EntityModelLayers.PLAYER_SLIM : EntityModelLayers.PLAYER_EQUIPMENT,
                    ctx.getEntityModels(),
                    modelPart -> new PlayerEntityModel(modelPart, slim)
                ),
                ctx.getEquipmentRenderer()
            )
        );
        this.addFeature(new PlayerHeldItemFeatureRenderer<>(this));
        this.addFeature(new StuckArrowsFeatureRenderer<>(this, ctx));
        this.addFeature(new Deadmau5FeatureRenderer(this, ctx.getEntityModels()));
        this.addFeature(new CapeFeatureRenderer(this, ctx.getEntityModels(), ctx.getEquipmentModelLoader()));
        this.addFeature(new HeadFeatureRenderer<>(this, ctx.getEntityModels(), ctx.getPlayerSkinCache()));
        this.addFeature(new ElytraFeatureRenderer<>(this, ctx.getEntityModels(), ctx.getEquipmentRenderer()));
        this.addFeature(new ShoulderParrotFeatureRenderer(this, ctx.getEntityModels()));
        this.addFeature(new TridentRiptideFeatureRenderer(this, ctx.getEntityModels()));
        this.addFeature(new StuckStingersFeatureRenderer<>(this, ctx));
    }

    protected boolean shouldRenderFeatures(PlayerEntityRenderState playerEntityRenderState) {
        return !playerEntityRenderState.spectator;
    }

    public Vec3d getPositionOffset(PlayerEntityRenderState playerEntityRenderState) {
        Vec3d vec3d = super.getPositionOffset(playerEntityRenderState);
        return playerEntityRenderState.isInSneakingPose ? vec3d.add(0.0, playerEntityRenderState.baseScale * -2.0F / 16.0, 0.0) : vec3d;
    }

    private static BipedEntityModel.ArmPose getArmPose(class_11890 livingEntity, Arm arm) {
        ItemStack itemStack = livingEntity.getStackInHand(Hand.MAIN_HAND);
        ItemStack itemStack2 = livingEntity.getStackInHand(Hand.OFF_HAND);
        BipedEntityModel.ArmPose armPose = getArmPose(livingEntity, itemStack, Hand.MAIN_HAND);
        BipedEntityModel.ArmPose armPose2 = getArmPose(livingEntity, itemStack2, Hand.OFF_HAND);
        if (armPose.isTwoHanded()) {
            armPose2 = itemStack2.isEmpty() ? BipedEntityModel.ArmPose.EMPTY : BipedEntityModel.ArmPose.ITEM;
        }

        return livingEntity.getMainArm() == arm ? armPose : armPose2;
    }

    private static BipedEntityModel.ArmPose getArmPose(class_11890 livingEntity, ItemStack stack, Hand hand) {
        if (stack.isEmpty()) {
            return BipedEntityModel.ArmPose.EMPTY;
        }

        if (!livingEntity.handSwinging && stack.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(stack)) {
            return BipedEntityModel.ArmPose.CROSSBOW_HOLD;
        }

        if (livingEntity.getActiveHand() == hand && livingEntity.getItemUseTimeLeft() > 0) {
            UseAction useAction = stack.getUseAction();
            if (useAction == UseAction.BLOCK) {
                return BipedEntityModel.ArmPose.BLOCK;
            }

            if (useAction == UseAction.BOW) {
                return BipedEntityModel.ArmPose.BOW_AND_ARROW;
            }

            if (useAction == UseAction.SPEAR) {
                return BipedEntityModel.ArmPose.THROW_SPEAR;
            }

            if (useAction == UseAction.CROSSBOW) {
                return BipedEntityModel.ArmPose.CROSSBOW_CHARGE;
            }

            if (useAction == UseAction.SPYGLASS) {
                return BipedEntityModel.ArmPose.SPYGLASS;
            }

            if (useAction == UseAction.TOOT_HORN) {
                return BipedEntityModel.ArmPose.TOOT_HORN;
            }

            if (useAction == UseAction.BRUSH) {
                return BipedEntityModel.ArmPose.BRUSH;
            }
        }

        return BipedEntityModel.ArmPose.ITEM;
    }

    public Identifier getTexture(PlayerEntityRenderState playerEntityRenderState) {
        return playerEntityRenderState.skinTextures.texture();
    }

    protected void scale(PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack) {
        float f = 0.9375F;
        matrixStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    protected void renderLabelIfPresent(
        PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        matrixStack.push();
        if (playerEntityRenderState.playerName != null) {
            orderedRenderCommandQueue.submitLabel(
                matrixStack,
                playerEntityRenderState.nameLabelPos,
                playerEntityRenderState.playerName,
                !playerEntityRenderState.sneaking,
                playerEntityRenderState.light,
                playerEntityRenderState.squaredDistanceToCamera
            );
            matrixStack.translate(0.0F, 9.0F * 1.15F * 0.025F, 0.0F);
        }

        if (playerEntityRenderState.displayName != null) {
            orderedRenderCommandQueue.submitLabel(
                matrixStack,
                playerEntityRenderState.nameLabelPos,
                playerEntityRenderState.displayName,
                !playerEntityRenderState.sneaking,
                playerEntityRenderState.light,
                playerEntityRenderState.squaredDistanceToCamera
            );
        }

        matrixStack.pop();
    }

    public PlayerEntityRenderState createRenderState() {
        return new PlayerEntityRenderState();
    }

    public void updateRenderState(AvatarlikeEntity livingEntity, PlayerEntityRenderState playerEntityRenderState, float f) {
        super.updateRenderState(livingEntity, playerEntityRenderState, f);
        BipedEntityRenderer.updateBipedRenderState(livingEntity, playerEntityRenderState, f, this.itemModelResolver);
        playerEntityRenderState.leftArmPose = getArmPose(livingEntity, Arm.LEFT);
        playerEntityRenderState.rightArmPose = getArmPose(livingEntity, Arm.RIGHT);
        playerEntityRenderState.skinTextures = livingEntity.getSkinTextures();
        playerEntityRenderState.stuckArrowCount = livingEntity.getStuckArrowCount();
        playerEntityRenderState.stingerCount = livingEntity.getStingerCount();
        playerEntityRenderState.spectator = livingEntity.isSpectator();
        playerEntityRenderState.hatVisible = livingEntity.method_74091(PlayerModelPart.HAT);
        playerEntityRenderState.jacketVisible = livingEntity.method_74091(PlayerModelPart.JACKET);
        playerEntityRenderState.leftPantsLegVisible = livingEntity.method_74091(PlayerModelPart.LEFT_PANTS_LEG);
        playerEntityRenderState.rightPantsLegVisible = livingEntity.method_74091(PlayerModelPart.RIGHT_PANTS_LEG);
        playerEntityRenderState.leftSleeveVisible = livingEntity.method_74091(PlayerModelPart.LEFT_SLEEVE);
        playerEntityRenderState.rightSleeveVisible = livingEntity.method_74091(PlayerModelPart.RIGHT_SLEEVE);
        playerEntityRenderState.capeVisible = livingEntity.method_74091(PlayerModelPart.CAPE);
        this.updateGliding(livingEntity, playerEntityRenderState, f);
        this.updateCape(livingEntity, playerEntityRenderState, f);
        if (playerEntityRenderState.squaredDistanceToCamera < 100.0) {
            playerEntityRenderState.playerName = livingEntity.method_74193();
        } else {
            playerEntityRenderState.playerName = null;
        }

        playerEntityRenderState.leftShoulderParrotVariant = livingEntity.method_74191(true);
        playerEntityRenderState.rightShoulderParrotVariant = livingEntity.method_74191(false);
        playerEntityRenderState.id = livingEntity.getId();
        playerEntityRenderState.field_62758 = livingEntity.method_74194();
        playerEntityRenderState.spyglassState.clear();
        if (playerEntityRenderState.isUsingItem) {
            ItemStack itemStack = livingEntity.getStackInHand(playerEntityRenderState.activeHand);
            if (itemStack.isOf(Items.SPYGLASS)) {
                this.itemModelResolver.updateForLivingEntity(playerEntityRenderState.spyglassState, itemStack, ItemDisplayContext.HEAD, livingEntity);
            }
        }
    }

    private void updateGliding(AvatarlikeEntity livingEntity, PlayerEntityRenderState playerEntityRenderState, float f) {
        playerEntityRenderState.glidingTicks = livingEntity.getGlidingTicks() + f;
        Vec3d vec3d = livingEntity.getRotationVec(f);
        Vec3d vec3d2 = livingEntity.method_74192().method_74195().lerp(livingEntity.getVelocity(), f);
        if (vec3d2.horizontalLengthSquared() > 1.0E-5F && vec3d.horizontalLengthSquared() > 1.0E-5F) {
            playerEntityRenderState.applyFlyingRotation = true;
            double d = vec3d2.getHorizontal().normalize().dotProduct(vec3d.getHorizontal().normalize());
            double e = vec3d2.x * vec3d.z - vec3d2.z * vec3d.x;
            playerEntityRenderState.flyingRotation = (float)(Math.signum(e) * Math.acos(Math.min(1.0, Math.abs(d))));
        } else {
            playerEntityRenderState.applyFlyingRotation = false;
            playerEntityRenderState.flyingRotation = 0.0F;
        }
    }

    private void updateCape(AvatarlikeEntity livingEntity, PlayerEntityRenderState playerEntityRenderState, float f) {
        class_11902 lvt4 = livingEntity.method_74192();
        double d = lvt4.method_74200(f) - MathHelper.lerp(f, livingEntity.lastX, livingEntity.getX());
        double e = lvt4.method_74201(f) - MathHelper.lerp(f, livingEntity.lastY, livingEntity.getY());
        double g = lvt4.method_74202(f) - MathHelper.lerp(f, livingEntity.lastZ, livingEntity.getZ());
        float h = MathHelper.lerpAngleDegrees(f, livingEntity.lastBodyYaw, livingEntity.bodyYaw);
        double i = MathHelper.sin(h * (float) (Math.PI / 180.0));
        double j = -MathHelper.cos(h * (float) (Math.PI / 180.0));
        playerEntityRenderState.field_53536 = (float)e * 10.0F;
        playerEntityRenderState.field_53536 = MathHelper.clamp(playerEntityRenderState.field_53536, -6.0F, 32.0F);
        playerEntityRenderState.field_53537 = (float)(d * i + g * j) * 100.0F;
        playerEntityRenderState.field_53537 = playerEntityRenderState.field_53537 * (1.0F - playerEntityRenderState.getGlidingProgress());
        playerEntityRenderState.field_53537 = MathHelper.clamp(playerEntityRenderState.field_53537, 0.0F, 150.0F);
        playerEntityRenderState.field_53538 = (float)(d * j - g * i) * 100.0F;
        playerEntityRenderState.field_53538 = MathHelper.clamp(playerEntityRenderState.field_53538, -20.0F, 20.0F);
        float k = lvt4.method_74204(f);
        float l = lvt4.method_74206(f);
        playerEntityRenderState.field_53536 = playerEntityRenderState.field_53536 + MathHelper.sin(l * 6.0F) * 32.0F * k;
    }

    public void renderRightArm(
        MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, Identifier skinTexture, boolean sleeveVisible
    ) {
        this.renderArm(matrices, orderedRenderCommandQueue, light, skinTexture, this.model.rightArm, sleeveVisible);
    }

    public void renderLeftArm(
        MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, Identifier skinTexture, boolean sleeveVisible
    ) {
        this.renderArm(matrices, orderedRenderCommandQueue, light, skinTexture, this.model.leftArm, sleeveVisible);
    }

    private void renderArm(
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int light,
        Identifier skinTexture,
        ModelPart modelPart,
        boolean sleeveVisible
    ) {
        PlayerEntityModel playerEntityModel = this.getModel();
        modelPart.resetTransform();
        modelPart.visible = true;
        playerEntityModel.leftSleeve.visible = sleeveVisible;
        playerEntityModel.rightSleeve.visible = sleeveVisible;
        playerEntityModel.leftArm.roll = -0.1F;
        playerEntityModel.rightArm.roll = 0.1F;
        orderedRenderCommandQueue.submitModelPart(modelPart, matrixStack, RenderLayer.getEntityTranslucent(skinTexture), light, OverlayTexture.DEFAULT_UV, null);
    }

    protected void setupTransforms(PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack, float f, float g) {
        float h = playerEntityRenderState.leaningPitch;
        float i = playerEntityRenderState.pitch;
        if (playerEntityRenderState.isGliding) {
            super.setupTransforms(playerEntityRenderState, matrixStack, f, g);
            float j = playerEntityRenderState.getGlidingProgress();
            if (!playerEntityRenderState.usingRiptide) {
                matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(j * (-90.0F - i)));
            }

            if (playerEntityRenderState.applyFlyingRotation) {
                matrixStack.multiply(RotationAxis.POSITIVE_Y.rotation(playerEntityRenderState.flyingRotation));
            }
        } else if (h > 0.0F) {
            super.setupTransforms(playerEntityRenderState, matrixStack, f, g);
            float k = playerEntityRenderState.touchingWater ? -90.0F - i : -90.0F;
            float l = MathHelper.lerp(h, 0.0F, k);
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(l));
            if (playerEntityRenderState.isSwimming) {
                matrixStack.translate(0.0F, -1.0F, 0.3F);
            }
        } else {
            super.setupTransforms(playerEntityRenderState, matrixStack, f, g);
        }
    }
}

