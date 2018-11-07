package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.CapeLayer;
import net.minecraft.client.render.entity.layer.Deadmou5Layer;
import net.minecraft.client.render.entity.layer.ElytraLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.ParrotOnShoulderLayer;
import net.minecraft.client.render.entity.layer.SpinAttackLayer;
import net.minecraft.client.render.entity.layer.StuckArrowLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.entity.living.Arm;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.unmapped.C_83676245;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;

@Environment(EnvType.CLIENT)
public class PlayerRenderer extends LivingEntityRenderer<ClientPlayerEntity> {
    public PlayerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this(entityRenderDispatcher, false);
    }

    public PlayerRenderer(EntityRenderDispatcher entityRenderDispatcher, boolean bl) {
        super(entityRenderDispatcher, new PlayerModel(0.0F, bl), 0.5F);
        this.addLayer(new ArmorLayer(this));
        this.addLayer(new ItemInHandLayer(this));
        this.addLayer(new StuckArrowLayer(this));
        this.addLayer(new Deadmou5Layer(this));
        this.addLayer(new CapeLayer(this));
        this.addLayer(new WornSkullLayer(this.getModel().head));
        this.addLayer(new ElytraLayer(this));
        this.addLayer(new ParrotOnShoulderLayer(entityRenderDispatcher));
        this.addLayer(new SpinAttackLayer(this));
    }

    public PlayerModel getModel() {
        return (PlayerModel)super.getModel();
    }

    public void render(ClientPlayerEntity clientPlayerEntity, double d, double e, double f, float g, float h) {
        if (!clientPlayerEntity.isLocal() || this.dispatcher.camera == clientPlayerEntity) {
            double i = e;
            if (clientPlayerEntity.isSneaking()) {
                i -= 0.125;
            }

            this.setModelStatus(clientPlayerEntity);
            GlStateManager.setProfile(GlStateManager.Profile.PLAYER_SKIN);
            super.render(clientPlayerEntity, d, i, f, g, h);
            GlStateManager.unsetProfile(GlStateManager.Profile.PLAYER_SKIN);
        }
    }

    private void setModelStatus(ClientPlayerEntity clientPlayerEntity) {
        PlayerModel playerModel = this.getModel();
        if (clientPlayerEntity.isSpectator()) {
            playerModel.setVisible(false);
            playerModel.head.visible = true;
            playerModel.hat.visible = true;
        } else {
            ItemStack itemStack = clientPlayerEntity.getItemInMainHand();
            ItemStack itemStack2 = clientPlayerEntity.getItemInOffHand();
            playerModel.setVisible(true);
            playerModel.hat.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.HAT);
            playerModel.jacket.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.JACKET);
            playerModel.leftPants.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.LEFT_PANTS_LEG);
            playerModel.rightPants.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.RIGHT_PANTS_LEG);
            playerModel.leftSleeve.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE);
            playerModel.rightSleeve.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE);
            playerModel.sneaking = clientPlayerEntity.isSneaking();
            HumanoidModel.ArmPose armPose = this.getArmPose(clientPlayerEntity, itemStack, itemStack2, InteractionHand.MAIN_HAND);
            HumanoidModel.ArmPose armPose2 = this.getArmPose(clientPlayerEntity, itemStack, itemStack2, InteractionHand.OFF_HAND);
            if (clientPlayerEntity.getMainArm() == Arm.RIGHT) {
                playerModel.rightArmPose = armPose;
                playerModel.leftArmPose = armPose2;
            } else {
                playerModel.rightArmPose = armPose2;
                playerModel.leftArmPose = armPose;
            }
        }
    }

    private HumanoidModel.ArmPose getArmPose(ClientPlayerEntity clientPlayerEntity, ItemStack itemStack, ItemStack itemStack2, InteractionHand interactionHand) {
        HumanoidModel.ArmPose armPose = HumanoidModel.ArmPose.EMPTY;
        ItemStack itemStack3 = interactionHand == InteractionHand.MAIN_HAND ? itemStack : itemStack2;
        if (!itemStack3.isEmpty()) {
            armPose = HumanoidModel.ArmPose.ITEM;
            if (clientPlayerEntity.getItemInUseDuration() > 0) {
                UseAction useAction = itemStack3.getUseAction();
                if (useAction == UseAction.BLOCK) {
                    armPose = HumanoidModel.ArmPose.BLOCK;
                } else if (useAction == UseAction.BOW) {
                    armPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
                } else if (useAction == UseAction.SPEAR) {
                    armPose = HumanoidModel.ArmPose.THROW_SPEAR;
                } else if (useAction == UseAction.CROSSBOW && interactionHand == clientPlayerEntity.getHandInUse()) {
                    armPose = HumanoidModel.ArmPose.CROSSBOW_CHARGE;
                }
            } else {
                boolean bl = itemStack.getItem() == Items.CROSSBOW;
                boolean bl2 = C_83676245.m_02860178(itemStack);
                boolean bl3 = itemStack2.getItem() == Items.CROSSBOW;
                boolean bl4 = C_83676245.m_02860178(itemStack2);
                if (bl && bl2) {
                    armPose = HumanoidModel.ArmPose.CROSSBOW_HOLD;
                }

                if (bl3 && bl4 && itemStack.getItem().getUseAction(itemStack) == UseAction.NONE) {
                    armPose = HumanoidModel.ArmPose.CROSSBOW_HOLD;
                }
            }
        }

        return armPose;
    }

    public Identifier getTextureLocation(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity.getSkinTextureLocation();
    }

    protected void applyScale(ClientPlayerEntity clientPlayerEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scale(0.9375F, 0.9375F, 0.9375F);
    }

    protected void renderNameTag(ClientPlayerEntity clientPlayerEntity, double d, double e, double f, String string, double g) {
        if (g < 100.0) {
            Scoreboard scoreboard = clientPlayerEntity.getScoreboard();
            ScoreboardObjective scoreboardObjective = scoreboard.getDisplayObjective(2);
            if (scoreboardObjective != null) {
                ScoreboardScore scoreboardScore = scoreboard.getScore(clientPlayerEntity.getScoreboardName(), scoreboardObjective);
                this.renderNameTag(clientPlayerEntity, scoreboardScore.get() + " " + scoreboardObjective.getDisplayName().getFormattedString(), d, e, f, 64);
                e += this.getTextRenderer().fontHeight * 1.15F * 0.025F;
            }
        }

        super.renderNameTag(clientPlayerEntity, d, e, f, string, g);
    }

    public void renderRightHand(ClientPlayerEntity clientPlayerEntity) {
        float f = 1.0F;
        GlStateManager.color(1.0F, 1.0F, 1.0F);
        float g = 0.0625F;
        PlayerModel playerModel = this.getModel();
        this.setModelStatus(clientPlayerEntity);
        GlStateManager.enableBlend();
        playerModel.attackAnimationProgress = 0.0F;
        playerModel.sneaking = false;
        playerModel.swimAmount = 0.0F;
        playerModel.setupAnimation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, clientPlayerEntity);
        playerModel.rightArm.rotationX = 0.0F;
        playerModel.rightArm.render(0.0625F);
        playerModel.rightSleeve.rotationX = 0.0F;
        playerModel.rightSleeve.render(0.0625F);
        GlStateManager.disableBlend();
    }

    public void renderPlayerLeftHandModel(ClientPlayerEntity clientPlayerEntity) {
        float f = 1.0F;
        GlStateManager.color(1.0F, 1.0F, 1.0F);
        float g = 0.0625F;
        PlayerModel playerModel = this.getModel();
        this.setModelStatus(clientPlayerEntity);
        GlStateManager.enableBlend();
        playerModel.sneaking = false;
        playerModel.attackAnimationProgress = 0.0F;
        playerModel.swimAmount = 0.0F;
        playerModel.setupAnimation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, clientPlayerEntity);
        playerModel.leftArm.rotationX = 0.0F;
        playerModel.leftArm.render(0.0625F);
        playerModel.leftSleeve.rotationX = 0.0F;
        playerModel.leftSleeve.render(0.0625F);
        GlStateManager.disableBlend();
    }

    protected void applyTranslation(ClientPlayerEntity clientPlayerEntity, double d, double e, double f) {
        if (clientPlayerEntity.isAlive() && clientPlayerEntity.isSleeping()) {
            super.applyTranslation(
                clientPlayerEntity,
                d + clientPlayerEntity.sleepingCameraOffsetX,
                e + clientPlayerEntity.sleepingCameraOffsetY,
                f + clientPlayerEntity.sleepingCameraOffsetZ
            );
        } else {
            super.applyTranslation(clientPlayerEntity, d, e, f);
        }
    }

    protected void applyRotation(ClientPlayerEntity clientPlayerEntity, float f, float g, float h) {
        float i = clientPlayerEntity.getSwimAmount(h);
        if (clientPlayerEntity.isAlive() && clientPlayerEntity.isSleeping()) {
            GlStateManager.rotate(clientPlayerEntity.getSleepingCameraAngle(), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(this.getDeathYaw(clientPlayerEntity), 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(270.0F, 0.0F, 1.0F, 0.0F);
        } else if (clientPlayerEntity.isFallFlying()) {
            super.applyRotation(clientPlayerEntity, f, g, h);
            float j = clientPlayerEntity.getFlyingTicks() + h;
            float k = MathHelper.clamp(j * j / 100.0F, 0.0F, 1.0F);
            if (!clientPlayerEntity.isDoingSpinAttack()) {
                GlStateManager.rotate(k * (-90.0F - clientPlayerEntity.pitch), 1.0F, 0.0F, 0.0F);
            }

            Vec3d vec3d = clientPlayerEntity.getRotationVec(h);
            double d = clientPlayerEntity.velocityX * clientPlayerEntity.velocityX + clientPlayerEntity.velocityZ * clientPlayerEntity.velocityZ;
            double e = vec3d.x * vec3d.x + vec3d.z * vec3d.z;
            if (d > 0.0 && e > 0.0) {
                double l = (clientPlayerEntity.velocityX * vec3d.x + clientPlayerEntity.velocityZ * vec3d.z) / (Math.sqrt(d) * Math.sqrt(e));
                double m = clientPlayerEntity.velocityX * vec3d.z - clientPlayerEntity.velocityZ * vec3d.x;
                GlStateManager.rotate((float)(Math.signum(m) * Math.acos(l)) * 180.0F / (float) Math.PI, 0.0F, 1.0F, 0.0F);
            }
        } else if (i > 0.0F) {
            super.applyRotation(clientPlayerEntity, f, g, h);
            GlStateManager.rotate(this.lerpAngle(clientPlayerEntity.pitch, -90.0F - clientPlayerEntity.pitch, i), 1.0F, 0.0F, 0.0F);
            if (clientPlayerEntity.isSwimming()) {
                GlStateManager.translate(0.0F, -1.0F, 0.3F);
            }
        } else {
            super.applyRotation(clientPlayerEntity, f, g, h);
        }
    }

    private float lerpAngle(float f, float g, float h) {
        return f + (g - f) * h;
    }
}

