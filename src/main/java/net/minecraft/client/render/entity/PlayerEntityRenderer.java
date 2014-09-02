package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.feature.ArmorRenderer;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.client.render.entity.feature.Deadmau5FeatureRenderer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemRenderer;
import net.minecraft.client.render.entity.feature.StuckArrowsFeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.util.Identifier;
import net.minecraft.util.UseAction;

@Environment(EnvType.CLIENT)
public class PlayerEntityRenderer extends LivingEntityRenderer {
    private boolean slim;

    public PlayerEntityRenderer(EntityRenderDispatcher var1) {
        this(var1, false);
    }

    public PlayerEntityRenderer(EntityRenderDispatcher var1, boolean var2) {
        super(var1, new PlayerEntityModel(0.0F, var2), 0.5F);
        this.slim = var2;
        this.addFeature(new ArmorRenderer(this));
        this.addFeature(new HeldItemRenderer(this));
        this.addFeature(new StuckArrowsFeatureRenderer(this));
        this.addFeature(new Deadmau5FeatureRenderer(this));
        this.addFeature(new CapeFeatureRenderer(this));
        this.addFeature(new HeadFeatureRenderer(this.getModel().head));
    }

    public PlayerEntityModel getModel() {
        return (PlayerEntityModel)super.getModel();
    }

    public void render(AbstractClientPlayerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (!var1.isMainPlayer() || this.dispatcher.field_11098 == var1) {
            double var10 = var4;
            if (var1.isSneaking() && !(var1 instanceof ClientPlayerEntity)) {
                var10 -= 0.125;
            }

            this.setModelPose(var1);
            super.render(var1, var2, var10, var6, var8, var9);
        }
    }

    private void setModelPose(AbstractClientPlayerEntity var1) {
        PlayerEntityModel var2 = this.getModel();
        if (var1.isSpectator()) {
            var2.setVisible(false);
            var2.head.visible = true;
            var2.hat.visible = true;
        } else {
            ItemStack var3 = var1.inventory.getMainHandStack();
            var2.setVisible(true);
            var2.hat.visible = var1.isPartVisible(PlayerModelPart.HAT);
            var2.jacket.visible = var1.isPartVisible(PlayerModelPart.JACKET);
            var2.leftPants.visible = var1.isPartVisible(PlayerModelPart.LEFT_PANTS_LEG);
            var2.rightPants.visible = var1.isPartVisible(PlayerModelPart.RIGHT_PANTS_LEG);
            var2.leftSleeve.visible = var1.isPartVisible(PlayerModelPart.LEFT_SLEEVE);
            var2.rightSleeve.visible = var1.isPartVisible(PlayerModelPart.RIGHT_SLEEVE);
            var2.leftArmPose = 0;
            var2.aiming = false;
            var2.sneaking = var1.isSneaking();
            if (var3 == null) {
                var2.rightArmPose = 0;
            } else {
                var2.rightArmPose = 1;
                if (var1.getItemUseTicks() > 0) {
                    UseAction var4 = var3.getUseAction();
                    if (var4 == UseAction.BLOCK) {
                        var2.rightArmPose = 3;
                    } else if (var4 == UseAction.BOW) {
                        var2.aiming = true;
                    }
                }
            }
        }
    }

    protected Identifier getTexture(AbstractClientPlayerEntity var1) {
        return var1.getCapeId();
    }

    @Override
    public void translate() {
        GlStateManager.translate(0.0F, 0.1875F, 0.0F);
    }

    protected void scale(AbstractClientPlayerEntity var1, float var2) {
        float var3 = 0.9375F;
        GlStateManager.scale(var3, var3, var3);
    }

    protected void method_5185(AbstractClientPlayerEntity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        if (var10 < 100.0) {
            Scoreboard var12 = var1.getScoreboard();
            ScoreboardObjective var13 = var12.getObjectiveForSlot(2);
            if (var13 != null) {
                ScoreboardPlayerScore var14 = var12.getPlayerScore(var1.getTranslationKey(), var13);
                this.renderLabelIfPresent(var1, var14.getScore() + " " + var13.getDisplayName(), var2, var4, var6, 64);
                var4 += this.getFontRenderer().fontHeight * 1.15F * var9;
            }
        }

        super.method_10209(var1, var2, var4, var6, var8, var9, var10);
    }

    public void renderRightArm(AbstractClientPlayerEntity var1) {
        float var2 = 1.0F;
        GlStateManager.color(var2, var2, var2);
        PlayerEntityModel var3 = this.getModel();
        this.setModelPose(var1);
        var3.handSwingProgress = 0.0F;
        var3.sneaking = false;
        var3.setAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, var1);
        var3.renderRightArm();
    }

    public void renderLeftArm(AbstractClientPlayerEntity var1) {
        float var2 = 1.0F;
        GlStateManager.color(var2, var2, var2);
        PlayerEntityModel var3 = this.getModel();
        this.setModelPose(var1);
        var3.sneaking = false;
        var3.handSwingProgress = 0.0F;
        var3.setAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, var1);
        var3.renderLeftArm();
    }

    protected void method_5798(AbstractClientPlayerEntity var1, double var2, double var4, double var6) {
        if (var1.isAlive() && var1.isSleeping()) {
            super.method_5772(var1, var2 + var1.field_3993, var4 + var1.field_4009, var6 + var1.field_3994);
        } else {
            super.method_5772(var1, var2, var4, var6);
        }
    }

    protected void method_5777(AbstractClientPlayerEntity var1, float var2, float var3, float var4) {
        if (var1.isAlive() && var1.isSleeping()) {
            GlStateManager.rotate(var1.method_3183(), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(this.method_5771(var1), 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(270.0F, 0.0F, 1.0F, 0.0F);
        } else {
            super.method_5777(var1, var2, var3, var4);
        }
    }
}

