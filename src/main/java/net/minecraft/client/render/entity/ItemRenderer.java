package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ColoredBlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemRenderer extends EntityRenderer {
    private static final Identifier ENCHANTMENT_GLINT_LOCATION = new Identifier("textures/misc/enchanted_item_glint.png");
    private BlockRenderer blockRenderer = new BlockRenderer();
    private Random random = new Random();
    public boolean useCustomDisplayColor = true;
    public float zOffset;
    public static boolean forceRotation;

    public ItemRenderer() {
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    public void render(ItemEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ItemStack var10 = var1.getItem();
        if (var10.getItem() != null) {
            this.bindTexture(var1);
            TextureUtil.m_23274534(false, false, 1.0F);
            this.random.setSeed(187L);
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
            if (var10.getAtlasType() == 0 && var10.getItem() instanceof BlockItem && BlockRenderer.isItem3d(Block.byItem(var10.getItem()).getRenderType())) {
                Block var22 = Block.byItem(var10.getItem());
                GL11.glRotatef(var12, 0.0F, 1.0F, 0.0F);
                if (forceRotation) {
                    GL11.glScalef(1.25F, 1.25F, 1.25F);
                    GL11.glTranslatef(0.0F, 0.05F, 0.0F);
                    GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                }

                float var24 = 0.25F;
                int var26 = var22.getRenderType();
                if (var26 == 1 || var26 == 19 || var26 == 12 || var26 == 2) {
                    var24 = 0.5F;
                }

                if (var22.getRenderLayer() == BlockLayer.TRANSLUCENT) {
                    GL11.glAlphaFunc(516, 0.1F);
                    GL11.glEnable(3042);
                    GLX.blendFuncSeparate(770, 771, 1, 0);
                }

                GL11.glScalef(var24, var24, var24);

                for (int var28 = 0; var28 < var13; var28++) {
                    GL11.glPushMatrix();
                    if (var28 > 0) {
                        float var30 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F / var24;
                        float var31 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F / var24;
                        float var20 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F / var24;
                        GL11.glTranslatef(var30, var31, var20);
                    }

                    this.blockRenderer.renderAsItem(var22, var10.getMetadata(), 1.0F);
                    GL11.glPopMatrix();
                }

                if (var22.getRenderLayer() == BlockLayer.TRANSLUCENT) {
                    GL11.glDisable(3042);
                }
            } else if (var10.getAtlasType() == 1 && var10.getItem().isLayered()) {
                if (forceRotation) {
                    GL11.glScalef(0.5128205F, 0.5128205F, 0.5128205F);
                    GL11.glTranslatef(0.0F, -0.05F, 0.0F);
                } else {
                    GL11.glScalef(0.5F, 0.5F, 0.5F);
                }

                for (int var21 = 0; var21 <= 1; var21++) {
                    this.random.setSeed(187L);
                    Sprite var23 = var10.getItem().getSprite(var10.getMetadata(), var21);
                    if (this.useCustomDisplayColor) {
                        int var25 = var10.getItem().getDisplayColor(var10, var21);
                        float var27 = (var25 >> 16 & 0xFF) / 255.0F;
                        float var29 = (var25 >> 8 & 0xFF) / 255.0F;
                        float var19 = (var25 & 0xFF) / 255.0F;
                        GL11.glColor4f(var27, var29, var19, 1.0F);
                        this.render(var1, var23, var13, var9, var27, var29, var19);
                    } else {
                        this.render(var1, var23, var13, var9, 1.0F, 1.0F, 1.0F);
                    }
                }
            } else {
                if (var10 != null && var10.getItem() instanceof ColoredBlockItem) {
                    GL11.glAlphaFunc(516, 0.1F);
                    GL11.glEnable(3042);
                    GLX.blendFuncSeparate(770, 771, 1, 0);
                }

                if (forceRotation) {
                    GL11.glScalef(0.5128205F, 0.5128205F, 0.5128205F);
                    GL11.glTranslatef(0.0F, -0.05F, 0.0F);
                } else {
                    GL11.glScalef(0.5F, 0.5F, 0.5F);
                }

                Sprite var14 = var10.getSprite();
                if (this.useCustomDisplayColor) {
                    int var15 = var10.getItem().getDisplayColor(var10, 0);
                    float var16 = (var15 >> 16 & 0xFF) / 255.0F;
                    float var17 = (var15 >> 8 & 0xFF) / 255.0F;
                    float var18 = (var15 & 0xFF) / 255.0F;
                    this.render(var1, var14, var13, var9, var16, var17, var18);
                } else {
                    this.render(var1, var14, var13, var9, 1.0F, 1.0F, 1.0F);
                }

                if (var10 != null && var10.getItem() instanceof ColoredBlockItem) {
                    GL11.glDisable(3042);
                }
            }

            GL11.glDisable(32826);
            GL11.glPopMatrix();
            this.bindTexture(var1);
            TextureUtil.resetTextureFilter();
        }
    }

    protected Identifier getTextureLocation(ItemEntity var1) {
        return this.dispatcher.textureManager.getAtlas(var1.getItem().getAtlasType());
    }

    private void render(ItemEntity var1, Sprite var2, int var3, float var4, float var5, float var6, float var7) {
        Tesselator var8 = Tesselator.INSTANCE;
        if (var2 == null) {
            TextureManager var9 = Minecraft.getInstance().getTextureManager();
            Identifier var10 = var9.getAtlas(var1.getItem().getAtlasType());
            var2 = ((TextureAtlas)var9.get(var10)).getSprite("missingno");
        }

        float var25 = var2.getUMin();
        float var26 = var2.getUMax();
        float var11 = var2.getVMin();
        float var12 = var2.getVMax();
        float var13 = 1.0F;
        float var14 = 0.5F;
        float var15 = 0.25F;
        if (this.dispatcher.options.fancyGraphics) {
            GL11.glPushMatrix();
            if (forceRotation) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GL11.glRotatef(((var1.age + var4) / 20.0F + var1.bobOffset) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            float var16 = 0.0625F;
            float var17 = 0.021875F;
            ItemStack var18 = var1.getItem();
            int var19 = var18.size;
            byte var24;
            if (var19 < 2) {
                var24 = 1;
            } else if (var19 < 16) {
                var24 = 2;
            } else if (var19 < 32) {
                var24 = 3;
            } else {
                var24 = 4;
            }

            GL11.glTranslatef(-var14, -var15, -((var16 + var17) * var24 / 2.0F));

            for (int var20 = 0; var20 < var24; var20++) {
                GL11.glTranslatef(0.0F, 0.0F, var16 + var17);
                if (var18.getAtlasType() == 0) {
                    this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
                } else {
                    this.bindTexture(TextureAtlas.ITEMS_LOCATION);
                }

                GL11.glColor4f(var5, var6, var7, 1.0F);
                ItemInHandRenderer.draw(var8, var26, var11, var25, var12, var2.getWidth(), var2.getHeight(), var16);
                if (var18.hasEnchantmentGlint()) {
                    GL11.glDepthFunc(514);
                    GL11.glDisable(2896);
                    this.dispatcher.textureManager.bind(ENCHANTMENT_GLINT_LOCATION);
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(768, 1);
                    float var21 = 0.76F;
                    GL11.glColor4f(0.5F * var21, 0.25F * var21, 0.8F * var21, 1.0F);
                    GL11.glMatrixMode(5890);
                    GL11.glPushMatrix();
                    float var22 = 0.125F;
                    GL11.glScalef(var22, var22, var22);
                    float var23 = (float)(Minecraft.getTime() % 3000L) / 3000.0F * 8.0F;
                    GL11.glTranslatef(var23, 0.0F, 0.0F);
                    GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                    ItemInHandRenderer.draw(var8, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var16);
                    GL11.glPopMatrix();
                    GL11.glPushMatrix();
                    GL11.glScalef(var22, var22, var22);
                    var23 = (float)(Minecraft.getTime() % 4873L) / 4873.0F * 8.0F;
                    GL11.glTranslatef(-var23, 0.0F, 0.0F);
                    GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                    ItemInHandRenderer.draw(var8, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var16);
                    GL11.glPopMatrix();
                    GL11.glMatrixMode(5888);
                    GL11.glDisable(3042);
                    GL11.glEnable(2896);
                    GL11.glDepthFunc(515);
                }
            }

            GL11.glPopMatrix();
        } else {
            for (int var27 = 0; var27 < var3; var27++) {
                GL11.glPushMatrix();
                if (var27 > 0) {
                    float var28 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    float var29 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    float var30 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    GL11.glTranslatef(var28, var29, var30);
                }

                if (!forceRotation) {
                    GL11.glRotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
                }

                GL11.glColor4f(var5, var6, var7, 1.0F);
                var8.begin();
                var8.normal(0.0F, 1.0F, 0.0F);
                var8.vertex(0.0F - var14, 0.0F - var15, 0.0, var25, var12);
                var8.vertex(var13 - var14, 0.0F - var15, 0.0, var26, var12);
                var8.vertex(var13 - var14, 1.0F - var15, 0.0, var26, var11);
                var8.vertex(0.0F - var14, 1.0F - var15, 0.0, var25, var11);
                var8.end();
                GL11.glPopMatrix();
            }
        }
    }

    public void renderGuiItem(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5) {
        int var6 = var3.getMetadata();
        Sprite var7 = var3.getSprite();
        if (var3.getAtlasType() == 0 && BlockRenderer.isItem3d(Block.byItem(var3.getItem()).getRenderType())) {
            var2.bind(TextureAtlas.BLOCKS_LOCATION);
            Block var16 = Block.byItem(var3.getItem());
            GL11.glEnable(3008);
            if (var16.getRenderLayer() == BlockLayer.TRANSLUCENT) {
                GL11.glAlphaFunc(516, 0.1F);
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
            } else {
                GL11.glAlphaFunc(516, 0.5F);
                GL11.glDisable(3042);
            }

            GL11.glPushMatrix();
            GL11.glTranslatef(var4 - 2, var5 + 3, -3.0F + this.zOffset);
            GL11.glScalef(10.0F, 10.0F, 10.0F);
            GL11.glTranslatef(1.0F, 0.5F, 1.0F);
            GL11.glScalef(1.0F, 1.0F, -1.0F);
            GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            int var18 = var3.getItem().getDisplayColor(var3, 0);
            float var20 = (var18 >> 16 & 0xFF) / 255.0F;
            float var22 = (var18 >> 8 & 0xFF) / 255.0F;
            float var24 = (var18 & 0xFF) / 255.0F;
            if (this.useCustomDisplayColor) {
                GL11.glColor4f(var20, var22, var24, 1.0F);
            }

            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            this.blockRenderer.updateColor = this.useCustomDisplayColor;
            this.blockRenderer.renderAsItem(var16, var6, 1.0F);
            this.blockRenderer.updateColor = true;
            if (var16.getRenderLayer() != BlockLayer.TRANSLUCENT) {
                GL11.glAlphaFunc(516, 0.1F);
            }

            GL11.glPopMatrix();
        } else if (var3.getItem().isLayered()) {
            GL11.glDisable(2896);
            GL11.glEnable(3008);
            var2.bind(TextureAtlas.ITEMS_LOCATION);
            GL11.glDisable(3008);
            GL11.glDisable(3553);
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(0, 0, 0, 0);
            GL11.glColorMask(false, false, false, true);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            Tesselator var8 = Tesselator.INSTANCE;
            var8.begin();
            var8.color(-1);
            var8.vertex(var4 - 2, var5 + 18, this.zOffset);
            var8.vertex(var4 + 18, var5 + 18, this.zOffset);
            var8.vertex(var4 + 18, var5 - 2, this.zOffset);
            var8.vertex(var4 - 2, var5 - 2, this.zOffset);
            var8.end();
            GL11.glColorMask(true, true, true, true);
            GL11.glEnable(3553);
            GL11.glEnable(3008);
            GLX.blendFuncSeparate(770, 771, 1, 0);

            for (int var9 = 0; var9 <= 1; var9++) {
                Sprite var10 = var3.getItem().getSprite(var6, var9);
                int var11 = var3.getItem().getDisplayColor(var3, var9);
                float var12 = (var11 >> 16 & 0xFF) / 255.0F;
                float var13 = (var11 >> 8 & 0xFF) / 255.0F;
                float var14 = (var11 & 0xFF) / 255.0F;
                if (this.useCustomDisplayColor) {
                    GL11.glColor4f(var12, var13, var14, 1.0F);
                }

                this.drawTexture(var4, var5, var10, 16, 16);
            }

            GL11.glEnable(2896);
        } else {
            GL11.glDisable(2896);
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 1, 0);
            Identifier var15 = var2.getAtlas(var3.getAtlasType());
            var2.bind(var15);
            if (var7 == null) {
                var7 = ((TextureAtlas)Minecraft.getInstance().getTextureManager().get(var15)).getSprite("missingno");
            }

            int var17 = var3.getItem().getDisplayColor(var3, 0);
            float var19 = (var17 >> 16 & 0xFF) / 255.0F;
            float var21 = (var17 >> 8 & 0xFF) / 255.0F;
            float var23 = (var17 & 0xFF) / 255.0F;
            if (this.useCustomDisplayColor) {
                GL11.glColor4f(var19, var21, var23, 1.0F);
            }

            this.drawTexture(var4, var5, var7, 16, 16);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
        }

        GL11.glEnable(2884);
    }

    public void renderGuiItemWithEnchantmentGlint(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5) {
        if (var3 != null) {
            this.zOffset += 50.0F;

            try {
                this.renderGuiItem(var1, var2, var3, var4, var5);
            } catch (Throwable var9) {
                CrashReport var7 = CrashReport.of(var9, "Rendering item");
                CrashReportCategory var8 = var7.addCategory("Item being rendered");
                var8.add("Item Type", new ItemRenderer__50987182(this, var3));
                var8.add("Item Aux", new ItemRenderer__82877416(this, var3));
                var8.add("Item NBT", new ItemRenderer__62744077(this, var3));
                var8.add("Item Foil", new ItemRenderer__92594467(this, var3));
                throw new CrashException(var7);
            }

            if (var3.hasEnchantmentGlint()) {
                GL11.glDepthFunc(514);
                GL11.glDisable(2896);
                GL11.glDepthMask(false);
                var2.bind(ENCHANTMENT_GLINT_LOCATION);
                GL11.glEnable(3008);
                GL11.glEnable(3042);
                GL11.glColor4f(0.5F, 0.25F, 0.8F, 1.0F);
                this.renderEnchantmentGlint(var4 * 431278612 + var5 * 32178161, var4 - 2, var5 - 2, 20, 20);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                GL11.glDepthMask(true);
                GL11.glEnable(2896);
                GL11.glDepthFunc(515);
            }

            this.zOffset -= 50.0F;
        }
    }

    private void renderEnchantmentGlint(int var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 2; var6++) {
            GLX.blendFuncSeparate(772, 1, 0, 0);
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
        this.renderGuiItemDecoration(var1, var2, var3, var4, var5, null);
    }

    public void renderGuiItemDecoration(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5, String var6) {
        if (var3 != null) {
            if (var3.size > 1 || var6 != null) {
                String var7 = var6 == null ? String.valueOf(var3.size) : var6;
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                GL11.glDisable(3042);
                var1.drawWithShadow(var7, var4 + 19 - 2 - var1.getWidth(var7), var5 + 6 + 3, 16777215);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
            }

            if (var3.isDamaged()) {
                int var12 = (int)Math.round(13.0 - var3.getDamage() * 13.0 / var3.getMaxDamage());
                int var8 = (int)Math.round(255.0 - var3.getDamage() * 255.0 / var3.getMaxDamage());
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                GL11.glDisable(3553);
                GL11.glDisable(3008);
                GL11.glDisable(3042);
                Tesselator var9 = Tesselator.INSTANCE;
                int var10 = 255 - var8 << 16 | var8 << 8;
                int var11 = (255 - var8) / 4 << 16 | 16128;
                this.fillRect(var9, var4 + 2, var5 + 13, 13, 2, 0);
                this.fillRect(var9, var4 + 2, var5 + 13, 12, 1, var11);
                this.fillRect(var9, var4 + 2, var5 + 13, var12, 1, var10);
                GL11.glEnable(3042);
                GL11.glEnable(3008);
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

    public void drawTexture(int var1, int var2, Sprite var3, int var4, int var5) {
        Tesselator var6 = Tesselator.INSTANCE;
        var6.begin();
        var6.vertex(var1 + 0, var2 + var5, this.zOffset, var3.getUMin(), var3.getVMax());
        var6.vertex(var1 + var4, var2 + var5, this.zOffset, var3.getUMax(), var3.getVMax());
        var6.vertex(var1 + var4, var2 + 0, this.zOffset, var3.getUMax(), var3.getVMin());
        var6.vertex(var1 + 0, var2 + 0, this.zOffset, var3.getUMin(), var3.getVMin());
        var6.end();
    }
}

