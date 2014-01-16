package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.living.player.InputClientPlayerEntity;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorItem__Tier;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class PlayerRenderer extends LivingEntityRenderer {
    private static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");
    private PlayerModel player = (PlayerModel)this.model;
    private HumanoidModel armor1 = new HumanoidModel(1.0F);
    private HumanoidModel armor2 = new HumanoidModel(0.5F);

    public PlayerRenderer() {
        super(new PlayerModel(0.0F), 0.5F);
    }

    protected int bindTexture(ClientPlayerEntity var1, int var2, float var3) {
        ItemStack var4 = var1.inventory.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                ArmorItem var6 = (ArmorItem)var5;
                this.bindTexture(UndeadMobRenderer.getTextureLocation(var6, var2));
                HumanoidModel var7 = var2 == 2 ? this.armor2 : this.armor1;
                var7.head.visible = var2 == 0;
                var7.hat.visible = var2 == 0;
                var7.body.visible = var2 == 1 || var2 == 2;
                var7.rightArm.visible = var2 == 1;
                var7.leftArm.visible = var2 == 1;
                var7.rightLeg.visible = var2 == 2 || var2 == 3;
                var7.leftLeg.visible = var2 == 2 || var2 == 3;
                this.setDecorationModel(var7);
                var7.attackAnimationProgress = this.model.attackAnimationProgress;
                var7.riding = this.model.riding;
                var7.isBaby = this.model.isBaby;
                if (var6.getTier() == ArmorItem__Tier.CLOTH) {
                    int var8 = var6.getColor(var4);
                    float var9 = (var8 >> 16 & 0xFF) / 255.0F;
                    float var10 = (var8 >> 8 & 0xFF) / 255.0F;
                    float var11 = (var8 & 0xFF) / 255.0F;
                    GL11.glColor3f(var9, var10, var11);
                    if (var4.hasEnchantments()) {
                        return 31;
                    }

                    return 16;
                }

                GL11.glColor3f(1.0F, 1.0F, 1.0F);
                if (var4.hasEnchantments()) {
                    return 15;
                }

                return 1;
            }
        }

        return -1;
    }

    protected void renderArmorPiece(ClientPlayerEntity var1, int var2, float var3) {
        ItemStack var4 = var1.inventory.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                this.bindTexture(UndeadMobRenderer.getTextureLocation((ArmorItem)var5, var2, "overlay"));
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
            }
        }
    }

    public void render(ClientPlayerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        ItemStack var10 = var1.inventory.getSelectedItem();
        this.armor1.itemInRightHand = this.armor2.itemInRightHand = this.player.itemInRightHand = var10 != null ? 1 : 0;
        if (var10 != null && var1.getItemUseTimer() > 0) {
            UseAction var11 = var10.getUseAction();
            if (var11 == UseAction.BLOCK) {
                this.armor1.itemInRightHand = this.armor2.itemInRightHand = this.player.itemInRightHand = 3;
            } else if (var11 == UseAction.BOW) {
                this.armor1.aimingBow = this.armor2.aimingBow = this.player.aimingBow = true;
            }
        }

        this.armor1.sneaking = this.armor2.sneaking = this.player.sneaking = var1.isSneaking();
        double var13 = var4 - var1.eyeHeight;
        if (var1.isSneaking() && !(var1 instanceof InputClientPlayerEntity)) {
            var13 -= 0.125;
        }

        super.render(var1, var2, var13, var6, var8, var9);
        this.armor1.aimingBow = this.armor2.aimingBow = this.player.aimingBow = false;
        this.armor1.sneaking = this.armor2.sneaking = this.player.sneaking = false;
        this.armor1.itemInRightHand = this.armor2.itemInRightHand = this.player.itemInRightHand = 0;
    }

    protected Identifier getTextureLocation(ClientPlayerEntity var1) {
        return var1.getSkinTextureLocation();
    }

    protected void renderMore(ClientPlayerEntity var1, float var2) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        super.renderMore(var1, var2);
        super.renderStuckArrows(var1, var2);
        ItemStack var3 = var1.inventory.getArmor(3);
        if (var3 != null) {
            GL11.glPushMatrix();
            this.player.head.transform(0.0625F);
            if (var3.getItem() instanceof BlockItem) {
                if (BlockRenderer.isItem3d(Block.byItem(var3.getItem()).getRenderType())) {
                    float var4 = 0.625F;
                    GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glScalef(var4, -var4, -var4);
                }

                this.dispatcher.itemInHandRenderer.render(var1, var3, 0);
            } else if (var3.getItem() == Items.SKULL) {
                float var20 = 1.0625F;
                GL11.glScalef(var20, -var20, -var20);
                String var5 = "";
                if (var3.hasNbt() && var3.getNbt().contains("SkullOwner", 8)) {
                    var5 = var3.getNbt().getString("SkullOwner");
                }

                float var6 = -0.5F;
                float var7 = -0.5F;
                SkullRenderer.INSTANCE.render(var6, 0.0F, var7, Direction.UP, 180.0F, var3.getMetadata(), var5);
            }

            GL11.glPopMatrix();
        }

        if (var1.getName().equals("deadmau5") && var1.getSkinTexture().isUploaded()) {
            this.bindTexture(var1.getSkinTextureLocation());

            for (int var21 = 0; var21 < 2; var21++) {
                float var23 = var1.lastYaw + (var1.yaw - var1.lastYaw) * var2 - (var1.lastBodyYaw + (var1.bodyYaw - var1.lastBodyYaw) * var2);
                float var26 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var2;
                GL11.glPushMatrix();
                GL11.glRotatef(var23, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var26, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.375F * (var21 * 2 - 1), 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, -0.375F, 0.0F);
                GL11.glRotatef(-var26, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-var23, 0.0F, 1.0F, 0.0F);
                float var28 = 1.3333334F;
                GL11.glScalef(var28, var28, var28);
                this.player.renderEars(0.0625F);
                GL11.glPopMatrix();
            }
        }

        boolean var22 = var1.getCapeTexture().isUploaded();
        if (var22 && !var1.isInvisible() && var1.isModelPartVisible(PlayerModelPart.CAPE)) {
            this.bindTexture(var1.getCapeTextureLocation());
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
            double var24 = var1.lastCapeX + (var1.capeX - var1.lastCapeX) * var2 - (var1.lastX + (var1.x - var1.lastX) * var2);
            double var29 = var1.lastCapeY + (var1.capeY - var1.lastCapeY) * var2 - (var1.lastY + (var1.y - var1.lastY) * var2);
            double var9 = var1.lastCapeZ + (var1.capeZ - var1.lastCapeZ) * var2 - (var1.lastZ + (var1.z - var1.lastZ) * var2);
            float var11 = var1.lastBodyYaw + (var1.bodyYaw - var1.lastBodyYaw) * var2;
            double var12 = MathHelper.sin(var11 * (float) Math.PI / 180.0F);
            double var14 = -MathHelper.cos(var11 * (float) Math.PI / 180.0F);
            float var16 = (float)var29 * 10.0F;
            if (var16 < -6.0F) {
                var16 = -6.0F;
            }

            if (var16 > 32.0F) {
                var16 = 32.0F;
            }

            float var17 = (float)(var24 * var12 + var9 * var14) * 100.0F;
            float var18 = (float)(var24 * var14 - var9 * var12) * 100.0F;
            if (var17 < 0.0F) {
                var17 = 0.0F;
            }

            float var19 = var1.lastBob + (var1.bob - var1.lastBob) * var2;
            var16 += MathHelper.sin((var1.lastWalkDistance + (var1.walkDistance - var1.lastWalkDistance) * var2) * 6.0F) * 32.0F * var19;
            if (var1.isSneaking()) {
                var16 += 25.0F;
            }

            GL11.glRotatef(6.0F + var17 / 2.0F + var16, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var18 / 2.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var18 / 2.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            this.player.renderCape(0.0625F);
            GL11.glPopMatrix();
        }

        ItemStack var25 = var1.inventory.getSelectedItem();
        if (var25 != null) {
            GL11.glPushMatrix();
            this.player.rightArm.transform(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var1.fishingBobber != null) {
                var25 = new ItemStack(Items.STICK);
            }

            UseAction var27 = null;
            if (var1.getItemUseTimer() > 0) {
                var27 = var25.getUseAction();
            }

            if (var25.getItem() instanceof BlockItem && BlockRenderer.isItem3d(Block.byItem(var25.getItem()).getRenderType())) {
                float var33 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var33 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(-var33, -var33, var33);
            } else if (var25.getItem() == Items.BOW) {
                float var30 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var30, -var30, var30);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var25.getItem().isHandheld()) {
                float var31 = 0.625F;
                if (var25.getItem().shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                if (var1.getItemUseTimer() > 0 && var27 == UseAction.BLOCK) {
                    GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                }

                GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                GL11.glScalef(var31, -var31, var31);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var32 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var32, var32, var32);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var25.getItem().isLayered()) {
                for (int var36 = 0; var36 <= 1; var36++) {
                    int var37 = var25.getItem().getDisplayColor(var25, var36);
                    float var39 = (var37 >> 16 & 0xFF) / 255.0F;
                    float var40 = (var37 >> 8 & 0xFF) / 255.0F;
                    float var41 = (var37 & 0xFF) / 255.0F;
                    GL11.glColor4f(var39, var40, var41, 1.0F);
                    this.dispatcher.itemInHandRenderer.render(var1, var25, var36);
                }
            } else {
                int var35 = var25.getItem().getDisplayColor(var25, 0);
                float var8 = (var35 >> 16 & 0xFF) / 255.0F;
                float var38 = (var35 >> 8 & 0xFF) / 255.0F;
                float var10 = (var35 & 0xFF) / 255.0F;
                GL11.glColor4f(var8, var38, var10, 1.0F);
                this.dispatcher.itemInHandRenderer.render(var1, var25, 0);
            }

            GL11.glPopMatrix();
        }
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
        this.player.rightArm.render(0.0625F);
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
}

