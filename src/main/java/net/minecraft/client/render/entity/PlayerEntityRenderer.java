package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.util.Identifier;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class PlayerEntityRenderer extends LivingEntityRenderer {
    private static final Identifier field_6514 = new Identifier("textures/entity/steve.png");
    private BiPedModel field_2133 = (BiPedModel)this.model;
    private BiPedModel field_2134 = new BiPedModel(1.0F);
    private BiPedModel field_2135 = new BiPedModel(0.5F);

    public PlayerEntityRenderer() {
        super(new BiPedModel(0.0F), 0.5F);
    }

    protected int method_5800(AbstractClientPlayerEntity var1, int var2, float var3) {
        ItemStack var4 = var1.inventory.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                ArmorItem var6 = (ArmorItem)var5;
                this.bindTexture(BipedEntityRenderer.method_5758(var6, var2));
                BiPedModel var7 = var2 == 2 ? this.field_2135 : this.field_2134;
                var7.head.visible = var2 == 0;
                var7.hat.visible = var2 == 0;
                var7.body.visible = var2 == 1 || var2 == 2;
                var7.field_1476.visible = var2 == 1;
                var7.field_1477.visible = var2 == 1;
                var7.field_1478.visible = var2 == 2 || var2 == 3;
                var7.field_1479.visible = var2 == 2 || var2 == 3;
                this.method_5770(var7);
                var7.handSwingProgress = this.model.handSwingProgress;
                var7.riding = this.model.riding;
                var7.child = this.model.child;
                float var8 = 1.0F;
                if (var6.method_4602() == ArmorMaterial.CLOTH) {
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

    protected void method_5801(AbstractClientPlayerEntity var1, int var2, float var3) {
        ItemStack var4 = var1.inventory.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                this.bindTexture(BipedEntityRenderer.method_5759((ArmorItem)var5, var2, "overlay"));
                float var6 = 1.0F;
                GL11.glColor3f(var6, var6, var6);
            }
        }
    }

    public void render(AbstractClientPlayerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        float var10 = 1.0F;
        GL11.glColor3f(var10, var10, var10);
        ItemStack var11 = var1.inventory.getMainHandStack();
        this.field_2134.rightArmPose = this.field_2135.rightArmPose = this.field_2133.rightArmPose = var11 != null ? 1 : 0;
        if (var11 != null && var1.getItemUseTicks() > 0) {
            UseAction var12 = var11.getUseAction();
            if (var12 == UseAction.BLOCK) {
                this.field_2134.rightArmPose = this.field_2135.rightArmPose = this.field_2133.rightArmPose = 3;
            } else if (var12 == UseAction.BOW) {
                this.field_2134.aiming = this.field_2135.aiming = this.field_2133.aiming = true;
            }
        }

        this.field_2134.sneaking = this.field_2135.sneaking = this.field_2133.sneaking = var1.isSneaking();
        double var14 = var4 - var1.heightOffset;
        if (var1.isSneaking() && !(var1 instanceof ClientPlayerEntity)) {
            var14 -= 0.125;
        }

        super.render(var1, var2, var14, var6, var8, var9);
        this.field_2134.aiming = this.field_2135.aiming = this.field_2133.aiming = false;
        this.field_2134.sneaking = this.field_2135.sneaking = this.field_2133.sneaking = false;
        this.field_2134.rightArmPose = this.field_2135.rightArmPose = this.field_2133.rightArmPose = 0;
    }

    protected Identifier getTexture(AbstractClientPlayerEntity var1) {
        return var1.getCapeId();
    }

    protected void method_1582(AbstractClientPlayerEntity var1, float var2) {
        float var3 = 1.0F;
        GL11.glColor3f(var3, var3, var3);
        super.method_5785(var1, var2);
        super.method_5788(var1, var2);
        ItemStack var4 = var1.inventory.getArmor(3);
        if (var4 != null) {
            GL11.glPushMatrix();
            this.field_2133.head.preRender(0.0625F);
            if (var4.getItem().id < 256) {
                if (BlockRenderer.method_1455(Block.BLOCKS[var4.id].getBlockType())) {
                    float var5 = 0.625F;
                    GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glScalef(var5, -var5, -var5);
                }

                this.dispatcher.heldItemRenderer.method_5731(var1, var4, 0);
            } else if (var4.getItem().id == Item.SKULL.id) {
                float var23 = 1.0625F;
                GL11.glScalef(var23, -var23, -var23);
                String var6 = "";
                if (var4.hasNbt() && var4.getNbt().contains("SkullOwner")) {
                    var6 = var4.getNbt().getString("SkullOwner");
                }

                SkullBlockEntityRenderer.instance.method_4363(-0.5F, 0.0F, -0.5F, 1, 180.0F, var4.getData(), var6);
            }

            GL11.glPopMatrix();
        }

        if (var1.getUsername().equals("deadmau5") && var1.method_5723().method_5819()) {
            this.bindTexture(var1.getCapeId());

            for (int var24 = 0; var24 < 2; var24++) {
                float var26 = var1.prevYaw + (var1.yaw - var1.prevYaw) * var2 - (var1.prevBodyYaw + (var1.bodyYaw - var1.prevBodyYaw) * var2);
                float var7 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var2;
                GL11.glPushMatrix();
                GL11.glRotatef(var26, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var7, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.375F * (var24 * 2 - 1), 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, -0.375F, 0.0F);
                GL11.glRotatef(-var7, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-var26, 0.0F, 1.0F, 0.0F);
                float var8 = 1.3333334F;
                GL11.glScalef(var8, var8, var8);
                this.field_2133.method_1170(0.0625F);
                GL11.glPopMatrix();
            }
        }

        boolean var25 = var1.method_5724().method_5819();
        boolean var27 = !var1.isInvisible();
        boolean var28 = !var1.method_4577();
        if (var25 && var27 && var28) {
            this.bindTexture(var1.getSkinId());
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
            double var29 = var1.capeX + (var1.prevCapeX - var1.capeX) * var2 - (var1.prevX + (var1.x - var1.prevX) * var2);
            double var10 = var1.capeY + (var1.prevCapeY - var1.capeY) * var2 - (var1.prevY + (var1.y - var1.prevY) * var2);
            double var12 = var1.capeZ + (var1.prevCapeZ - var1.capeZ) * var2 - (var1.prevZ + (var1.z - var1.prevZ) * var2);
            float var14 = var1.prevBodyYaw + (var1.bodyYaw - var1.prevBodyYaw) * var2;
            double var15 = MathHelper.sin(var14 * (float) Math.PI / 180.0F);
            double var17 = -MathHelper.cos(var14 * (float) Math.PI / 180.0F);
            float var19 = (float)var10 * 10.0F;
            if (var19 < -6.0F) {
                var19 = -6.0F;
            }

            if (var19 > 32.0F) {
                var19 = 32.0F;
            }

            float var20 = (float)(var29 * var15 + var12 * var17) * 100.0F;
            float var21 = (float)(var29 * var17 - var12 * var15) * 100.0F;
            if (var20 < 0.0F) {
                var20 = 0.0F;
            }

            float var22 = var1.prevStrideDistance + (var1.strideDistance - var1.prevStrideDistance) * var2;
            var19 += MathHelper.sin((var1.prevHorizontalSpeed + (var1.horizontalSpeed - var1.prevHorizontalSpeed) * var2) * 6.0F) * 32.0F * var22;
            if (var1.isSneaking()) {
                var19 += 25.0F;
            }

            GL11.glRotatef(6.0F + var20 / 2.0F + var19, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var21 / 2.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var21 / 2.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            this.field_2133.method_1171(0.0625F);
            GL11.glPopMatrix();
        }

        ItemStack var30 = var1.inventory.getMainHandStack();
        if (var30 != null) {
            GL11.glPushMatrix();
            this.field_2133.field_1476.preRender(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var1.fishHook != null) {
                var30 = new ItemStack(Item.STICK);
            }

            UseAction var9 = null;
            if (var1.getItemUseTicks() > 0) {
                var9 = var30.getUseAction();
            }

            if (var30.id < 256 && BlockRenderer.method_1455(Block.BLOCKS[var30.id].getBlockType())) {
                float var34 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var34 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(-var34, -var34, var34);
            } else if (var30.id == Item.BOW.id) {
                float var31 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var31, -var31, var31);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (Item.ITEMS[var30.id].isHandheld()) {
                float var32 = 0.625F;
                if (Item.ITEMS[var30.id].shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                if (var1.getItemUseTicks() > 0 && var9 == UseAction.BLOCK) {
                    GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                }

                GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                GL11.glScalef(var32, -var32, var32);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var33 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var33, var33, var33);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var30.getItem().method_3397()) {
                for (int var37 = 0; var37 <= 1; var37++) {
                    int var38 = var30.getItem().getDisplayColor(var30, var37);
                    float var40 = (var38 >> 16 & 0xFF) / 255.0F;
                    float var41 = (var38 >> 8 & 0xFF) / 255.0F;
                    float var42 = (var38 & 0xFF) / 255.0F;
                    GL11.glColor4f(var40, var41, var42, 1.0F);
                    this.dispatcher.heldItemRenderer.method_5731(var1, var30, var37);
                }
            } else {
                int var36 = var30.getItem().getDisplayColor(var30, 0);
                float var11 = (var36 >> 16 & 0xFF) / 255.0F;
                float var39 = (var36 >> 8 & 0xFF) / 255.0F;
                float var13 = (var36 & 0xFF) / 255.0F;
                GL11.glColor4f(var11, var39, var13, 1.0F);
                this.dispatcher.heldItemRenderer.method_5731(var1, var30, 0);
            }

            GL11.glPopMatrix();
        }
    }

    protected void scale(AbstractClientPlayerEntity var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }

    protected void method_5185(AbstractClientPlayerEntity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        if (var10 < 100.0) {
            Scoreboard var12 = var1.getScoreboard();
            ScoreboardObjective var13 = var12.getObjectiveForSlot(2);
            if (var13 != null) {
                ScoreboardPlayerScore var14 = var12.getPlayerScore(var1.getTranslationKey(), var13);
                if (var1.isSleeping()) {
                    this.method_5780(var1, var14.getScore() + " " + var13.getDisplayName(), var2, var4 - 1.5, var6, 64);
                } else {
                    this.method_5780(var1, var14.getScore() + " " + var13.getDisplayName(), var2, var4, var6, 64);
                }

                var4 += this.getFontRenderer().fontHeight * 1.15F * var9;
            }
        }

        super.method_5774(var1, var2, var4, var6, var8, var9, var10);
    }

    public void method_4339(PlayerEntity var1) {
        float var2 = 1.0F;
        GL11.glColor3f(var2, var2, var2);
        this.field_2133.handSwingProgress = 0.0F;
        this.field_2133.setAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, var1);
        this.field_2133.field_1476.render(0.0625F);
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
            GL11.glRotatef(var1.method_3183(), 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.method_5771(var1), 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
        } else {
            super.method_5777(var1, var2, var3, var4);
        }
    }
}

