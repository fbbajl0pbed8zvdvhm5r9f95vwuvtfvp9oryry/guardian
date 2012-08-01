package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class PlayerEntityRenderer extends MobEntityRenderer {
    private BiPedModel field_2133 = (BiPedModel)this.field_2130;
    private BiPedModel field_2134 = new BiPedModel(1.0F);
    private BiPedModel field_2135 = new BiPedModel(0.5F);
    private static final String[] field_2136 = new String[]{"cloth", "chain", "iron", "diamond", "gold"};

    public PlayerEntityRenderer() {
        super(new BiPedModel(0.0F), 0.5F);
    }

    protected int method_1584(PlayerEntity var1, int var2, float var3) {
        ItemStack var4 = var1.inventory.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                ArmorItem var6 = (ArmorItem)var5;
                this.method_1529("/armor/" + field_2136[var6.materialId] + "_" + (var2 == 2 ? 2 : 1) + ".png");
                BiPedModel var7 = var2 == 2 ? this.field_2135 : this.field_2134;
                var7.head.visible = var2 == 0;
                var7.hat.visible = var2 == 0;
                var7.body.visible = var2 == 1 || var2 == 2;
                var7.field_1476.visible = var2 == 1;
                var7.field_1477.visible = var2 == 1;
                var7.field_1478.visible = var2 == 2 || var2 == 3;
                var7.field_1479.visible = var2 == 2 || var2 == 3;
                this.method_1556(var7);
                if (var4.hasEnchantments()) {
                    return 15;
                }

                return 1;
            }
        }

        return -1;
    }

    public void render(PlayerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ItemStack var10 = var1.inventory.getMainHandStack();
        this.field_2134.rightArmPose = this.field_2135.rightArmPose = this.field_2133.rightArmPose = var10 != null ? 1 : 0;
        if (var10 != null && var1.getItemUseTicks() > 0) {
            UseAction var11 = var10.getUseAction();
            if (var11 == UseAction.BLOCK) {
                this.field_2134.rightArmPose = this.field_2135.rightArmPose = this.field_2133.rightArmPose = 3;
            } else if (var11 == UseAction.BOW) {
                this.field_2134.aiming = this.field_2135.aiming = this.field_2133.aiming = true;
            }
        }

        this.field_2134.sneaking = this.field_2135.sneaking = this.field_2133.sneaking = var1.isSneaking();
        double var13 = var4 - var1.heightOffset;
        if (var1.isSneaking() && !(var1 instanceof ClientPlayerEntity)) {
            var13 -= 0.125;
        }

        super.render(var1, var2, var13, var6, var8, var9);
        this.field_2134.aiming = this.field_2135.aiming = this.field_2133.aiming = false;
        this.field_2134.sneaking = this.field_2135.sneaking = this.field_2133.sneaking = false;
        this.field_2134.rightArmPose = this.field_2135.rightArmPose = this.field_2133.rightArmPose = 0;
    }

    protected void method_1580(PlayerEntity var1, double var2, double var4, double var6) {
        if (Minecraft.isHudEnabled() && var1 != this.dispatcher.cameraEntity) {
            float var8 = 1.6F;
            float var9 = 0.016666668F * var8;
            double var10 = var1.squaredDistanceTo(this.dispatcher.cameraEntity);
            float var12 = var1.isSneaking() ? 32.0F : 64.0F;
            if (var10 < var12 * var12) {
                String var13 = var1.username;
                if (var1.isSneaking()) {
                    TextRenderer var14 = this.getFontRenderer();
                    GL11.glPushMatrix();
                    GL11.glTranslatef((float)var2 + 0.0F, (float)var4 + 2.3F, (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
                    GL11.glScalef(-var9, -var9, var9);
                    GL11.glDisable(2896);
                    GL11.glTranslatef(0.0F, 0.25F / var9, 0.0F);
                    GL11.glDepthMask(false);
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(770, 771);
                    Tessellator var15 = Tessellator.INSTANCE;
                    GL11.glDisable(3553);
                    var15.begin();
                    int var16 = var14.getStringWidth(var13) / 2;
                    var15.color(0.0F, 0.0F, 0.0F, 0.25F);
                    var15.vertex(-var16 - 1, -1.0, 0.0);
                    var15.vertex(-var16 - 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, -1.0, 0.0);
                    var15.end();
                    GL11.glEnable(3553);
                    GL11.glDepthMask(true);
                    var14.method_964(var13, -var14.getStringWidth(var13) / 2, 0, 553648127);
                    GL11.glEnable(2896);
                    GL11.glDisable(3042);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glPopMatrix();
                } else if (var1.method_2641()) {
                    this.method_1565(var1, var13, var2, var4 - 1.5, var6, 64);
                } else {
                    this.method_1565(var1, var13, var2, var4, var6, 64);
                }
            }
        }
    }

    protected void method_1582(PlayerEntity var1, float var2) {
        super.method_1569(var1, var2);
        ItemStack var3 = var1.inventory.getArmor(3);
        if (var3 != null && var3.getItem().id < 256) {
            GL11.glPushMatrix();
            this.field_2133.head.preRender(0.0625F);
            if (BlockRenderer.method_1455(Block.BLOCKS[var3.id].getBlockType())) {
                float var4 = 0.625F;
                GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var4, -var4, var4);
            }

            this.dispatcher.heldItemRenderer.method_1357(var1, var3, 0);
            GL11.glPopMatrix();
        }

        if (var1.username.equals("deadmau5") && this.method_1530(var1.skinUrl, null)) {
            for (int var19 = 0; var19 < 2; var19++) {
                float var5 = var1.prevYaw + (var1.yaw - var1.prevYaw) * var2 - (var1.field_3314 + (var1.field_3313 - var1.field_3314) * var2);
                float var6 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var2;
                GL11.glPushMatrix();
                GL11.glRotatef(var5, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var6, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.375F * (var19 * 2 - 1), 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, -0.375F, 0.0F);
                GL11.glRotatef(-var6, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-var5, 0.0F, 1.0F, 0.0F);
                float var7 = 1.3333334F;
                GL11.glScalef(var7, var7, var7);
                this.field_2133.method_1170(0.0625F);
                GL11.glPopMatrix();
            }
        }

        if (this.method_1530(var1.field_4008, null)) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
            double var20 = var1.capeX + (var1.prevCapeX - var1.capeX) * var2 - (var1.prevX + (var1.x - var1.prevX) * var2);
            double var23 = var1.capeY + (var1.prevCapeY - var1.capeY) * var2 - (var1.prevY + (var1.y - var1.prevY) * var2);
            double var8 = var1.capeZ + (var1.prevCapeZ - var1.capeZ) * var2 - (var1.prevZ + (var1.z - var1.prevZ) * var2);
            float var10 = var1.field_3314 + (var1.field_3313 - var1.field_3314) * var2;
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

            float var18 = var1.prevStrideDistance + (var1.strideDistance - var1.prevStrideDistance) * var2;
            var15 += MathHelper.sin((var1.prevHorizontalSpeed + (var1.horizontalSpeed - var1.prevHorizontalSpeed) * var2) * 6.0F) * 32.0F * var18;
            if (var1.isSneaking()) {
                var15 += 25.0F;
            }

            GL11.glRotatef(6.0F + var16 / 2.0F + var15, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var17 / 2.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var17 / 2.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            this.field_2133.method_1171(0.0625F);
            GL11.glPopMatrix();
        }

        ItemStack var21 = var1.inventory.getMainHandStack();
        if (var21 != null) {
            GL11.glPushMatrix();
            this.field_2133.field_1476.preRender(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var1.fishHook != null) {
                var21 = new ItemStack(Item.STICK);
            }

            UseAction var22 = null;
            if (var1.getItemUseTicks() > 0) {
                var22 = var21.getUseAction();
            }

            if (var21.id < 256 && BlockRenderer.method_1455(Block.BLOCKS[var21.id].getBlockType())) {
                float var27 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var27 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var27, -var27, var27);
            } else if (var21.id == Item.field_4349.id) {
                float var24 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var24, -var24, var24);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (Item.ITEMS[var21.id].isHandheld()) {
                float var25 = 0.625F;
                if (Item.ITEMS[var21.id].shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                if (var1.getItemUseTicks() > 0 && var22 == UseAction.BLOCK) {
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

            if (var21.getItem().method_3397()) {
                for (int var29 = 0; var29 <= 1; var29++) {
                    int var30 = var21.getItem().method_3344(var21.getData(), var29);
                    float var31 = (var30 >> 16 & 0xFF) / 255.0F;
                    float var9 = (var30 >> 8 & 0xFF) / 255.0F;
                    float var32 = (var30 & 0xFF) / 255.0F;
                    GL11.glColor4f(var31, var9, var32, 1.0F);
                    this.dispatcher.heldItemRenderer.method_1357(var1, var21, var29);
                }
            } else {
                this.dispatcher.heldItemRenderer.method_1357(var1, var21, 0);
            }

            GL11.glPopMatrix();
        }
    }

    protected void method_1587(PlayerEntity var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }

    public void method_1585() {
        this.field_2133.handSwingProgress = 0.0F;
        this.field_2133.method_1173(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        this.field_2133.field_1476.render(0.0625F);
    }

    protected void method_1586(PlayerEntity var1, double var2, double var4, double var6) {
        if (var1.isAlive() && var1.method_2641()) {
            super.method_1558(var1, var2 + var1.field_3993, var4 + var1.field_4009, var6 + var1.field_3994);
        } else {
            super.method_1558(var1, var2, var4, var6);
        }
    }

    protected void method_1583(PlayerEntity var1, float var2, float var3, float var4) {
        if (var1.isAlive() && var1.method_2641()) {
            GL11.glRotatef(var1.method_3183(), 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.method_1557(var1), 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
        } else {
            super.method_1562(var1, var2, var3, var4);
        }
    }
}

