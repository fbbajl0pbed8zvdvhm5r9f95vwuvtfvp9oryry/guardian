package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.entity.layer.CapeLayer;
import net.minecraft.client.render.entity.layer.Deadmou5Layer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class PlayerRenderer extends LivingEntityRenderer {
    protected PlayerModel player;
    private WornSkullLayer skullLayer;
    private Deadmou5Layer deadmau5Layer = new Deadmou5Layer(this);
    private CapeLayer capeLayer = new CapeLayer(this);

    public PlayerRenderer(EntityRenderDispatcher var1) {
        super(var1, new PlayerModel(0.0F), 0.5F);
        this.player = (PlayerModel)this.model;
        this.skullLayer = new WornSkullLayer(var1, this.player.head);
    }

    public void render(ClientPlayerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (!var1.isLocal() || this.dispatcher.camera == var1) {
            double var10 = var4 - var1.eyeHeight;
            if (var1.isSneaking() && !(var1 instanceof LocalClientPlayerEntity)) {
                var10 -= 0.125;
            }

            this.setModelStatus(var1);
            super.render(var1, var2, var10, var6, var8, var9);
        }
    }

    private void setModelStatus(ClientPlayerEntity var1) {
        if (var1.isSpectator()) {
            this.player.setVisible(false);
            this.player.head.visible = true;
            this.player.hat.visible = true;
        } else {
            ItemStack var2 = var1.inventory.getSelectedItem();
            this.player.setVisible(true);
            this.player.hat.visible = var1.isModelPartVisible(PlayerModelPart.HAT);
            this.player.jacket.visible = var1.isModelPartVisible(PlayerModelPart.JACKET);
            this.player.leftPants.visible = var1.isModelPartVisible(PlayerModelPart.LEFT_PANTS_LEG);
            this.player.rightPants.visible = var1.isModelPartVisible(PlayerModelPart.RIGHT_PANTS_LEG);
            this.player.leftSleeve.visible = var1.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE);
            this.player.rightSleeve.visible = var1.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE);
            this.player.itemInLeftHand = 0;
            this.player.aimingBow = false;
            this.player.sneaking = var1.isSneaking();
            if (var2 == null) {
                this.player.itemInRightHand = 0;
            } else {
                this.player.itemInRightHand = 1;
                if (var1.getItemUseTimer() > 0) {
                    UseAction var3 = var2.getUseAction();
                    if (var3 == UseAction.BLOCK) {
                        this.player.itemInRightHand = 3;
                    } else if (var3 == UseAction.BOW) {
                        this.player.aimingBow = true;
                    }
                }
            }
        }
    }

    protected Identifier getTextureLocation(ClientPlayerEntity var1) {
        return var1.getSkinTextureLocation();
    }

    protected void renderLayers(ClientPlayerEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        super.renderStuckArrows(var1, var4);
        this.deadmau5Layer.render(var1, var2, var3, var4, var5, var6, var7, var8);
        this.capeLayer.render(var1, var2, var3, var4, var5, var6, var7, var8);
        this.skullLayer.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    protected void applyScale(ClientPlayerEntity var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }

    protected void renderNameTag(ClientPlayerEntity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        if (var10 < 100.0) {
            Scoreboard var12 = var1.getScoreboard();
            ScoreboardObjective var13 = var12.getDisplayObjective(2);
            if (var13 != null) {
                ScoreboardScore var14 = var12.getScore(var1.getName(), var13);
                if (var1.isSleeping()) {
                    this.renderNameTag(var1, var14.get() + " " + var13.getDisplayName(), var2, var4 - 1.5, var6, 64);
                } else {
                    this.renderNameTag(var1, var14.get() + " " + var13.getDisplayName(), var2, var4, var6, 64);
                }

                var4 += this.getTextRenderer().fontHeight * 1.15F * var9;
            }
        }

        super.renderNameTag(var1, var2, var4, var6, var8, var9, var10);
    }

    public void renderRightHand(PlayerEntity var1) {
        float var2 = 1.0F;
        GL11.glColor3f(var2, var2, var2);
        this.player.attackAnimationProgress = 0.0F;
        this.player.setupAnimation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, var1);
        this.player.renderRightArm();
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
            GL11.glRotatef(var1.getSleepingCameraAngle(), 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.getDeathYaw(var1), 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
        } else {
            super.applyRotation(var1, var2, var3, var4);
        }
    }

    public PlayerModel getHandModel() {
        return this.player;
    }
}

