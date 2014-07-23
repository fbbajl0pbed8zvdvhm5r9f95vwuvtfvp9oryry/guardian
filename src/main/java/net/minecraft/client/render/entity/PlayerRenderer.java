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
public class PlayerRenderer extends LivingEntityRenderer {
    private boolean thinArms;

    public PlayerRenderer(EntityRenderDispatcher var1) {
        this(var1, false);
    }

    public PlayerRenderer(EntityRenderDispatcher var1, boolean var2) {
        super(var1, new PlayerModel(0.0F, var2), 0.5F);
        this.thinArms = var2;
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

    public void render(ClientPlayerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (!var1.isLocal() || this.dispatcher.camera == var1) {
            double var10 = var4;
            if (var1.isSneaking() && !(var1 instanceof LocalClientPlayerEntity)) {
                var10 -= 0.125;
            }

            this.setModelStatus(var1);
            super.render(var1, var2, var10, var6, var8, var9);
        }
    }

    private void setModelStatus(ClientPlayerEntity var1) {
        PlayerModel var2 = this.getModel();
        if (var1.isSpectator()) {
            var2.setVisible(false);
            var2.head.visible = true;
            var2.hat.visible = true;
        } else {
            ItemStack var3 = var1.inventory.getSelectedItem();
            var2.setVisible(true);
            var2.hat.visible = var1.isModelPartVisible(PlayerModelPart.HAT);
            var2.jacket.visible = var1.isModelPartVisible(PlayerModelPart.JACKET);
            var2.leftPants.visible = var1.isModelPartVisible(PlayerModelPart.LEFT_PANTS_LEG);
            var2.rightPants.visible = var1.isModelPartVisible(PlayerModelPart.RIGHT_PANTS_LEG);
            var2.leftSleeve.visible = var1.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE);
            var2.rightSleeve.visible = var1.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE);
            var2.itemInLeftHand = 0;
            var2.aimingBow = false;
            var2.sneaking = var1.isSneaking();
            if (var3 == null) {
                var2.itemInRightHand = 0;
            } else {
                var2.itemInRightHand = 1;
                if (var1.getItemUseTimer() > 0) {
                    UseAction var4 = var3.getUseAction();
                    if (var4 == UseAction.BLOCK) {
                        var2.itemInRightHand = 3;
                    } else if (var4 == UseAction.BOW) {
                        var2.aimingBow = true;
                    }
                }
            }
        }
    }

    protected Identifier getTextureLocation(ClientPlayerEntity var1) {
        return var1.getSkinTextureLocation();
    }

    @Override
    public void glTranslate() {
        GlStateManager.translatef(0.0F, 0.1875F, 0.0F);
    }

    protected void applyScale(ClientPlayerEntity var1, float var2) {
        float var3 = 0.9375F;
        GlStateManager.scalef(var3, var3, var3);
    }

    protected void renderNameTag(ClientPlayerEntity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        if (var10 < 100.0) {
            Scoreboard var12 = var1.getScoreboard();
            ScoreboardObjective var13 = var12.getDisplayObjective(2);
            if (var13 != null) {
                ScoreboardScore var14 = var12.getScore(var1.getName(), var13);
                this.renderNameTag(var1, var14.get() + " " + var13.getDisplayName(), var2, var4, var6, 64);
                var4 += this.getTextRenderer().fontHeight * 1.15F * var9;
            }
        }

        super.renderNameTag(var1, var2, var4, var6, var8, var9, var10);
    }

    public void renderRightHand(ClientPlayerEntity var1) {
        float var2 = 1.0F;
        GlStateManager.color3f(var2, var2, var2);
        PlayerModel var3 = this.getModel();
        this.setModelStatus(var1);
        var3.attackAnimationProgress = 0.0F;
        var3.sneaking = false;
        var3.setupAnimation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, var1);
        var3.renderRightArm();
    }

    public void renderPlayerLeftHandModel(ClientPlayerEntity var1) {
        float var2 = 1.0F;
        GlStateManager.color3f(var2, var2, var2);
        PlayerModel var3 = this.getModel();
        this.setModelStatus(var1);
        var3.sneaking = false;
        var3.attackAnimationProgress = 0.0F;
        var3.setupAnimation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, var1);
        var3.renderLeftArm();
    }

    protected void applyTranslation(ClientPlayerEntity var1, double var2, double var4, double var6) {
        if (var1.isAlive() && var1.isSleeping()) {
            super.applyTranslation(var1, var2 + var1.sleepingCameraOffsetX, var4 + var1.sleepingCameraOffsetY, var6 + var1.sleepingCameraOffsetZ);
        } else {
            super.applyTranslation(var1, var2, var4, var6);
        }
    }

    protected void applyRotation(ClientPlayerEntity var1, float var2, float var3, float var4) {
        if (var1.isAlive() && var1.isSleeping()) {
            GlStateManager.rotatef(var1.getSleepingCameraAngle(), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(this.getDeathYaw(var1), 0.0F, 0.0F, 1.0F);
            GlStateManager.rotatef(270.0F, 0.0F, 1.0F, 0.0F);
        } else {
            super.applyRotation(var1, var2, var3, var4);
        }
    }
}

