package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.mob.player.ClientPlayerEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.block.entity.SkullRenderer;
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
                    if (var4.hasEnchantments()) {
                        return 31;
                    }

                    return 16;
                }

                GL11.glColor3f(var8, var8, var8);
                if (var4.hasEnchantments()) {
                    return 15;
                }

                return 1;
            }
        }

        return -1;
    }

    protected void renderArmorPiece(PlayerEntity var1, int var2, float var3) {
        ItemStack var4 = var1.inventory.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                ArmorItem var6 = (ArmorItem)var5;
                this.bindTexture("/armor/" + ARMOR_VARIANTS[var6.material] + "_" + (var2 == 2 ? 2 : 1) + "_b.png");
                float var7 = 1.0F;
                GL11.glColor3f(var7, var7, var7);
            }
        }
    }

    public void render(PlayerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        float var10 = 1.0F;
        GL11.glColor3f(var10, var10, var10);
        ItemStack var11 = var1.inventory.getSelectedItem();
        this.armor1.itemInRightHand = this.armor2.itemInRightHand = this.player.itemInRightHand = var11 != null ? 1 : 0;
        if (var11 != null && var1.getItemUseTimer() > 0) {
            UseAction var12 = var11.getUseAction();
            if (var12 == UseAction.BLOCK) {
                this.armor1.itemInRightHand = this.armor2.itemInRightHand = this.player.itemInRightHand = 3;
            } else if (var12 == UseAction.BOW) {
                this.armor1.aimingBow = this.armor2.aimingBow = this.player.aimingBow = true;
            }
        }

        this.armor1.sneaking = this.armor2.sneaking = this.player.sneaking = var1.isSneaking();
        double var14 = var4 - var1.eyeHeight;
        if (var1.isSneaking() && !(var1 instanceof ClientPlayerEntity)) {
            var14 -= 0.125;
        }

        super.render(var1, var2, var14, var6, var8, var9);
        this.armor1.aimingBow = this.armor2.aimingBow = this.player.aimingBow = false;
        this.armor1.sneaking = this.armor2.sneaking = this.player.sneaking = false;
        this.armor1.itemInRightHand = this.armor2.itemInRightHand = this.player.itemInRightHand = 0;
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
        float var3 = 1.0F;
        GL11.glColor3f(var3, var3, var3);
        super.renderMore(var1, var2);
        super.renderStuckArrows(var1, var2);
        ItemStack var4 = var1.inventory.getArmor(3);
        if (var4 != null) {
            GL11.glPushMatrix();
            this.player.head.transform(0.0625F);
            if (var4.getItem().id < 256) {
                if (BlockRenderer.isItem3d(Block.BY_ID[var4.id].getRenderType())) {
                    float var5 = 0.625F;
                    GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glScalef(var5, -var5, -var5);
                }

                this.dispatcher.itemInHandRenderer.render(var1, var4, 0);
            } else if (var4.getItem().id == Item.SKULL.id) {
                float var20 = 1.0625F;
                GL11.glScalef(var20, -var20, -var20);
                String var6 = "";
                if (var4.hasNbt() && var4.getNbt().contains("SkullOwner")) {
                    var6 = var4.getNbt().getString("SkullOwner");
                }

                SkullRenderer.INSTANCE.render(-0.5F, 0.0F, -0.5F, 1, 180.0F, var4.getMetadata(), var6);
            }

            GL11.glPopMatrix();
        }

        if (var1.name.equals("deadmau5") && this.bindHttpTexture(var1.skin, null)) {
            for (int var21 = 0; var21 < 2; var21++) {
                float var24 = var1.lastYaw + (var1.yaw - var1.lastYaw) * var2 - (var1.lastBodyYaw + (var1.bodyYaw - var1.lastBodyYaw) * var2);
                float var7 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var2;
                GL11.glPushMatrix();
                GL11.glRotatef(var24, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var7, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.375F * (var21 * 2 - 1), 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, -0.375F, 0.0F);
                GL11.glRotatef(-var7, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-var24, 0.0F, 1.0F, 0.0F);
                float var8 = 1.3333334F;
                GL11.glScalef(var8, var8, var8);
                this.player.renderDeadmau5Ears(0.0625F);
                GL11.glPopMatrix();
            }
        }

        if (this.bindHttpTexture(var1.cape, null) && !var1.isInvisible() && !var1.hidesCape()) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
            double var22 = var1.lastCapeX + (var1.capeX - var1.lastCapeX) * var2 - (var1.lastX + (var1.x - var1.lastX) * var2);
            double var26 = var1.lastCapeY + (var1.capeY - var1.lastCapeY) * var2 - (var1.lastY + (var1.y - var1.lastY) * var2);
            double var9 = var1.lastCapeZ + (var1.capeZ - var1.lastCapeZ) * var2 - (var1.lastZ + (var1.z - var1.lastZ) * var2);
            float var11 = var1.lastBodyYaw + (var1.bodyYaw - var1.lastBodyYaw) * var2;
            double var12 = MathHelper.sin(var11 * (float) Math.PI / 180.0F);
            double var14 = -MathHelper.cos(var11 * (float) Math.PI / 180.0F);
            float var16 = (float)var26 * 10.0F;
            if (var16 < -6.0F) {
                var16 = -6.0F;
            }

            if (var16 > 32.0F) {
                var16 = 32.0F;
            }

            float var17 = (float)(var22 * var12 + var9 * var14) * 100.0F;
            float var18 = (float)(var22 * var14 - var9 * var12) * 100.0F;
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

        ItemStack var23 = var1.inventory.getSelectedItem();
        if (var23 != null) {
            GL11.glPushMatrix();
            this.player.rightArm.transform(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var1.fishingBobber != null) {
                var23 = new ItemStack(Item.STICK);
            }

            UseAction var25 = null;
            if (var1.getItemUseTimer() > 0) {
                var25 = var23.getUseAction();
            }

            if (var23.id < 256 && BlockRenderer.isItem3d(Block.BY_ID[var23.id].getRenderType())) {
                float var30 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var30 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(-var30, -var30, var30);
            } else if (var23.id == Item.BOW.id) {
                float var27 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var27, -var27, var27);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (Item.BY_ID[var23.id].isHandheld()) {
                float var28 = 0.625F;
                if (Item.BY_ID[var23.id].shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                if (var1.getItemUseTimer() > 0 && var25 == UseAction.BLOCK) {
                    GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                }

                GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                GL11.glScalef(var28, -var28, var28);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var29 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var29, var29, var29);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var23.getItem().isLayered()) {
                for (int var33 = 0; var33 <= 1; var33++) {
                    int var35 = var23.getItem().getDisplayColor(var23, var33);
                    float var37 = (var35 >> 16 & 0xFF) / 255.0F;
                    float var38 = (var35 >> 8 & 0xFF) / 255.0F;
                    float var39 = (var35 & 0xFF) / 255.0F;
                    GL11.glColor4f(var37, var38, var39, 1.0F);
                    this.dispatcher.itemInHandRenderer.render(var1, var23, var33);
                }
            } else {
                int var32 = var23.getItem().getDisplayColor(var23, 0);
                float var34 = (var32 >> 16 & 0xFF) / 255.0F;
                float var36 = (var32 >> 8 & 0xFF) / 255.0F;
                float var10 = (var32 & 0xFF) / 255.0F;
                GL11.glColor4f(var34, var36, var10, 1.0F);
                this.dispatcher.itemInHandRenderer.render(var1, var23, 0);
            }

            GL11.glPopMatrix();
        }
    }

    protected void applyScale(PlayerEntity var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }

    public void renderRightHand(PlayerEntity var1) {
        float var2 = 1.0F;
        GL11.glColor3f(var2, var2, var2);
        this.player.attackAnimationProgress = 0.0F;
        this.player.setupAnimation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, var1);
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

