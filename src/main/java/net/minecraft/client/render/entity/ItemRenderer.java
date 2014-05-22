package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemRenderer extends EntityRenderer {
    private static final Identifier ENCHANTMENT_GLINT_LOCATION = new Identifier("textures/misc/enchanted_item_glint.png");
    private Random random = new Random();
    public boolean useCustomDisplayColor = true;
    public float zOffset;
    public static boolean forceRotation;

    public ItemRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    public void render(ItemEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ItemStack var10 = var1.getItem();
        Item var11 = var10.getItem();
        if (var11 != null) {
            this.bindTexture(var1);
            TextureUtil.m_23274534(false, false, 1.0F);
            this.random.setSeed(187L);
            GL11.glPushMatrix();
            float var12 = MathHelper.sin((var1.getAge() + var9) / 10.0F + var1.bobOffset) * 0.1F + 0.1F;
            float var13 = ((var1.getAge() + var9) / 20.0F + var1.bobOffset) * (180.0F / (float)Math.PI);
            byte var14 = 1;
            if (!forceRotation) {
                if (var10.size > 40) {
                    var14 = 5;
                } else if (var10.size > 20) {
                    var14 = 4;
                } else if (var10.size > 5) {
                    var14 = 3;
                } else if (var10.size > 1) {
                    var14 = 2;
                }

                float var15 = 0.125F;
                GL11.glTranslatef((float)var2, (float)var4 + var12 + 0.125F, (float)var6);
            }

            GL11.glEnable(32826);
            Block var26 = Block.byItem(var11);
            boolean var16 = var26.getRenderLayer() == BlockLayer.TRANSLUCENT;
            if (var16) {
                GL11.glAlphaFunc(516, 0.1F);
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
            }

            BlockRenderDispatcher var17 = Minecraft.getInstance().getBlockRenderDispatcher();
            if (var10.getAtlasType() == 0 && var11 instanceof BlockItem && var17.isItem3d(var26, var10.getMetadata())) {
                if (forceRotation) {
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                } else {
                    GL11.glRotatef(var13, 0.0F, 1.0F, 0.0F);
                }

                float var27 = 0.25F;
                GL11.glScalef(var27, var27, var27);

                for (int var28 = 0; var28 < var14; var28++) {
                    GL11.glPushMatrix();
                    if (var28 > 0) {
                        float var29 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F / var27;
                        float var30 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F / var27;
                        float var31 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F / var27;
                        GL11.glTranslatef(var29, var30, var31);
                    }

                    var17.renderAsItem(var26, var10.getMetadata(), 1.0F);
                    GL11.glPopMatrix();
                }
            } else {
                if (this.dispatcher.options.fancyGraphics) {
                    GL11.glRotatef(var13, 0.0F, 1.0F, 0.0F);
                }

                GL11.glScalef(0.5F, 0.5F, 0.5F);
                if (forceRotation) {
                    GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
                }

                int var18 = var11.isLayered() ? 1 : 0;

                for (int var19 = 0; var19 <= var18; var19++) {
                    this.random.setSeed(187L);
                    float var20 = 1.0F;
                    float var21 = 1.0F;
                    float var22 = 1.0F;
                    if (this.useCustomDisplayColor) {
                        int var23 = var11.getDisplayColor(var10, var19);
                        var20 = (var23 >> 16 & 0xFF) / 255.0F;
                        var21 = (var23 >> 8 & 0xFF) / 255.0F;
                        var22 = (var23 & 0xFF) / 255.0F;
                    }

                    Sprite var32 = var11.getSprite(var10.getMetadata(), var19);
                    if (var32 == null) {
                        TextureManager var24 = Minecraft.getInstance().getTextureManager();
                        Identifier var25 = var24.getAtlas(var1.getItem().getAtlasType());
                        var32 = ((TextureAtlas)var24.get(var25)).getSprite("missingno");
                    }

                    if (this.dispatcher.options.fancyGraphics) {
                        this.render(var32, var20, var21, var22, var1);
                    } else {
                        this.render(var32, var20, var21, var22, var14);
                    }
                }
            }

            if (var16) {
                GL11.glDisable(3042);
            }

            GL11.glDisable(32826);
            GL11.glPopMatrix();
            this.bindTexture(var1);
            TextureUtil.resetTextureFilter();
            super.render(var1, var2, var4, var6, var8, var9);
        }
    }

    protected Identifier getTextureLocation(ItemEntity var1) {
        return this.dispatcher.textureManager.getAtlas(var1.getItem().getAtlasType());
    }

    private void render(Sprite var1, float var2, float var3, float var4, int var5) {
        Tesselator var6 = Tesselator.INSTANCE;
        float var7 = forceRotation ? 0.0F : 0.5F;
        float var8 = forceRotation ? 0.0F : 0.25F;
        float var9 = var1.getUMin();
        float var10 = var1.getUMax();
        float var11 = var1.getVMin();
        float var12 = var1.getVMax();

        for (int var13 = 0; var13 < var5; var13++) {
            GL11.glPushMatrix();
            if (var13 > 0) {
                float var14 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F;
                float var15 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F;
                float var16 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F;
                GL11.glTranslatef(var14, var15, var16);
            }

            if (!forceRotation) {
                GL11.glRotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            }

            GL11.glColor4f(var2, var3, var4, 1.0F);
            var6.begin();
            var6.normal(0.0F, 0.0F, -1.0F);
            var6.vertex(0.0F - var7, 1.0F - var8, 0.0, var10, var11);
            var6.vertex(1.0F - var7, 1.0F - var8, 0.0, var9, var11);
            var6.vertex(1.0F - var7, 0.0F - var8, 0.0, var9, var12);
            var6.vertex(0.0F - var7, 0.0F - var8, 0.0, var10, var12);
            var6.end();
            GL11.glPopMatrix();
        }
    }

    private void render(Sprite var1, float var2, float var3, float var4, ItemEntity var5) {
        Tesselator var6 = Tesselator.INSTANCE;
        float var7 = var1.getUMin();
        float var8 = var1.getUMax();
        float var9 = var1.getVMin();
        float var10 = var1.getVMax();
        float var11 = 0.0625F;
        float var12 = 0.021875F;
        ItemStack var13 = var5.getItem();
        GL11.glPushMatrix();
        byte var14 = 1;
        if (!forceRotation) {
            int var15 = var13.size;
            if (var15 < 2) {
                var14 = 1;
            } else if (var15 < 16) {
                var14 = 2;
            } else if (var15 < 32) {
                var14 = 3;
            } else {
                var14 = 4;
            }

            GL11.glTranslatef(-0.5F, -0.25F, -((var11 + var12) * var14 / 2.0F));
        }

        for (int var19 = 0; var19 < var14; var19++) {
            GL11.glTranslatef(0.0F, 0.0F, var11 + var12);
            if (var13.getAtlasType() == 0) {
                this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            } else {
                this.bindTexture(TextureAtlas.ITEMS_LOCATION);
            }

            GL11.glColor4f(var2, var3, var4, 1.0F);
            ItemInHandRenderer.draw(var6, var8, var9, var7, var10, var1.getWidth(), var1.getHeight(), var11);
            if (var13.hasEnchantmentGlint()) {
                GL11.glDepthFunc(514);
                GL11.glDisable(2896);
                GL11.glEnable(3042);
                GL11.glBlendFunc(768, 1);
                this.dispatcher.textureManager.bind(ENCHANTMENT_GLINT_LOCATION);
                float var16 = 0.76F;
                GL11.glColor4f(0.5F * var16, 0.25F * var16, 0.8F * var16, 1.0F);
                GL11.glMatrixMode(5890);
                GL11.glPushMatrix();
                float var17 = 0.125F;
                GL11.glScalef(var17, var17, var17);
                float var18 = (float)(Minecraft.getTime() % 3000L) / 3000.0F * 8.0F;
                GL11.glTranslatef(var18, 0.0F, 0.0F);
                GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                ItemInHandRenderer.draw(var6, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var11);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glScalef(var17, var17, var17);
                var18 = (float)(Minecraft.getTime() % 4873L) / 4873.0F * 8.0F;
                GL11.glTranslatef(-var18, 0.0F, 0.0F);
                GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                ItemInHandRenderer.draw(var6, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var11);
                GL11.glPopMatrix();
                GL11.glMatrixMode(5888);
                GL11.glDisable(3042);
                GL11.glEnable(2896);
                GL11.glDepthFunc(515);
            }
        }

        GL11.glPopMatrix();
    }

    public void renderGuiItem(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5) {
        int var6 = var3.getMetadata();
        BlockRenderDispatcher var7 = Minecraft.getInstance().getBlockRenderDispatcher();
        if (var3.getAtlasType() == 0 && var7.isItem3d(Block.byItem(var3.getItem()), var6)) {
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
            if (var16.getRenderType() != -1) {
                int var26 = var16.getMetadataForRendering(var6);
                BlockRenderer var27 = var7.getRenderer(var16, var26 >= 0 ? var26 : var6);
                var27.updateColor = this.useCustomDisplayColor;
                var27.tesselateAsItem(var16, var6, 1.0F);
                var27.updateColor = true;
            }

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
            Sprite var17 = var3.getSprite();
            if (var17 == null) {
                var17 = ((TextureAtlas)Minecraft.getInstance().getTextureManager().get(var15)).getSprite("missingno");
            }

            int var19 = var3.getItem().getDisplayColor(var3, 0);
            float var21 = (var19 >> 16 & 0xFF) / 255.0F;
            float var23 = (var19 >> 8 & 0xFF) / 255.0F;
            float var25 = (var19 & 0xFF) / 255.0F;
            if (this.useCustomDisplayColor) {
                GL11.glColor4f(var21, var23, var25, 1.0F);
            }

            this.drawTexture(var4, var5, var17, 16, 16);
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

