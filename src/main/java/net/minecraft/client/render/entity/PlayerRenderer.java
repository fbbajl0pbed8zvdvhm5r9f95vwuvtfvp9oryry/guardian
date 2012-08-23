package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.mob.player.ClientPlayerEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorItem__Tier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class PlayerRenderer extends MobRenderer {
    private HumanoidModel player = (HumanoidModel)this.model;
    private HumanoidModel armor1 = new HumanoidModel(1.0F);
    private HumanoidModel armor2 = new HumanoidModel(0.5F);
    private static final String[] ARMOR_VARIANTS = new String[]{"cloth", "chain", "iron", "diamond", "gold"};

    public PlayerRenderer() {
        super(new HumanoidModel(0.0F), 0.5F);
    }

    protected int bindTexture(PlayerEntity var1, int var2, float var3) {
        ItemStack var4 = var1.inventory.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                ArmorItem var6 = (ArmorItem)var5;
                this.bindTexture("/armor/" + ARMOR_VARIANTS[var6.material] + "_" + (var2 == 2 ? 2 : 1) + ".png");
                HumanoidModel var7 = var2 == 2 ? this.armor2 : this.armor1;
                var7.head.visible = var2 == 0;
                var7.hat.visible = var2 == 0;
                var7.body.visible = var2 == 1 || var2 == 2;
                var7.rightArm.visible = var2 == 1;
                var7.leftArm.visible = var2 == 1;
                var7.rightLeg.visible = var2 == 2 || var2 == 3;
                var7.leftLeg.visible = var2 == 2 || var2 == 3;
                this.setDecorationModel(var7);
                if (var7 != null) {
                    var7.attackAnimationProgress = this.model.attackAnimationProgress;
                }

                if (var7 != null) {
                    var7.riding = this.model.riding;
                }

                if (var7 != null) {
                    var7.isBaby = this.model.isBaby;
                }

                float var8 = 1.0F;
                if (var6.getTier() == ArmorItem__Tier.CLOTH) {
                    int var9 = var6.getColor(var4);
                    float var10 = (var9 >> 16 & 0xFF) / 255.0F;
                    float var11 = (var9 >> 8 & 0xFF) / 255.0F;
                    float var12 = (var9 & 0xFF) / 255.0F;
                    GL11.glColor3f(var8 * var10, var8 * var11, var8 * var12);
                } else {
                    GL11.glColor3f(var8, var8, var8);
                }

                if (var4.hasEnchantments()) {
                    return 15;
                }

                return 1;
            }
        }

        return -1;
    }

    public void render(PlayerEntity var1, double var2, double var4, double var6, float var8, float var9) {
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
        if (var1.isSneaking() && !(var1 instanceof ClientPlayerEntity)) {
            var13 -= 0.125;
        }

        super.render(var1, var2, var13, var6, var8, var9);
        this.armor1.aimingBow = this.armor2.aimingBow = this.player.aimingBow = false;
        this.armor1.sneaking = this.armor2.sneaking = this.player.sneaking = false;
        this.armor1.itemInRightHand = this.armor2.itemInRightHand = this.player.itemInRightHand = 0;
    }

    protected void renderModel(PlayerEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (!var1.isInvisible()) {
            super.renderModel(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    protected void renderNameTag(PlayerEntity var1, double var2, double var4, double var6) {
        if (Minecraft.isDisplayGui() && var1 != this.dispatcher.camera && !var1.isInvisible()) {
            float var8 = 1.6F;
            float var9 = 0.016666668F * var8;
            double var10 = var1.squaredDistanceTo(this.dispatcher.camera);
            float var12 = var1.isSneaking() ? 32.0F : 64.0F;
            if (var10 < var12 * var12) {
                String var13 = var1.name;
                if (var1.isSneaking()) {
                    TextRenderer var14 = this.getTextRenderer();
                    GL11.glPushMatrix();
                    GL11.glTranslatef((float)var2 + 0.0F, (float)var4 + 2.3F, (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
                    GL11.glScalef(-var9, -var9, var9);
                    GL11.glDisable(2896);
                    GL11.glTranslatef(0.0F, 0.25F / var9, 0.0F);
                    GL11.glDepthMask(false);
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(770, 771);
                    Tesselator var15 = Tesselator.INSTANCE;
                    GL11.glDisable(3553);
                    var15.begin();
                    int var16 = var14.getWidth(var13) / 2;
                    var15.color(0.0F, 0.0F, 0.0F, 0.25F);
                    var15.vertex(-var16 - 1, -1.0, 0.0);
                    var15.vertex(-var16 - 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, -1.0, 0.0);
                    var15.end();
                    GL11.glEnable(3553);
                    GL11.glDepthMask(true);
                    var14.draw(var13, -var14.getWidth(var13) / 2, 0, 553648127);
                    GL11.glEnable(2896);
                    GL11.glDisable(3042);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glPopMatrix();
                } else if (var1.isSleeping()) {
                    this.renderNameTag(var1, var13, var2, var4 - 1.5, var6, 64);
                } else {
                    this.renderNameTag(var1, var13, var2, var4, var6, 64);
                }
            }
        }
    }

    protected void renderMore(PlayerEntity var1, float var2) {
        super.renderMore(var1, var2);
        ItemStack var3 = var1.inventory.getArmor(3);
        if (var3 != null && var3.getItem().id < 256) {
            GL11.glPushMatrix();
            this.player.head.transform(0.0625F);
            if (BlockRenderer.isItem3d(Block.BY_ID[var3.id].getRenderType())) {
                float var4 = 0.625F;
                GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var4, -var4, -var4);
            }

            this.dispatcher.itemInHandRenderer.render(var1, var3, 0);
            GL11.glPopMatrix();
        }

        if (var1.name.equals("deadmau5") && this.bindHttpTexture(var1.skin, null)) {
            for (int var19 = 0; var19 < 2; var19++) {
                float var5 = var1.lastYaw + (var1.yaw - var1.lastYaw) * var2 - (var1.lastBodyYaw + (var1.bodyYaw - var1.lastBodyYaw) * var2);
                float var6 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var2;
                GL11.glPushMatrix();
                GL11.glRotatef(var5, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var6, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.375F * (var19 * 2 - 1), 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, -0.375F, 0.0F);
                GL11.glRotatef(-var6, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-var5, 0.0F, 1.0F, 0.0F);
                float var7 = 1.3333334F;
                GL11.glScalef(var7, var7, var7);
                this.player.renderDeadmau5Ears(0.0625F);
                GL11.glPopMatrix();
            }
        }

        if (this.bindHttpTexture(var1.cape, null)) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
            double var20 = var1.lastCapeX + (var1.capeX - var1.lastCapeX) * var2 - (var1.lastX + (var1.x - var1.lastX) * var2);
            double var23 = var1.lastCapeY + (var1.capeY - var1.lastCapeY) * var2 - (var1.lastY + (var1.y - var1.lastY) * var2);
            double var8 = var1.lastCapeZ + (var1.capeZ - var1.lastCapeZ) * var2 - (var1.lastZ + (var1.z - var1.lastZ) * var2);
            float var10 = var1.lastBodyYaw + (var1.bodyYaw - var1.lastBodyYaw) * var2;
            double var11 = MathHelper.sin(var10 * (float) Math.PI / 180.0F);
            double var13 = -MathHelper.cos(var10 * (float) Math.PI / 180.0F);
            float var15 = (float)var23 * 10.0F;
            if (var15 < -6.0F) {
                var15 = -6.0F;
            }

            if (var15 > 32.0F) {
                var15 = 32.0F;
            }

            float var16 = (float)(var20 * var11 + var8 * var13) * 100.0F;
            float var17 = (float)(var20 * var13 - var8 * var11) * 100.0F;
            if (var16 < 0.0F) {
                var16 = 0.0F;
            }

            float var18 = var1.lastBob + (var1.bob - var1.lastBob) * var2;
            var15 += MathHelper.sin((var1.lastWalkDistance + (var1.walkDistance - var1.lastWalkDistance) * var2) * 6.0F) * 32.0F * var18;
            if (var1.isSneaking()) {
                var15 += 25.0F;
            }

            GL11.glRotatef(6.0F + var16 / 2.0F + var15, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var17 / 2.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var17 / 2.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            this.player.renderCape(0.0625F);
            GL11.glPopMatrix();
        }

        ItemStack var21 = var1.inventory.getSelectedItem();
        if (var21 != null) {
            GL11.glPushMatrix();
            this.player.rightArm.transform(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var1.fishingBobber != null) {
                var21 = new ItemStack(Item.STICK);
            }

            UseAction var22 = null;
            if (var1.getItemUseTimer() > 0) {
                var22 = var21.getUseAction();
            }

            if (var21.id < 256 && BlockRenderer.isItem3d(Block.BY_ID[var21.id].getRenderType())) {
                float var27 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var27 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var27, -var27, var27);
            } else if (var21.id == Item.BOW.id) {
                float var24 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var24, -var24, var24);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (Item.BY_ID[var21.id].isHandheld()) {
                float var25 = 0.625F;
                if (Item.BY_ID[var21.id].shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                if (var1.getItemUseTimer() > 0 && var22 == UseAction.BLOCK) {
                    GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                }

                GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                GL11.glScalef(var25, -var25, var25);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var26 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var26, var26, var26);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var21.getItem().isLayered()) {
                for (int var29 = 0; var29 <= 1; var29++) {
                    int var30 = var21.getItem().getDisplayColor(var21, var29);
                    float var31 = (var30 >> 16 & 0xFF) / 255.0F;
                    float var9 = (var30 >> 8 & 0xFF) / 255.0F;
                    float var32 = (var30 & 0xFF) / 255.0F;
                    GL11.glColor4f(var31, var9, var32, 1.0F);
                    this.dispatcher.itemInHandRenderer.render(var1, var21, var29);
                }
            } else {
                this.dispatcher.itemInHandRenderer.render(var1, var21, 0);
            }

            GL11.glPopMatrix();
        }
    }

    protected void applyScale(PlayerEntity var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }

    public void renderRightHand() {
        this.player.attackAnimationProgress = 0.0F;
        this.player.setupAnimation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        this.player.rightArm.render(0.0625F);
    }

    protected void applyTranslation(PlayerEntity var1, double var2, double var4, double var6) {
        if (var1.isAlive() && var1.isSleeping()) {
            super.applyTranslation(var1, var2 + var1.sleepingCameraOffsetX, var4 + var1.sleepingCameraOffsetY, var6 + var1.sleepingCameraOffsetZ);
        } else {
            super.applyTranslation(var1, var2, var4, var6);
        }
    }

    protected void applyRotation(PlayerEntity var1, float var2, float var3, float var4) {
        if (var1.isAlive() && var1.isSleeping()) {
            GL11.glRotatef(var1.getSleepingCameraAngle(), 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.getDeathYaw(var1), 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
        } else {
            super.applyRotation(var1, var2, var3, var4);
        }
    }
}

