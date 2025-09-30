package net.minecraft.client.renderer.entity.player;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.Deadmau5EarsLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class AvatarRenderer<AvatarlikeEntity extends Avatar & ClientAvatarEntity>
    extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {
    public AvatarRenderer(EntityRendererProvider.Context context, boolean slim) {
        super(context, new PlayerModel(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim), 0.5F);
        this.addLayer(
            new HumanoidArmorLayer<>(
                this,
                ArmorModelSet.bake(
                    slim ? ModelLayers.PLAYER_SLIM_ARMOR : ModelLayers.PLAYER_ARMOR, context.getModelSet(), modelPart -> new PlayerModel(modelPart, slim)
                ),
                context.getEquipmentRenderer()
            )
        );
        this.addLayer(new PlayerItemInHandLayer<>(this));
        this.addLayer(new ArrowLayer<>(this, context));
        this.addLayer(new Deadmau5EarsLayer(this, context.getModelSet()));
        this.addLayer(new CapeLayer(this, context.getModelSet(), context.getEquipmentAssets()));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        this.addLayer(new WingsLayer<>(this, context.getModelSet(), context.getEquipmentRenderer()));
        this.addLayer(new ParrotOnShoulderLayer(this, context.getModelSet()));
        this.addLayer(new SpinAttackEffectLayer(this, context.getModelSet()));
        this.addLayer(new BeeStingerLayer<>(this, context));
    }

    protected boolean shouldRenderLayers(AvatarRenderState renderState) {
        return !renderState.isSpectator;
    }

    public Vec3 getRenderOffset(AvatarRenderState renderState) {
        Vec3 vec3 = super.getRenderOffset(renderState);
        return renderState.isCrouching ? vec3.add(0.0, renderState.scale * -2.0F / 16.0, 0.0) : vec3;
    }

    private static HumanoidModel.ArmPose getArmPose(Avatar avatar, HumanoidArm arm) {
        ItemStack itemStack = avatar.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack itemStack2 = avatar.getItemInHand(InteractionHand.OFF_HAND);
        HumanoidModel.ArmPose armPose = getArmPose(avatar, itemStack, InteractionHand.MAIN_HAND);
        HumanoidModel.ArmPose armPose2 = getArmPose(avatar, itemStack2, InteractionHand.OFF_HAND);
        if (armPose.isTwoHanded()) {
            armPose2 = itemStack2.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        }

        return avatar.getMainArm() == arm ? armPose : armPose2;
    }

    private static HumanoidModel.ArmPose getArmPose(Avatar avatar, ItemStack handItem, InteractionHand hand) {
        if (handItem.isEmpty()) {
            return HumanoidModel.ArmPose.EMPTY;
        }

        if (!avatar.swinging && handItem.is(Items.CROSSBOW) && CrossbowItem.isCharged(handItem)) {
            return HumanoidModel.ArmPose.CROSSBOW_HOLD;
        }

        if (avatar.getUsedItemHand() == hand && avatar.getUseItemRemainingTicks() > 0) {
            ItemUseAnimation itemUseAnimation = handItem.getUseAnimation();
            if (itemUseAnimation == ItemUseAnimation.BLOCK) {
                return HumanoidModel.ArmPose.BLOCK;
            }

            if (itemUseAnimation == ItemUseAnimation.BOW) {
                return HumanoidModel.ArmPose.BOW_AND_ARROW;
            }

            if (itemUseAnimation == ItemUseAnimation.SPEAR) {
                return HumanoidModel.ArmPose.THROW_SPEAR;
            }

            if (itemUseAnimation == ItemUseAnimation.CROSSBOW) {
                return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
            }

            if (itemUseAnimation == ItemUseAnimation.SPYGLASS) {
                return HumanoidModel.ArmPose.SPYGLASS;
            }

            if (itemUseAnimation == ItemUseAnimation.TOOT_HORN) {
                return HumanoidModel.ArmPose.TOOT_HORN;
            }

            if (itemUseAnimation == ItemUseAnimation.BRUSH) {
                return HumanoidModel.ArmPose.BRUSH;
            }
        }

        return HumanoidModel.ArmPose.ITEM;
    }

    public ResourceLocation getTextureLocation(AvatarRenderState renderState) {
        return renderState.skin.body().texturePath();
    }

    protected void scale(AvatarRenderState renderState, PoseStack poseStack) {
        float f = 0.9375F;
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    protected void submitNameTag(AvatarRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        int i = renderState.showExtraEars ? -10 : 0;
        if (renderState.scoreText != null) {
            nodeCollector.submitNameTag(
                poseStack,
                renderState.nameTagAttachment,
                i,
                renderState.scoreText,
                !renderState.isDiscrete,
                renderState.lightCoords,
                renderState.distanceToCameraSq,
                cameraRenderState
            );
            poseStack.translate(0.0F, 9.0F * 1.15F * 0.025F, 0.0F);
        }

        if (renderState.nameTag != null) {
            nodeCollector.submitNameTag(
                poseStack,
                renderState.nameTagAttachment,
                i,
                renderState.nameTag,
                !renderState.isDiscrete,
                renderState.lightCoords,
                renderState.distanceToCameraSq,
                cameraRenderState
            );
        }

        poseStack.popPose();
    }

    public AvatarRenderState createRenderState() {
        return new AvatarRenderState();
    }

    public void extractRenderState(AvatarlikeEntity entity, AvatarRenderState reusedState, float partialTick) {
        super.extractRenderState(entity, reusedState, partialTick);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, reusedState, partialTick, this.itemModelResolver);
        reusedState.leftArmPose = getArmPose(entity, HumanoidArm.LEFT);
        reusedState.rightArmPose = getArmPose(entity, HumanoidArm.RIGHT);
        reusedState.skin = entity.getSkin();
        reusedState.arrowCount = entity.getArrowCount();
        reusedState.stingerCount = entity.getStingerCount();
        reusedState.isSpectator = entity.isSpectator();
        reusedState.showHat = entity.isModelPartShown(PlayerModelPart.HAT);
        reusedState.showJacket = entity.isModelPartShown(PlayerModelPart.JACKET);
        reusedState.showLeftPants = entity.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
        reusedState.showRightPants = entity.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
        reusedState.showLeftSleeve = entity.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
        reusedState.showRightSleeve = entity.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
        reusedState.showCape = entity.isModelPartShown(PlayerModelPart.CAPE);
        this.extractFlightData(entity, reusedState, partialTick);
        this.extractCapeState(entity, reusedState, partialTick);
        if (reusedState.distanceToCameraSq < 100.0) {
            reusedState.scoreText = entity.belowNameDisplay();
        } else {
            reusedState.scoreText = null;
        }

        reusedState.parrotOnLeftShoulder = entity.getParrotVariantOnShoulder(true);
        reusedState.parrotOnRightShoulder = entity.getParrotVariantOnShoulder(false);
        reusedState.id = entity.getId();
        reusedState.showExtraEars = entity.showExtraEars();
        reusedState.heldOnHead.clear();
        if (reusedState.isUsingItem) {
            ItemStack itemStack = entity.getItemInHand(reusedState.useItemHand);
            if (itemStack.is(Items.SPYGLASS)) {
                this.itemModelResolver.updateForLiving(reusedState.heldOnHead, itemStack, ItemDisplayContext.HEAD, entity);
            }
        }
    }

    protected boolean shouldShowName(AvatarlikeEntity entity, double distanceToCameraSq) {
        return super.shouldShowName(entity, distanceToCameraSq)
            && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }

    private void extractFlightData(AvatarlikeEntity entity, AvatarRenderState reusedState, float partialTick) {
        reusedState.fallFlyingTimeInTicks = entity.getFallFlyingTicks() + partialTick;
        Vec3 vec3 = entity.getViewVector(partialTick);
        Vec3 vec32 = entity.avatarState().deltaMovementOnPreviousTick().lerp(entity.getDeltaMovement(), partialTick);
        if (vec32.horizontalDistanceSqr() > 1.0E-5F && vec3.horizontalDistanceSqr() > 1.0E-5F) {
            reusedState.shouldApplyFlyingYRot = true;
            double d = vec32.horizontal().normalize().dot(vec3.horizontal().normalize());
            double e = vec32.x * vec3.z - vec32.z * vec3.x;
            reusedState.flyingYRot = (float)(Math.signum(e) * Math.acos(Math.min(1.0, Math.abs(d))));
        } else {
            reusedState.shouldApplyFlyingYRot = false;
            reusedState.flyingYRot = 0.0F;
        }
    }

    private void extractCapeState(AvatarlikeEntity entity, AvatarRenderState renderState, float partialTick) {
        ClientAvatarState clientAvatarState = entity.avatarState();
        double d = clientAvatarState.getInterpolatedCloakX(partialTick) - Mth.lerp(partialTick, entity.xo, entity.getX());
        double e = clientAvatarState.getInterpolatedCloakY(partialTick) - Mth.lerp(partialTick, entity.yo, entity.getY());
        double f = clientAvatarState.getInterpolatedCloakZ(partialTick) - Mth.lerp(partialTick, entity.zo, entity.getZ());
        float g = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        double h = Mth.sin(g * (float) (Math.PI / 180.0));
        double i = -Mth.cos(g * (float) (Math.PI / 180.0));
        renderState.capeFlap = (float)e * 10.0F;
        renderState.capeFlap = Mth.clamp(renderState.capeFlap, -6.0F, 32.0F);
        renderState.capeLean = (float)(d * h + f * i) * 100.0F;
        renderState.capeLean = renderState.capeLean * (1.0F - renderState.fallFlyingScale());
        renderState.capeLean = Mth.clamp(renderState.capeLean, 0.0F, 150.0F);
        renderState.capeLean2 = (float)(d * i - f * h) * 100.0F;
        renderState.capeLean2 = Mth.clamp(renderState.capeLean2, -20.0F, 20.0F);
        float j = clientAvatarState.getInterpolatedBob(partialTick);
        float k = clientAvatarState.getInterpolatedWalkDistance(partialTick);
        renderState.capeFlap = renderState.capeFlap + Mth.sin(k * 6.0F) * 32.0F * j;
    }

    public void renderRightHand(PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, ResourceLocation skinTexture, boolean renderSleeve) {
        this.renderHand(poseStack, nodeCollector, packedLight, skinTexture, this.model.rightArm, renderSleeve);
    }

    public void renderLeftHand(PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, ResourceLocation skinTexture, boolean renderSleeve) {
        this.renderHand(poseStack, nodeCollector, packedLight, skinTexture, this.model.leftArm, renderSleeve);
    }

    private void renderHand(
        PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, ResourceLocation skinTexture, ModelPart arm, boolean renderSleeve
    ) {
        PlayerModel playerModel = this.getModel();
        arm.resetPose();
        arm.visible = true;
        playerModel.leftSleeve.visible = renderSleeve;
        playerModel.rightSleeve.visible = renderSleeve;
        playerModel.leftArm.zRot = -0.1F;
        playerModel.rightArm.zRot = 0.1F;
        nodeCollector.submitModelPart(arm, poseStack, RenderType.entityTranslucent(skinTexture), packedLight, OverlayTexture.NO_OVERLAY, null);
    }

    protected void setupRotations(AvatarRenderState renderState, PoseStack poseStack, float bodyRot, float scale) {
        float f = renderState.swimAmount;
        float g = renderState.xRot;
        if (renderState.isFallFlying) {
            super.setupRotations(renderState, poseStack, bodyRot, scale);
            float h = renderState.fallFlyingScale();
            if (!renderState.isAutoSpinAttack) {
                poseStack.mulPose(Axis.XP.rotationDegrees(h * (-90.0F - g)));
            }

            if (renderState.shouldApplyFlyingYRot) {
                poseStack.mulPose(Axis.YP.rotation(renderState.flyingYRot));
            }
        } else if (f > 0.0F) {
            super.setupRotations(renderState, poseStack, bodyRot, scale);
            float i = renderState.isInWater ? -90.0F - g : -90.0F;
            float j = Mth.lerp(f, 0.0F, i);
            poseStack.mulPose(Axis.XP.rotationDegrees(j));
            if (renderState.isVisuallySwimming) {
                poseStack.translate(0.0F, -1.0F, 0.3F);
            }
        } else {
            super.setupRotations(renderState, poseStack, bodyRot, scale);
        }
    }

    public boolean isEntityUpsideDown(AvatarlikeEntity entity) {
        if (entity.isModelPartShown(PlayerModelPart.CAPE)) {
            return entity instanceof Player player ? isPlayerUpsideDown(player) : super.isEntityUpsideDown(entity);
        } else {
            return false;
        }
    }

    public static boolean isPlayerUpsideDown(Player player) {
        return isUpsideDownName(player.getGameProfile().name());
    }
}

