package net.minecraft.client.render.item;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Texture;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.ControllablePlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WoolItem;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HeldItemRenderer {
    private static final Identifier field_6457 = new Identifier("textures/misc/enchanted_item_glint.png");
    private static final Identifier MAP_BACKGROUND = new Identifier("textures/map/map_background.png");
    private static final Identifier UNDERWATER_TEXTURE = new Identifier("textures/misc/underwater.png");
    private MinecraftClient client;
    private ItemStack mainHand;
    private float equipProgress;
    private float lastEquipProgress;
    private BlockRenderer blockRenderer = new BlockRenderer();
    private int selectedSlot = -1;

    public HeldItemRenderer(MinecraftClient var1) {
        this.client = var1;
    }

    public void method_5731(LivingEntity var1, ItemStack var2, int var3) {
        GL11.glPushMatrix();
        TextureManager var4 = this.client.getTextureManager();
        Item var5 = var2.getItem();
        Block var6 = Block.getBlockFromItem(var5);
        if (var2 != null && var6 != null && var6.method_479() != 0) {
            GL11.glEnable(3042);
            GL11.glEnable(2884);
            GLX.glBlendFuncSeparate(770, 771, 1, 0);
        }

        if (var2.method_3429() == 0 && var5 instanceof BlockItem && BlockRenderer.method_1455(var6.getBlockType())) {
            var4.bindTexture(var4.method_5846(0));
            if (var2 != null && var6 != null && var6.method_479() != 0) {
                GL11.glDepthMask(false);
                this.blockRenderer.method_1447(var6, var2.getData(), 1.0F);
                GL11.glDepthMask(true);
            } else {
                this.blockRenderer.method_1447(var6, var2.getData(), 1.0F);
            }
        } else {
            Texture var7 = var1.method_2630(var2, var3);
            if (var7 == null) {
                GL11.glPopMatrix();
                return;
            }

            var4.bindTexture(var4.method_5846(var2.method_3429()));
            TextureUtil.method_7024(false, false, 1.0F);
            Tessellator var8 = Tessellator.INSTANCE;
            float var9 = var7.getMinU();
            float var10 = var7.getMaxU();
            float var11 = var7.getMinV();
            float var12 = var7.getMaxV();
            float var13 = 0.0F;
            float var14 = 0.3F;
            GL11.glEnable(32826);
            GL11.glTranslatef(-var13, -var14, 0.0F);
            float var15 = 1.5F;
            GL11.glScalef(var15, var15, var15);
            GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
            method_4306(var8, var10, var11, var9, var12, var7.getWidth(), var7.getHeight(), 0.0625F);
            if (var2.hasEnchantmentGlint() && var3 == 0) {
                GL11.glDepthFunc(514);
                GL11.glDisable(2896);
                var4.bindTexture(field_6457);
                GL11.glEnable(3042);
                GLX.glBlendFuncSeparate(768, 1, 1, 0);
                float var16 = 0.76F;
                GL11.glColor4f(0.5F * var16, 0.25F * var16, 0.8F * var16, 1.0F);
                GL11.glMatrixMode(5890);
                GL11.glPushMatrix();
                float var17 = 0.125F;
                GL11.glScalef(var17, var17, var17);
                float var18 = (float)(MinecraftClient.getTime() % 3000L) / 3000.0F * 8.0F;
                GL11.glTranslatef(var18, 0.0F, 0.0F);
                GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                method_4306(var8, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glScalef(var17, var17, var17);
                var18 = (float)(MinecraftClient.getTime() % 4873L) / 4873.0F * 8.0F;
                GL11.glTranslatef(-var18, 0.0F, 0.0F);
                GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                method_4306(var8, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
                GL11.glPopMatrix();
                GL11.glMatrixMode(5888);
                GL11.glDisable(3042);
                GL11.glEnable(2896);
                GL11.glDepthFunc(515);
            }

            GL11.glDisable(32826);
            var4.bindTexture(var4.method_5846(var2.method_3429()));
            TextureUtil.method_7028();
        }

        if (var2 != null && var6 != null && var6.method_479() != 0) {
            GL11.glDisable(3042);
        }

        GL11.glPopMatrix();
    }

    public static void method_4306(Tessellator var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7) {
        var0.begin();
        var0.normal(0.0F, 0.0F, 1.0F);
        var0.vertex(0.0, 0.0, 0.0, var1, var4);
        var0.vertex(1.0, 0.0, 0.0, var3, var4);
        var0.vertex(1.0, 1.0, 0.0, var3, var2);
        var0.vertex(0.0, 1.0, 0.0, var1, var2);
        var0.end();
        var0.begin();
        var0.normal(0.0F, 0.0F, -1.0F);
        var0.vertex(0.0, 1.0, 0.0F - var7, var1, var2);
        var0.vertex(1.0, 1.0, 0.0F - var7, var3, var2);
        var0.vertex(1.0, 0.0, 0.0F - var7, var3, var4);
        var0.vertex(0.0, 0.0, 0.0F - var7, var1, var4);
        var0.end();
        float var8 = 0.5F * (var1 - var3) / var5;
        float var9 = 0.5F * (var4 - var2) / var6;
        var0.begin();
        var0.normal(-1.0F, 0.0F, 0.0F);

        for (int var10 = 0; var10 < var5; var10++) {
            float var11 = (float)var10 / var5;
            float var12 = var1 + (var3 - var1) * var11 - var8;
            float var13 = var11;
            var0.vertex(var13, 0.0, 0.0F - var7, var12, var4);
            var0.vertex(var13, 0.0, 0.0, var12, var4);
            var0.vertex(var13, 1.0, 0.0, var12, var2);
            var0.vertex(var13, 1.0, 0.0F - var7, var12, var2);
        }

        var0.end();
        var0.begin();
        var0.normal(1.0F, 0.0F, 0.0F);

        for (int var14 = 0; var14 < var5; var14++) {
            float var17 = (float)var14 / var5;
            float var20 = var1 + (var3 - var1) * var17 - var8;
            float var23 = var17 + 1.0F / var5;
            var0.vertex(var23, 1.0, 0.0F - var7, var20, var2);
            var0.vertex(var23, 1.0, 0.0, var20, var2);
            var0.vertex(var23, 0.0, 0.0, var20, var4);
            var0.vertex(var23, 0.0, 0.0F - var7, var20, var4);
        }

        var0.end();
        var0.begin();
        var0.normal(0.0F, 1.0F, 0.0F);

        for (int var15 = 0; var15 < var6; var15++) {
            float var18 = (float)var15 / var6;
            float var21 = var4 + (var2 - var4) * var18 - var9;
            float var24 = var18 + 1.0F / var6;
            var0.vertex(0.0, var24, 0.0, var1, var21);
            var0.vertex(1.0, var24, 0.0, var3, var21);
            var0.vertex(1.0, var24, 0.0F - var7, var3, var21);
            var0.vertex(0.0, var24, 0.0F - var7, var1, var21);
        }

        var0.end();
        var0.begin();
        var0.normal(0.0F, -1.0F, 0.0F);

        for (int var16 = 0; var16 < var6; var16++) {
            float var19 = (float)var16 / var6;
            float var22 = var4 + (var2 - var4) * var19 - var9;
            float var25 = var19;
            var0.vertex(1.0, var25, 0.0, var3, var22);
            var0.vertex(0.0, var25, 0.0, var1, var22);
            var0.vertex(0.0, var25, 0.0F - var7, var1, var22);
            var0.vertex(1.0, var25, 0.0F - var7, var3, var22);
        }

        var0.end();
    }

    public void renderArmHoldingItem(float var1) {
        float var2 = this.lastEquipProgress + (this.equipProgress - this.lastEquipProgress) * var1;
        ControllablePlayerEntity var3 = this.client.field_3805;
        float var4 = var3.prevPitch + (var3.pitch - var3.prevPitch) * var1;
        GL11.glPushMatrix();
        GL11.glRotatef(var4, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(var3.prevYaw + (var3.yaw - var3.prevYaw) * var1, 0.0F, 1.0F, 0.0F);
        DiffuseLighting.enableNormally();
        GL11.glPopMatrix();
        ClientPlayerEntity var5 = var3;
        float var6 = var5.lastRenderPitch + (var5.renderPitch - var5.lastRenderPitch) * var1;
        float var7 = var5.lastRenderYaw + (var5.renderYaw - var5.lastRenderYaw) * var1;
        GL11.glRotatef((var3.pitch - var6) * 0.1F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef((var3.yaw - var7) * 0.1F, 0.0F, 1.0F, 0.0F);
        ItemStack var8 = this.mainHand;
        if (var8 != null && var8.getItem() instanceof WoolItem) {
            GL11.glEnable(3042);
            GLX.glBlendFuncSeparate(770, 771, 1, 0);
        }

        int var9 = this.client.world.getLightmapCoordinates(MathHelper.floor(var3.x), MathHelper.floor(var3.y), MathHelper.floor(var3.z), 0);
        int var10 = var9 % 65536;
        int var11 = var9 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var10 / 1.0F, var11 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (var8 != null) {
            int var12 = var8.getItem().getDisplayColor(var8, 0);
            float var13 = (var12 >> 16 & 0xFF) / 255.0F;
            float var14 = (var12 >> 8 & 0xFF) / 255.0F;
            float var15 = (var12 & 0xFF) / 255.0F;
            GL11.glColor4f(var13, var14, var15, 1.0F);
        } else {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        if (var8 != null && var8.getItem() == Items.FILLED_MAP) {
            GL11.glPushMatrix();
            float var24 = 0.8F;
            float var30 = var3.getHandSwingProgress(var1);
            float var38 = MathHelper.sin(var30 * (float) Math.PI);
            float var46 = MathHelper.sin(MathHelper.sqrt(var30) * (float) Math.PI);
            GL11.glTranslatef(-var46 * 0.4F, MathHelper.sin(MathHelper.sqrt(var30) * (float) Math.PI * 2.0F) * 0.2F, -var38 * 0.2F);
            var30 = 1.0F - var4 / 45.0F + 0.1F;
            if (var30 < 0.0F) {
                var30 = 0.0F;
            }

            if (var30 > 1.0F) {
                var30 = 1.0F;
            }

            var30 = -MathHelper.cos(var30 * (float) Math.PI) * 0.5F + 0.5F;
            GL11.glTranslatef(0.0F, 0.0F * var24 - (1.0F - var2) * 1.2F - var30 * 0.5F + 0.04F, -0.9F * var24);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(var30 * -85.0F, 0.0F, 0.0F, 1.0F);
            GL11.glEnable(32826);
            this.client.getTextureManager().bindTexture(var3.getCapeId());

            for (int var39 = 0; var39 < 2; var39++) {
                int var47 = var39 * 2 - 1;
                GL11.glPushMatrix();
                GL11.glTranslatef(-0.0F, -0.6F, 1.1F * var47);
                GL11.glRotatef(-45 * var47, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(59.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-65 * var47, 0.0F, 1.0F, 0.0F);
                EntityRenderer var54 = EntityRenderDispatcher.INSTANCE.getRenderer(this.client.field_3805);
                PlayerEntityRenderer var59 = (PlayerEntityRenderer)var54;
                float var63 = 1.0F;
                GL11.glScalef(var63, var63, var63);
                var59.method_4339(this.client.field_3805);
                GL11.glPopMatrix();
            }

            var38 = var3.getHandSwingProgress(var1);
            var46 = MathHelper.sin(var38 * var38 * (float) Math.PI);
            float var55 = MathHelper.sin(MathHelper.sqrt(var38) * (float) Math.PI);
            GL11.glRotatef(-var46 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var55 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var55 * 80.0F, 1.0F, 0.0F, 0.0F);
            float var60 = 0.38F;
            GL11.glScalef(var60, var60, var60);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-1.0F, -1.0F, 0.0F);
            float var64 = 0.015625F;
            GL11.glScalef(var64, var64, var64);
            this.client.getTextureManager().bindTexture(MAP_BACKGROUND);
            Tessellator var67 = Tessellator.INSTANCE;
            GL11.glNormal3f(0.0F, 0.0F, -1.0F);
            var67.begin();
            byte var69 = 7;
            var67.vertex(0 - var69, 128 + var69, 0.0, 0.0, 1.0);
            var67.vertex(128 + var69, 128 + var69, 0.0, 1.0, 1.0);
            var67.vertex(128 + var69, 0 - var69, 0.0, 1.0, 0.0);
            var67.vertex(0 - var69, 0 - var69, 0.0, 0.0, 0.0);
            var67.end();
            MapState var21 = Items.FILLED_MAP.getMapState(var8, this.client.world);
            if (var21 != null) {
                this.client.gameRenderer.getMapRenderer().draw(var21, false);
            }

            GL11.glPopMatrix();
        } else if (var8 != null) {
            GL11.glPushMatrix();
            float var22 = 0.8F;
            if (var3.getItemUseTicks() > 0) {
                UseAction var26 = var8.getUseAction();
                if (var26 == UseAction.EAT || var26 == UseAction.DRINK) {
                    float var34 = var3.getItemUseTicks() - var1 + 1.0F;
                    float var42 = 1.0F - var34 / var8.getMaxUseTime();
                    float var16 = 1.0F - var42;
                    var16 = var16 * var16 * var16;
                    var16 = var16 * var16 * var16;
                    var16 = var16 * var16 * var16;
                    float var17 = 1.0F - var16;
                    GL11.glTranslatef(0.0F, MathHelper.abs(MathHelper.cos(var34 / 4.0F * (float) Math.PI) * 0.1F) * (var42 > 0.2 ? 1 : 0), 0.0F);
                    GL11.glTranslatef(var17 * 0.6F, -var17 * 0.5F, 0.0F);
                    GL11.glRotatef(var17 * 90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(var17 * 10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(var17 * 30.0F, 0.0F, 0.0F, 1.0F);
                }
            } else {
                float var25 = var3.getHandSwingProgress(var1);
                float var33 = MathHelper.sin(var25 * (float) Math.PI);
                float var41 = MathHelper.sin(MathHelper.sqrt(var25) * (float) Math.PI);
                GL11.glTranslatef(-var41 * 0.4F, MathHelper.sin(MathHelper.sqrt(var25) * (float) Math.PI * 2.0F) * 0.2F, -var33 * 0.2F);
            }

            GL11.glTranslatef(0.7F * var22, -0.65F * var22 - (1.0F - var2) * 0.6F, -0.9F * var22);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            float var27 = var3.getHandSwingProgress(var1);
            float var35 = MathHelper.sin(var27 * var27 * (float) Math.PI);
            float var43 = MathHelper.sin(MathHelper.sqrt(var27) * (float) Math.PI);
            GL11.glRotatef(-var35 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var43 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var43 * 80.0F, 1.0F, 0.0F, 0.0F);
            float var52 = 0.4F;
            GL11.glScalef(var52, var52, var52);
            if (var3.getItemUseTicks() > 0) {
                UseAction var56 = var8.getUseAction();
                if (var56 == UseAction.BLOCK) {
                    GL11.glTranslatef(-0.5F, 0.2F, 0.0F);
                    GL11.glRotatef(30.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
                } else if (var56 == UseAction.BOW) {
                    GL11.glRotatef(-18.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(-12.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-8.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glTranslatef(-0.9F, 0.2F, 0.0F);
                    float var18 = var8.getMaxUseTime() - (var3.getItemUseTicks() - var1 + 1.0F);
                    float var19 = var18 / 20.0F;
                    var19 = (var19 * var19 + var19 * 2.0F) / 3.0F;
                    if (var19 > 1.0F) {
                        var19 = 1.0F;
                    }

                    if (var19 > 0.1F) {
                        GL11.glTranslatef(0.0F, MathHelper.sin((var18 - 0.1F) * 1.3F) * 0.01F * (var19 - 0.1F), 0.0F);
                    }

                    GL11.glTranslatef(0.0F, 0.0F, var19 * 0.1F);
                    GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glTranslatef(0.0F, 0.5F, 0.0F);
                    float var20 = 1.0F + var19 * 0.2F;
                    GL11.glScalef(1.0F, 1.0F, var20);
                    GL11.glTranslatef(0.0F, -0.5F, 0.0F);
                    GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
                }
            }

            if (var8.getItem().shouldRotate()) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var8.getItem().method_3397()) {
                this.method_5731(var3, var8, 0);
                int var57 = var8.getItem().getDisplayColor(var8, 1);
                float var61 = (var57 >> 16 & 0xFF) / 255.0F;
                float var66 = (var57 >> 8 & 0xFF) / 255.0F;
                float var68 = (var57 & 0xFF) / 255.0F;
                GL11.glColor4f(1.0F * var61, 1.0F * var66, 1.0F * var68, 1.0F);
                this.method_5731(var3, var8, 1);
            } else {
                this.method_5731(var3, var8, 0);
            }

            GL11.glPopMatrix();
        } else if (!var3.isInvisible()) {
            GL11.glPushMatrix();
            float var23 = 0.8F;
            float var28 = var3.getHandSwingProgress(var1);
            float var36 = MathHelper.sin(var28 * (float) Math.PI);
            float var44 = MathHelper.sin(MathHelper.sqrt(var28) * (float) Math.PI);
            GL11.glTranslatef(-var44 * 0.3F, MathHelper.sin(MathHelper.sqrt(var28) * (float) Math.PI * 2.0F) * 0.4F, -var36 * 0.4F);
            GL11.glTranslatef(0.8F * var23, -0.75F * var23 - (1.0F - var2) * 0.6F, -0.9F * var23);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            var28 = var3.getHandSwingProgress(var1);
            var36 = MathHelper.sin(var28 * var28 * (float) Math.PI);
            var44 = MathHelper.sin(MathHelper.sqrt(var28) * (float) Math.PI);
            GL11.glRotatef(var44 * 70.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var36 * 20.0F, 0.0F, 0.0F, 1.0F);
            this.client.getTextureManager().bindTexture(var3.getCapeId());
            GL11.glTranslatef(-1.0F, 3.6F, 3.5F);
            GL11.glRotatef(120.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(200.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(1.0F, 1.0F, 1.0F);
            GL11.glTranslatef(5.6F, 0.0F, 0.0F);
            EntityRenderer var53 = EntityRenderDispatcher.INSTANCE.getRenderer(this.client.field_3805);
            PlayerEntityRenderer var58 = (PlayerEntityRenderer)var53;
            float var62 = 1.0F;
            GL11.glScalef(var62, var62, var62);
            var58.method_4339(this.client.field_3805);
            GL11.glPopMatrix();
        }

        if (var8 != null && var8.getItem() instanceof WoolItem) {
            GL11.glDisable(3042);
        }

        GL11.glDisable(32826);
        DiffuseLighting.disable();
    }

    public void renderOverlays(float var1) {
        GL11.glDisable(3008);
        if (this.client.field_3805.isOnFire()) {
            this.renderFireOverlay(var1);
        }

        if (this.client.field_3805.isInsideWall()) {
            int var2 = MathHelper.floor(this.client.field_3805.x);
            int var3 = MathHelper.floor(this.client.field_3805.y);
            int var4 = MathHelper.floor(this.client.field_3805.z);
            Block var5 = this.client.world.getBlock(var2, var3, var4);
            if (this.client.world.getBlock(var2, var3, var4).isFullCube()) {
                this.method_5135(var1, var5.getSideTexture(2));
            } else {
                for (int var6 = 0; var6 < 8; var6++) {
                    float var7 = ((var6 >> 0) % 2 - 0.5F) * this.client.field_3805.width * 0.9F;
                    float var8 = ((var6 >> 1) % 2 - 0.5F) * this.client.field_3805.height * 0.2F;
                    float var9 = ((var6 >> 2) % 2 - 0.5F) * this.client.field_3805.width * 0.9F;
                    int var10 = MathHelper.floor(var2 + var7);
                    int var11 = MathHelper.floor(var3 + var8);
                    int var12 = MathHelper.floor(var4 + var9);
                    if (this.client.world.getBlock(var10, var11, var12).isFullCube()) {
                        var5 = this.client.world.getBlock(var10, var11, var12);
                    }
                }
            }

            if (var5.getMaterial() != Material.AIR) {
                this.method_5135(var1, var5.getSideTexture(2));
            }
        }

        if (this.client.field_3805.isSubmergedIn(Material.WATER)) {
            this.renderUnderwaterOverlay(var1);
        }

        GL11.glEnable(3008);
    }

    private void method_5135(float var1, Texture var2) {
        this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        Tessellator var3 = Tessellator.INSTANCE;
        float var4 = 0.1F;
        GL11.glColor4f(var4, var4, var4, 0.5F);
        GL11.glPushMatrix();
        float var5 = -1.0F;
        float var6 = 1.0F;
        float var7 = -1.0F;
        float var8 = 1.0F;
        float var9 = -0.5F;
        float var10 = var2.getMinU();
        float var11 = var2.getMaxU();
        float var12 = var2.getMinV();
        float var13 = var2.getMaxV();
        var3.begin();
        var3.vertex(var5, var7, var9, var11, var13);
        var3.vertex(var6, var7, var9, var10, var13);
        var3.vertex(var6, var8, var9, var10, var12);
        var3.vertex(var5, var8, var9, var11, var12);
        var3.end();
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderUnderwaterOverlay(float var1) {
        this.client.getTextureManager().bindTexture(UNDERWATER_TEXTURE);
        Tessellator var2 = Tessellator.INSTANCE;
        float var3 = this.client.field_3805.getBrightnessAtEyes(var1);
        GL11.glColor4f(var3, var3, var3, 0.5F);
        GL11.glEnable(3042);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
        GL11.glPushMatrix();
        float var4 = 4.0F;
        float var5 = -1.0F;
        float var6 = 1.0F;
        float var7 = -1.0F;
        float var8 = 1.0F;
        float var9 = -0.5F;
        float var10 = -this.client.field_3805.yaw / 64.0F;
        float var11 = this.client.field_3805.pitch / 64.0F;
        var2.begin();
        var2.vertex(var5, var7, var9, var4 + var10, var4 + var11);
        var2.vertex(var6, var7, var9, 0.0F + var10, var4 + var11);
        var2.vertex(var6, var8, var9, 0.0F + var10, 0.0F + var11);
        var2.vertex(var5, var8, var9, var4 + var10, 0.0F + var11);
        var2.end();
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
    }

    private void renderFireOverlay(float var1) {
        Tessellator var2 = Tessellator.INSTANCE;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.9F);
        GL11.glEnable(3042);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
        float var3 = 1.0F;

        for (int var4 = 0; var4 < 2; var4++) {
            GL11.glPushMatrix();
            Texture var5 = Blocks.FIRE.method_4772(1);
            this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            float var6 = var5.getMinU();
            float var7 = var5.getMaxU();
            float var8 = var5.getMinV();
            float var9 = var5.getMaxV();
            float var10 = (0.0F - var3) / 2.0F;
            float var11 = var10 + var3;
            float var12 = 0.0F - var3 / 2.0F;
            float var13 = var12 + var3;
            float var14 = -0.5F;
            GL11.glTranslatef(-(var4 * 2 - 1) * 0.24F, -0.3F, 0.0F);
            GL11.glRotatef((var4 * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            var2.begin();
            var2.vertex(var10, var12, var14, var7, var9);
            var2.vertex(var11, var12, var14, var6, var9);
            var2.vertex(var11, var13, var14, var6, var8);
            var2.vertex(var10, var13, var14, var7, var8);
            var2.end();
            GL11.glPopMatrix();
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
    }

    public void updateHeldItems() {
        this.lastEquipProgress = this.equipProgress;
        ControllablePlayerEntity var1 = this.client.field_3805;
        ItemStack var2 = var1.inventory.getMainHandStack();
        boolean var3 = this.selectedSlot == var1.inventory.selectedSlot && var2 == this.mainHand;
        if (this.mainHand == null && var2 == null) {
            var3 = true;
        }

        if (var2 != null
            && this.mainHand != null
            && var2 != this.mainHand
            && var2.getItem() == this.mainHand.getItem()
            && var2.getData() == this.mainHand.getData()) {
            this.mainHand = var2;
            var3 = true;
        }

        float var4 = 0.4F;
        float var5 = var3 ? 1.0F : 0.0F;
        float var6 = var5 - this.equipProgress;
        if (var6 < -var4) {
            var6 = -var4;
        }

        if (var6 > var4) {
            var6 = var4;
        }

        this.equipProgress += var6;
        if (this.equipProgress < 0.1F) {
            this.mainHand = var2;
            this.selectedSlot = var1.inventory.selectedSlot;
        }
    }

    public void resetEquipProgress() {
        this.equipProgress = 0.0F;
    }

    public void resetEquipProgress2() {
        this.equipProgress = 0.0F;
    }
}

