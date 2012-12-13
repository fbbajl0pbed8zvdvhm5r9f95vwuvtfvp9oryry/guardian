package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemRenderer extends EntityRenderer {
    private BlockRenderer blockRenderer = new BlockRenderer();
    private Random random = new Random();
    public boolean useCustomDisplayColor = true;
    public float zOffset = 0.0F;
    public static boolean forceRotation = false;

    public ItemRenderer() {
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    public void render(ItemEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.random.setSeed(187L);
        ItemStack var10 = var1.getItem();
        if (var10.getItem() != null) {
            GL11.glPushMatrix();
            float var11 = MathHelper.sin((var1.age + var9) / 10.0F + var1.bobOffset) * 0.1F + 0.1F;
            float var12 = ((var1.age + var9) / 20.0F + var1.bobOffset) * (180.0F / (float)Math.PI);
            byte var13 = 1;
            if (var1.getItem().size > 1) {
                var13 = 2;
            }

            if (var1.getItem().size > 5) {
                var13 = 3;
            }

            if (var1.getItem().size > 20) {
                var13 = 4;
            }

            if (var1.getItem().size > 40) {
                var13 = 5;
            }

            GL11.glTranslatef((float)var2, (float)var4 + var11, (float)var6);
            GL11.glEnable(32826);
            Block var14 = Block.BY_ID[var10.id];
            if (var14 != null && BlockRenderer.isItem3d(var14.getRenderType())) {
                GL11.glRotatef(var12, 0.0F, 1.0F, 0.0F);
                if (forceRotation) {
                    GL11.glScalef(1.25F, 1.25F, 1.25F);
                    GL11.glTranslatef(0.0F, 0.05F, 0.0F);
                    GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                }

                this.bindTexture("/terrain.png");
                float var23 = 0.25F;
                int var25 = var14.getRenderType();
                if (var25 == 1 || var25 == 19 || var25 == 12 || var25 == 2) {
                    var23 = 0.5F;
                }

                GL11.glScalef(var23, var23, var23);

                for (int var27 = 0; var27 < var13; var27++) {
                    GL11.glPushMatrix();
                    if (var27 > 0) {
                        float var29 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F / var23;
                        float var32 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F / var23;
                        float var34 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F / var23;
                        GL11.glTranslatef(var29, var32, var34);
                    }

                    float var30 = 1.0F;
                    this.blockRenderer.renderAsItem(var14, var10.getMetadata(), var30);
                    GL11.glPopMatrix();
                }
            } else if (var10.getItem().isLayered()) {
                if (forceRotation) {
                    GL11.glScalef(0.5128205F, 0.5128205F, 0.5128205F);
                    GL11.glTranslatef(0.0F, -0.05F, 0.0F);
                } else {
                    GL11.glScalef(0.5F, 0.5F, 0.5F);
                }

                this.bindTexture("/gui/items.png");

                for (int var15 = 0; var15 <= 1; var15++) {
                    this.random.setSeed(187L);
                    int var16 = var10.getItem().getSprite(var10.getMetadata(), var15);
                    float var17 = 1.0F;
                    if (this.useCustomDisplayColor) {
                        int var18 = Item.BY_ID[var10.id].getDisplayColor(var10, var15);
                        float var19 = (var18 >> 16 & 0xFF) / 255.0F;
                        float var20 = (var18 >> 8 & 0xFF) / 255.0F;
                        float var21 = (var18 & 0xFF) / 255.0F;
                        GL11.glColor4f(var19 * var17, var20 * var17, var21 * var17, 1.0F);
                    }

                    this.render(var1, var16, var13, var9);
                }
            } else {
                if (forceRotation) {
                    GL11.glScalef(0.5128205F, 0.5128205F, 0.5128205F);
                    GL11.glTranslatef(0.0F, -0.05F, 0.0F);
                } else {
                    GL11.glScalef(0.5F, 0.5F, 0.5F);
                }

                int var22 = var10.getSprite();
                if (var14 != null) {
                    this.bindTexture("/terrain.png");
                } else {
                    this.bindTexture("/gui/items.png");
                }

                if (this.useCustomDisplayColor) {
                    int var24 = Item.BY_ID[var10.id].getDisplayColor(var10, 0);
                    float var26 = (var24 >> 16 & 0xFF) / 255.0F;
                    float var28 = (var24 >> 8 & 0xFF) / 255.0F;
                    float var31 = (var24 & 0xFF) / 255.0F;
                    float var33 = 1.0F;
                    GL11.glColor4f(var26 * var33, var28 * var33, var31 * var33, 1.0F);
                }

                this.render(var1, var22, var13, var9);
            }

            GL11.glDisable(32826);
            GL11.glPopMatrix();
        }
    }

    private void render(ItemEntity var1, int var2, int var3, float var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        float var6 = (var2 % 16 * 16 + 0) / 256.0F;
        float var7 = (var2 % 16 * 16 + 16) / 256.0F;
        float var8 = (var2 / 16 * 16 + 0) / 256.0F;
        float var9 = (var2 / 16 * 16 + 16) / 256.0F;
        float var10 = 1.0F;
        float var11 = 0.5F;
        float var12 = 0.25F;
        if (this.dispatcher.options.fancyGraphics) {
            GL11.glPushMatrix();
            if (forceRotation) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GL11.glRotatef(((var1.age + var4) / 20.0F + var1.bobOffset) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            float var13 = 0.0625F;
            float var14 = 0.021875F;
            ItemStack var15 = var1.getItem();
            int var16 = var15.size;
            byte var21;
            if (var16 < 2) {
                var21 = 1;
            } else if (var16 < 16) {
                var21 = 2;
            } else if (var16 < 32) {
                var21 = 3;
            } else {
                var21 = 4;
            }

            GL11.glTranslatef(-var11, -var12, -((var13 + var14) * var21 / 2.0F));

            for (int var17 = 0; var17 < var21; var17++) {
                GL11.glTranslatef(0.0F, 0.0F, var13 + var14);
                if (Block.BY_ID[var15.id] != null) {
                    this.bindTexture("/terrain.png");
                } else {
                    this.bindTexture("/gui/items.png");
                }

                ItemInHandRenderer.draw(var5, var7, var8, var6, var9, var13);
                if (var15 != null && var15.hasEnchantmentGlint()) {
                    GL11.glDepthFunc(514);
                    GL11.glDisable(2896);
                    this.dispatcher.textureManager.bind(this.dispatcher.textureManager.load("%blur%/misc/glint.png"));
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(768, 1);
                    float var18 = 0.76F;
                    GL11.glColor4f(0.5F * var18, 0.25F * var18, 0.8F * var18, 1.0F);
                    GL11.glMatrixMode(5890);
                    GL11.glPushMatrix();
                    float var19 = 0.125F;
                    GL11.glScalef(var19, var19, var19);
                    float var20 = (float)(Minecraft.getTime() % 3000L) / 3000.0F * 8.0F;
                    GL11.glTranslatef(var20, 0.0F, 0.0F);
                    GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                    ItemInHandRenderer.draw(var5, 0.0F, 0.0F, 1.0F, 1.0F, 0.0625F);
                    GL11.glPopMatrix();
                    GL11.glPushMatrix();
                    GL11.glScalef(var19, var19, var19);
                    var20 = (float)(Minecraft.getTime() % 4873L) / 4873.0F * 8.0F;
                    GL11.glTranslatef(-var20, 0.0F, 0.0F);
                    GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                    ItemInHandRenderer.draw(var5, 0.0F, 0.0F, 1.0F, 1.0F, 0.0625F);
                    GL11.glPopMatrix();
                    GL11.glMatrixMode(5888);
                    GL11.glDisable(3042);
                    GL11.glEnable(2896);
                    GL11.glDepthFunc(515);
                }
            }

            GL11.glPopMatrix();
        } else {
            for (int var22 = 0; var22 < var3; var22++) {
                GL11.glPushMatrix();
                if (var22 > 0) {
                    float var23 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    float var24 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    float var25 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    GL11.glTranslatef(var23, var24, var25);
                }

                if (!forceRotation) {
                    GL11.glRotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
                }

                var5.begin();
                var5.normal(0.0F, 1.0F, 0.0F);
                var5.vertex(0.0F - var11, 0.0F - var12, 0.0, var6, var9);
                var5.vertex(var10 - var11, 0.0F - var12, 0.0, var7, var9);
                var5.vertex(var10 - var11, 1.0F - var12, 0.0, var7, var8);
                var5.vertex(0.0F - var11, 1.0F - var12, 0.0, var6, var8);
                var5.end();
                GL11.glPopMatrix();
            }
        }
    }

    public void renderGuiItem(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5) {
        int var6 = var3.id;
        int var7 = var3.getMetadata();
        int var8 = var3.getSprite();
        if (var6 < 256 && BlockRenderer.isItem3d(Block.BY_ID[var6].getRenderType())) {
            var2.bind(var2.load("/terrain.png"));
            Block var16 = Block.BY_ID[var6];
            GL11.glPushMatrix();
            GL11.glTranslatef(var4 - 2, var5 + 3, -3.0F + this.zOffset);
            GL11.glScalef(10.0F, 10.0F, 10.0F);
            GL11.glTranslatef(1.0F, 0.5F, 1.0F);
            GL11.glScalef(1.0F, 1.0F, -1.0F);
            GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            int var18 = Item.BY_ID[var6].getDisplayColor(var3, 0);
            float var20 = (var18 >> 16 & 0xFF) / 255.0F;
            float var22 = (var18 >> 8 & 0xFF) / 255.0F;
            float var23 = (var18 & 0xFF) / 255.0F;
            if (this.useCustomDisplayColor) {
                GL11.glColor4f(var20, var22, var23, 1.0F);
            }

            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            this.blockRenderer.updateColor = this.useCustomDisplayColor;
            this.blockRenderer.renderAsItem(var16, var7, 1.0F);
            this.blockRenderer.updateColor = true;
            GL11.glPopMatrix();
        } else if (Item.BY_ID[var6].isLayered()) {
            GL11.glDisable(2896);
            var2.bind(var2.load("/gui/items.png"));

            for (int var9 = 0; var9 <= 1; var9++) {
                int var10 = Item.BY_ID[var6].getSprite(var7, var9);
                int var11 = Item.BY_ID[var6].getDisplayColor(var3, var9);
                float var12 = (var11 >> 16 & 0xFF) / 255.0F;
                float var13 = (var11 >> 8 & 0xFF) / 255.0F;
                float var14 = (var11 & 0xFF) / 255.0F;
                if (this.useCustomDisplayColor) {
                    GL11.glColor4f(var12, var13, var14, 1.0F);
                }

                this.drawTexture(var4, var5, var10 % 16 * 16, var10 / 16 * 16, 16, 16);
            }

            GL11.glEnable(2896);
        } else if (var8 >= 0) {
            GL11.glDisable(2896);
            if (var6 < 256) {
                var2.bind(var2.load("/terrain.png"));
            } else {
                var2.bind(var2.load("/gui/items.png"));
            }

            int var15 = Item.BY_ID[var6].getDisplayColor(var3, 0);
            float var17 = (var15 >> 16 & 0xFF) / 255.0F;
            float var19 = (var15 >> 8 & 0xFF) / 255.0F;
            float var21 = (var15 & 0xFF) / 255.0F;
            if (this.useCustomDisplayColor) {
                GL11.glColor4f(var17, var19, var21, 1.0F);
            }

            this.drawTexture(var4, var5, var8 % 16 * 16, var8 / 16 * 16, 16, 16);
            GL11.glEnable(2896);
        }

        GL11.glEnable(2884);
    }

    public void renderGuiItemWithEnchantmentGlint(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5) {
        if (var3 != null) {
            this.renderGuiItem(var1, var2, var3, var4, var5);
            if (var3 != null && var3.hasEnchantmentGlint()) {
                GL11.glDepthFunc(516);
                GL11.glDisable(2896);
                GL11.glDepthMask(false);
                var2.bind(var2.load("%blur%/misc/glint.png"));
                this.zOffset -= 50.0F;
                GL11.glEnable(3042);
                GL11.glBlendFunc(774, 774);
                GL11.glColor4f(0.5F, 0.25F, 0.8F, 1.0F);
                this.renderEnchantmentGlint(var4 * 431278612 + var5 * 32178161, var4 - 2, var5 - 2, 20, 20);
                GL11.glDisable(3042);
                GL11.glDepthMask(true);
                this.zOffset += 50.0F;
                GL11.glEnable(2896);
                GL11.glDepthFunc(515);
            }
        }
    }

    private void renderEnchantmentGlint(int var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 2; var6++) {
            if (var6 == 0) {
                GL11.glBlendFunc(768, 1);
            }

            if (var6 == 1) {
                GL11.glBlendFunc(768, 1);
            }

            float var7 = 0.00390625F;
            float var8 = 0.00390625F;
            float var9 = (float)(Minecraft.getTime() % (3000 + var6 * 1873)) / (3000.0F + var6 * 1873) * 256.0F;
            float var10 = 0.0F;
            Tesselator var11 = Tesselator.INSTANCE;
            float var12 = 4.0F;
            if (var6 == 1) {
                var12 = -1.0F;
            }

            var11.begin();
            var11.vertex(var2 + 0, var3 + var5, this.zOffset, (var9 + var5 * var12) * var7, (var10 + var5) * var8);
            var11.vertex(var2 + var4, var3 + var5, this.zOffset, (var9 + var4 + var5 * var12) * var7, (var10 + var5) * var8);
            var11.vertex(var2 + var4, var3 + 0, this.zOffset, (var9 + var4) * var7, (var10 + 0.0F) * var8);
            var11.vertex(var2 + 0, var3 + 0, this.zOffset, (var9 + 0.0F) * var7, (var10 + 0.0F) * var8);
            var11.end();
        }
    }

    public void renderGuiItemDecoration(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5) {
        if (var3 != null) {
            if (var3.size > 1) {
                String var6 = "" + var3.size;
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                var1.drawWithShadow(var6, var4 + 19 - 2 - var1.getWidth(var6), var5 + 6 + 3, 16777215);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
            }

            if (var3.isDamaged()) {
                int var11 = (int)Math.round(13.0 - var3.getDamage() * 13.0 / var3.getMaxDamage());
                int var7 = (int)Math.round(255.0 - var3.getDamage() * 255.0 / var3.getMaxDamage());
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                GL11.glDisable(3553);
                Tesselator var8 = Tesselator.INSTANCE;
                int var9 = 255 - var7 << 16 | var7 << 8;
                int var10 = (255 - var7) / 4 << 16 | 16128;
                this.fillRect(var8, var4 + 2, var5 + 13, 13, 2, 0);
                this.fillRect(var8, var4 + 2, var5 + 13, 12, 1, var10);
                this.fillRect(var8, var4 + 2, var5 + 13, var11, 1, var9);
                GL11.glEnable(3553);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    private void fillRect(Tesselator var1, int var2, int var3, int var4, int var5, int var6) {
        var1.begin();
        var1.color(var6);
        var1.vertex(var2 + 0, var3 + 0, 0.0);
        var1.vertex(var2 + 0, var3 + var5, 0.0);
        var1.vertex(var2 + var4, var3 + var5, 0.0);
        var1.vertex(var2 + var4, var3 + 0, 0.0);
        var1.end();
    }

    public void drawTexture(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        Tesselator var9 = Tesselator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + var6, this.zOffset, (var3 + 0) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + var6, this.zOffset, (var3 + var5) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + 0, this.zOffset, (var3 + var5) * var7, (var4 + 0) * var8);
        var9.vertex(var1 + 0, var2 + 0, this.zOffset, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.end();
    }
}

