package net.minecraft.client.render.entity;

import com.mojang.authlib.GameProfile;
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
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.util.ChatUtil;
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
                if (var6.method_4602() == ArmorMaterial.CLOTH) {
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

    protected void method_5801(AbstractClientPlayerEntity var1, int var2, float var3) {
        ItemStack var4 = var1.inventory.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                this.bindTexture(BipedEntityRenderer.method_5759((ArmorItem)var5, var2, "overlay"));
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
            }
        }
    }

    public void render(AbstractClientPlayerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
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

    protected Identifier getTexture(AbstractClientPlayerEntity var1) {
        return var1.getCapeId();
    }

    protected void method_1582(AbstractClientPlayerEntity var1, float var2) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        super.method_5785(var1, var2);
        super.method_5788(var1, var2);
        ItemStack var3 = var1.inventory.getArmor(3);
        if (var3 != null) {
            GL11.glPushMatrix();
            this.field_2133.head.preRender(0.0625F);
            if (var3.getItem() instanceof BlockItem) {
                if (BlockRenderer.method_1455(Block.getBlockFromItem(var3.getItem()).getBlockType())) {
                    float var4 = 0.625F;
                    GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glScalef(var4, -var4, -var4);
                }

                this.dispatcher.heldItemRenderer.method_5731(var1, var3, 0);
            } else if (var3.getItem() == Items.SKULL) {
                float var20 = 1.0625F;
                GL11.glScalef(var20, -var20, -var20);
                GameProfile var5 = null;
                if (var3.hasNbt()) {
                    NbtCompound var6 = var3.getNbt();
                    if (var6.contains("SkullOwner", 10)) {
                        var5 = NbtHelper.toGameProfile(var6.getCompound("SkullOwner"));
                    } else if (var6.contains("SkullOwner", 8) && !ChatUtil.isEmpty(var6.getString("SkullOwner"))) {
                        var5 = new GameProfile(null, var6.getString("SkullOwner"));
                    }
                }

                SkullBlockEntityRenderer.instance.method_4363(-0.5F, 0.0F, -0.5F, 1, 180.0F, var3.getData(), var5);
            }

            GL11.glPopMatrix();
        }

        if (var1.getTranslationKey().equals("deadmau5") && var1.hasSkinTexture()) {
            this.bindTexture(var1.getCapeId());

            for (int var21 = 0; var21 < 2; var21++) {
                float var23 = var1.prevYaw + (var1.yaw - var1.prevYaw) * var2 - (var1.prevBodyYaw + (var1.bodyYaw - var1.prevBodyYaw) * var2);
                float var26 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var2;
                GL11.glPushMatrix();
                GL11.glRotatef(var23, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var26, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.375F * (var21 * 2 - 1), 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, -0.375F, 0.0F);
                GL11.glRotatef(-var26, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-var23, 0.0F, 1.0F, 0.0F);
                float var7 = 1.3333334F;
                GL11.glScalef(var7, var7, var7);
                this.field_2133.method_1170(0.0625F);
                GL11.glPopMatrix();
            }
        }

        boolean var22 = var1.canRenderCapeTexture();
        if (var22 && !var1.isInvisible() && !var1.method_4577()) {
            this.bindTexture(var1.getSkinId());
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
            double var24 = var1.capeX + (var1.prevCapeX - var1.capeX) * var2 - (var1.prevX + (var1.x - var1.prevX) * var2);
            double var28 = var1.capeY + (var1.prevCapeY - var1.capeY) * var2 - (var1.prevY + (var1.y - var1.prevY) * var2);
            double var9 = var1.capeZ + (var1.prevCapeZ - var1.capeZ) * var2 - (var1.prevZ + (var1.z - var1.prevZ) * var2);
            float var11 = var1.prevBodyYaw + (var1.bodyYaw - var1.prevBodyYaw) * var2;
            double var12 = MathHelper.sin(var11 * (float) Math.PI / 180.0F);
            double var14 = -MathHelper.cos(var11 * (float) Math.PI / 180.0F);
            float var16 = (float)var28 * 10.0F;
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

            float var19 = var1.prevStrideDistance + (var1.strideDistance - var1.prevStrideDistance) * var2;
            var16 += MathHelper.sin((var1.prevHorizontalSpeed + (var1.horizontalSpeed - var1.prevHorizontalSpeed) * var2) * 6.0F) * 32.0F * var19;
            if (var1.isSneaking()) {
                var16 += 25.0F;
            }

            GL11.glRotatef(6.0F + var17 / 2.0F + var16, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var18 / 2.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var18 / 2.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            this.field_2133.method_1171(0.0625F);
            GL11.glPopMatrix();
        }

        ItemStack var25 = var1.inventory.getMainHandStack();
        if (var25 != null) {
            GL11.glPushMatrix();
            this.field_2133.field_1476.preRender(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var1.fishHook != null) {
                var25 = new ItemStack(Items.STICK);
            }

            UseAction var27 = null;
            if (var1.getItemUseTicks() > 0) {
                var27 = var25.getUseAction();
            }

            if (var25.getItem() instanceof BlockItem && BlockRenderer.method_1455(Block.getBlockFromItem(var25.getItem()).getBlockType())) {
                float var32 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var32 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(-var32, -var32, var32);
            } else if (var25.getItem() == Items.BOW) {
                float var29 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var29, -var29, var29);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var25.getItem().isHandheld()) {
                float var30 = 0.625F;
                if (var25.getItem().shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                if (var1.getItemUseTicks() > 0 && var27 == UseAction.BLOCK) {
                    GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                }

                GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                GL11.glScalef(var30, -var30, var30);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var31 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var31, var31, var31);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var25.getItem().method_3397()) {
                for (int var35 = 0; var35 <= 1; var35++) {
                    int var36 = var25.getItem().getDisplayColor(var25, var35);
                    float var38 = (var36 >> 16 & 0xFF) / 255.0F;
                    float var39 = (var36 >> 8 & 0xFF) / 255.0F;
                    float var40 = (var36 & 0xFF) / 255.0F;
                    GL11.glColor4f(var38, var39, var40, 1.0F);
                    this.dispatcher.heldItemRenderer.method_5731(var1, var25, var35);
                }
            } else {
                int var34 = var25.getItem().getDisplayColor(var25, 0);
                float var8 = (var34 >> 16 & 0xFF) / 255.0F;
                float var37 = (var34 >> 8 & 0xFF) / 255.0F;
                float var10 = (var34 & 0xFF) / 255.0F;
                GL11.glColor4f(var8, var37, var10, 1.0F);
                this.dispatcher.heldItemRenderer.method_5731(var1, var25, 0);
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
                    this.renderLabelIfPresent(var1, var14.getScore() + " " + var13.getDisplayName(), var2, var4 - 1.5, var6, 64);
                } else {
                    this.renderLabelIfPresent(var1, var14.getScore() + " " + var13.getDisplayName(), var2, var4, var6, 64);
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

