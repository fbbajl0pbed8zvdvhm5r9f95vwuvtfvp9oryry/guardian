package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.CapeLayer;
import net.minecraft.client.render.entity.layer.Deadmou5Layer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.StuckArrowLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;

@Environment(EnvType.CLIENT)
public class PlayerRenderer extends LivingEntityRenderer<ClientPlayerEntity> {
    private boolean thinArms;

    public PlayerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this(entityRenderDispatcher, false);
    }

    public PlayerRenderer(EntityRenderDispatcher entityRenderDispatcher, boolean bl) {
        super(entityRenderDispatcher, new PlayerModel(0.0F, bl), 0.5F);
        this.thinArms = bl;
        this.addLayer(new ArmorLayer(this));
        this.addLayer(new ItemInHandLayer(this));
        this.addLayer(new StuckArrowLayer(this));
        this.addLayer(new Deadmou5Layer(this));
        this.addLayer(new CapeLayer(this));
        this.addLayer(new WornSkullLayer(this.getModel().head));
    }

    public PlayerModel getModel() {
        return (PlayerModel)super.getModel();
    }

    public void render(ClientPlayerEntity clientPlayerEntity, double d, double e, double f, float g, float h) {
        if (!clientPlayerEntity.isLocal() || this.dispatcher.camera == clientPlayerEntity) {
            double i = e;
            if (clientPlayerEntity.isSneaking() && !(clientPlayerEntity instanceof LocalClientPlayerEntity)) {
                i -= 0.125;
            }

            this.setModelStatus(clientPlayerEntity);
            super.render(clientPlayerEntity, d, i, f, g, h);
        }
    }

    private void setModelStatus(ClientPlayerEntity clientPlayerEntity) {
        PlayerModel playerModel = this.getModel();
        if (clientPlayerEntity.isSpectator()) {
            playerModel.setVisible(false);
            playerModel.head.visible = true;
            playerModel.hat.visible = true;
        } else {
            ItemStack itemStack = clientPlayerEntity.inventory.getSelectedItem();
            playerModel.setVisible(true);
            playerModel.hat.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.HAT);
            playerModel.jacket.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.JACKET);
            playerModel.leftPants.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.LEFT_PANTS_LEG);
            playerModel.rightPants.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.RIGHT_PANTS_LEG);
            playerModel.leftSleeve.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE);
            playerModel.rightSleeve.visible = clientPlayerEntity.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE);
            playerModel.itemInLeftHand = 0;
            playerModel.aimingBow = false;
            playerModel.sneaking = clientPlayerEntity.isSneaking();
            if (itemStack == null) {
                playerModel.itemInRightHand = 0;
            } else {
                playerModel.itemInRightHand = 1;
                if (clientPlayerEntity.getItemUseTimer() > 0) {
                    UseAction useAction = itemStack.getUseAction();
                    if (useAction == UseAction.BLOCK) {
                        playerModel.itemInRightHand = 3;
                    } else if (useAction == UseAction.BOW) {
                        playerModel.aimingBow = true;
                    }
                }
            }
        }
    }

    protected Identifier getTextureLocation(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity.getSkinTextureLocation();
    }

    @Override
    public void glTranslate() {
        GlStateManager.translatef(0.0F, 0.1875F, 0.0F);
    }

    protected void applyScale(ClientPlayerEntity clientPlayerEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scalef(g, g, g);
    }

    protected void renderNameTag(ClientPlayerEntity clientPlayerEntity, double d, double e, double f, String string, float g, double h) {
        if (h < 100.0) {
            Scoreboard scoreboard = clientPlayerEntity.getScoreboard();
            ScoreboardObjective scoreboardObjective = scoreboard.getDisplayObjective(2);
            if (scoreboardObjective != null) {
                ScoreboardScore scoreboardScore = scoreboard.getScore(clientPlayerEntity.getName(), scoreboardObjective);
                this.renderNameTag(clientPlayerEntity, scoreboardScore.get() + " " + scoreboardObjective.getDisplayName(), d, e, f, 64);
                e += this.getTextRenderer().fontHeight * 1.15F * g;
            }
        }

        super.renderNameTag(clientPlayerEntity, d, e, f, string, g, h);
    }

    public void renderRightHand(ClientPlayerEntity clientPlayerEntity) {
        float f = 1.0F;
        GlStateManager.color3f(f, f, f);
        PlayerModel playerModel = this.getModel();
        this.setModelStatus(clientPlayerEntity);
        playerModel.attackAnimationProgress = 0.0F;
        playerModel.sneaking = false;
        playerModel.setupAnimation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, clientPlayerEntity);
        playerModel.renderRightArm();
    }

    public void renderPlayerLeftHandModel(ClientPlayerEntity clientPlayerEntity) {
        float f = 1.0F;
        GlStateManager.color3f(f, f, f);
        PlayerModel playerModel = this.getModel();
        this.setModelStatus(clientPlayerEntity);
        playerModel.sneaking = false;
        playerModel.attackAnimationProgress = 0.0F;
        playerModel.setupAnimation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, clientPlayerEntity);
        playerModel.renderLeftArm();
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
        if (clientPlayerEntity.isAlive() && clientPlayerEntity.isSleeping()) {
            GlStateManager.rotatef(clientPlayerEntity.getSleepingCameraAngle(), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(this.getDeathYaw(clientPlayerEntity), 0.0F, 0.0F, 1.0F);
            GlStateManager.rotatef(270.0F, 0.0F, 1.0F, 0.0F);
        } else {
            super.applyRotation(clientPlayerEntity, f, g, h);
        }
    }
}

