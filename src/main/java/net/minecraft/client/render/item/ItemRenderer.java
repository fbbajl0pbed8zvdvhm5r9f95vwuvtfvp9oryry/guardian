package net.minecraft.client.render.item;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Texture;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemRenderer extends EntityRenderer {
    private static final Identifier ITEM_GLINT_TEXTURE = new Identifier("textures/misc/enchanted_item_glint.png");
    private BlockRenderer field_2125 = new BlockRenderer();
    private Random field_2126 = new Random();
    public boolean field_2123 = true;
    public float zOffset;
    public static boolean field_5197;

    public ItemRenderer() {
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    public void render(ItemEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.method_5746(var1);
        this.field_2126.setSeed(187L);
        ItemStack var10 = var1.method_4548();
        if (var10.getItem() != null) {
            GL11.glPushMatrix();
            float var11 = MathHelper.sin((var1.age + var9) / 10.0F + var1.hoverHeight) * 0.1F + 0.1F;
            float var12 = ((var1.age + var9) / 20.0F + var1.hoverHeight) * (180.0F / (float)Math.PI);
            byte var13 = 1;
            if (var1.method_4548().count > 1) {
                var13 = 2;
            }

            if (var1.method_4548().count > 5) {
                var13 = 3;
            }

            if (var1.method_4548().count > 20) {
                var13 = 4;
            }

            if (var1.method_4548().count > 40) {
                var13 = 5;
            }

            GL11.glTranslatef((float)var2, (float)var4 + var11, (float)var6);
            GL11.glEnable(32826);
            if (var10.method_3429() == 0
                && var10.id < Block.BLOCKS.length
                && Block.BLOCKS[var10.id] != null
                && BlockRenderer.method_1455(Block.BLOCKS[var10.id].getBlockType())) {
                Block var22 = Block.BLOCKS[var10.id];
                GL11.glRotatef(var12, 0.0F, 1.0F, 0.0F);
                if (field_5197) {
                    GL11.glScalef(1.25F, 1.25F, 1.25F);
                    GL11.glTranslatef(0.0F, 0.05F, 0.0F);
                    GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                }

                float var24 = 0.25F;
                int var26 = var22.getBlockType();
                if (var26 == 1 || var26 == 19 || var26 == 12 || var26 == 2) {
                    var24 = 0.5F;
                }

                GL11.glScalef(var24, var24, var24);

                for (int var28 = 0; var28 < var13; var28++) {
                    GL11.glPushMatrix();
                    if (var28 > 0) {
                        float var30 = (this.field_2126.nextFloat() * 2.0F - 1.0F) * 0.2F / var24;
                        float var33 = (this.field_2126.nextFloat() * 2.0F - 1.0F) * 0.2F / var24;
                        float var34 = (this.field_2126.nextFloat() * 2.0F - 1.0F) * 0.2F / var24;
                        GL11.glTranslatef(var30, var33, var34);
                    }

                    float var31 = 1.0F;
                    this.field_2125.method_1447(var22, var10.getData(), var31);
                    GL11.glPopMatrix();
                }
            } else if (var10.method_3429() == 1 && var10.getItem().method_3397()) {
                if (field_5197) {
                    GL11.glScalef(0.5128205F, 0.5128205F, 0.5128205F);
                    GL11.glTranslatef(0.0F, -0.05F, 0.0F);
                } else {
                    GL11.glScalef(0.5F, 0.5F, 0.5F);
                }

                for (int var21 = 0; var21 <= 1; var21++) {
                    this.field_2126.setSeed(187L);
                    Texture var23 = var10.getItem().method_3369(var10.getData(), var21);
                    float var25 = 1.0F;
                    if (this.field_2123) {
                        int var27 = Item.ITEMS[var10.id].getDisplayColor(var10, var21);
                        float var29 = (var27 >> 16 & 0xFF) / 255.0F;
                        float var32 = (var27 >> 8 & 0xFF) / 255.0F;
                        float var20 = (var27 & 0xFF) / 255.0F;
                        GL11.glColor4f(var29 * var25, var32 * var25, var20 * var25, 1.0F);
                        this.method_4335(var1, var23, var13, var9, var29 * var25, var32 * var25, var20 * var25);
                    } else {
                        this.method_4335(var1, var23, var13, var9, 1.0F, 1.0F, 1.0F);
                    }
                }
            } else {
                if (field_5197) {
                    GL11.glScalef(0.5128205F, 0.5128205F, 0.5128205F);
                    GL11.glTranslatef(0.0F, -0.05F, 0.0F);
                } else {
                    GL11.glScalef(0.5F, 0.5F, 0.5F);
                }

                Texture var14 = var10.method_5465();
                if (this.field_2123) {
                    int var15 = Item.ITEMS[var10.id].getDisplayColor(var10, 0);
                    float var16 = (var15 >> 16 & 0xFF) / 255.0F;
                    float var17 = (var15 >> 8 & 0xFF) / 255.0F;
                    float var18 = (var15 & 0xFF) / 255.0F;
                    float var19 = 1.0F;
                    this.method_4335(var1, var14, var13, var9, var16 * var19, var17 * var19, var18 * var19);
                } else {
                    this.method_4335(var1, var14, var13, var9, 1.0F, 1.0F, 1.0F);
                }
            }

            GL11.glDisable(32826);
            GL11.glPopMatrix();
        }
    }

    protected Identifier getTexture(ItemEntity var1) {
        return this.dispatcher.textureManager.method_5846(var1.method_4548().method_3429());
    }

    private void method_4335(ItemEntity var1, Texture var2, int var3, float var4, float var5, float var6, float var7) {
        Tessellator var8 = Tessellator.INSTANCE;
        if (var2 == null) {
            TextureManager var9 = MinecraftClient.getInstance().getTextureManager();
            Identifier var10 = var9.method_5846(var1.method_4548().method_3429());
            var2 = ((SpriteAtlasTexture)var9.getTexture(var10)).getSprite("missingno");
        }

        float var25 = var2.getMinU();
        float var26 = var2.getMaxU();
        float var11 = var2.getMinV();
        float var12 = var2.getMaxV();
        float var13 = 1.0F;
        float var14 = 0.5F;
        float var15 = 0.25F;
        if (this.dispatcher.options.fancyGraphics) {
            GL11.glPushMatrix();
            if (field_5197) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GL11.glRotatef(((var1.age + var4) / 20.0F + var1.hoverHeight) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            float var16 = 0.0625F;
            float var17 = 0.021875F;
            ItemStack var18 = var1.method_4548();
            int var19 = var18.count;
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
                if (var18.method_3429() == 0 && Block.BLOCKS[var18.id] != null) {
                    this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
                } else {
                    this.bindTexture(SpriteAtlasTexture.field_6557);
                }

                GL11.glColor4f(var5, var6, var7, 1.0F);
                HeldItemRenderer.method_4306(var8, var26, var11, var25, var12, var2.getWidth(), var2.getHeight(), var16);
                if (var18.hasEnchantmentGlint()) {
                    GL11.glDepthFunc(514);
                    GL11.glDisable(2896);
                    this.dispatcher.textureManager.bindTexture(ITEM_GLINT_TEXTURE);
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(768, 1);
                    float var21 = 0.76F;
                    GL11.glColor4f(0.5F * var21, 0.25F * var21, 0.8F * var21, 1.0F);
                    GL11.glMatrixMode(5890);
                    GL11.glPushMatrix();
                    float var22 = 0.125F;
                    GL11.glScalef(var22, var22, var22);
                    float var23 = (float)(MinecraftClient.getTime() % 3000L) / 3000.0F * 8.0F;
                    GL11.glTranslatef(var23, 0.0F, 0.0F);
                    GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                    HeldItemRenderer.method_4306(var8, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var16);
                    GL11.glPopMatrix();
                    GL11.glPushMatrix();
                    GL11.glScalef(var22, var22, var22);
                    var23 = (float)(MinecraftClient.getTime() % 4873L) / 4873.0F * 8.0F;
                    GL11.glTranslatef(-var23, 0.0F, 0.0F);
                    GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                    HeldItemRenderer.method_4306(var8, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var16);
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
                    float var28 = (this.field_2126.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    float var29 = (this.field_2126.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    float var30 = (this.field_2126.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    GL11.glTranslatef(var28, var29, var30);
                }

                if (!field_5197) {
                    GL11.glRotatef(180.0F - this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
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

    public void method_5762(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5) {
        int var6 = var3.id;
        int var7 = var3.getData();
        Texture var8 = var3.method_5465();
        if (var3.method_3429() == 0 && BlockRenderer.method_1455(Block.BLOCKS[var6].getBlockType())) {
            var2.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            Block var16 = Block.BLOCKS[var6];
            GL11.glPushMatrix();
            GL11.glTranslatef(var4 - 2, var5 + 3, -3.0F + this.zOffset);
            GL11.glScalef(10.0F, 10.0F, 10.0F);
            GL11.glTranslatef(1.0F, 0.5F, 1.0F);
            GL11.glScalef(1.0F, 1.0F, -1.0F);
            GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            int var18 = Item.ITEMS[var6].getDisplayColor(var3, 0);
            float var20 = (var18 >> 16 & 0xFF) / 255.0F;
            float var22 = (var18 >> 8 & 0xFF) / 255.0F;
            float var24 = (var18 & 0xFF) / 255.0F;
            if (this.field_2123) {
                GL11.glColor4f(var20, var22, var24, 1.0F);
            }

            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            this.field_2125.field_2048 = this.field_2123;
            this.field_2125.method_1447(var16, var7, 1.0F);
            this.field_2125.field_2048 = true;
            GL11.glPopMatrix();
        } else if (Item.ITEMS[var6].method_3397()) {
            GL11.glDisable(2896);
            var2.bindTexture(SpriteAtlasTexture.field_6557);

            for (int var9 = 0; var9 <= 1; var9++) {
                Texture var10 = Item.ITEMS[var6].method_3369(var7, var9);
                int var11 = Item.ITEMS[var6].getDisplayColor(var3, var9);
                float var12 = (var11 >> 16 & 0xFF) / 255.0F;
                float var13 = (var11 >> 8 & 0xFF) / 255.0F;
                float var14 = (var11 & 0xFF) / 255.0F;
                if (this.field_2123) {
                    GL11.glColor4f(var12, var13, var14, 1.0F);
                }

                this.method_5177(var4, var5, var10, 16, 16);
            }

            GL11.glEnable(2896);
        } else {
            GL11.glDisable(2896);
            Identifier var15 = var2.method_5846(var3.method_3429());
            var2.bindTexture(var15);
            if (var8 == null) {
                var8 = ((SpriteAtlasTexture)MinecraftClient.getInstance().getTextureManager().getTexture(var15)).getSprite("missingno");
            }

            int var17 = Item.ITEMS[var6].getDisplayColor(var3, 0);
            float var19 = (var17 >> 16 & 0xFF) / 255.0F;
            float var21 = (var17 >> 8 & 0xFF) / 255.0F;
            float var23 = (var17 & 0xFF) / 255.0F;
            if (this.field_2123) {
                GL11.glColor4f(var19, var21, var23, 1.0F);
            }

            this.method_5177(var4, var5, var8, 16, 16);
            GL11.glEnable(2896);
        }

        GL11.glEnable(2884);
    }

    public void method_5764(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5) {
        if (var3 != null) {
            this.method_5762(var1, var2, var3, var4, var5);
            if (var3.hasEnchantmentGlint()) {
                GL11.glDepthFunc(516);
                GL11.glDisable(2896);
                GL11.glDepthMask(false);
                var2.bindTexture(ITEM_GLINT_TEXTURE);
                this.zOffset -= 50.0F;
                GL11.glEnable(3042);
                GL11.glBlendFunc(774, 774);
                GL11.glColor4f(0.5F, 0.25F, 0.8F, 1.0F);
                this.method_1543(var4 * 431278612 + var5 * 32178161, var4 - 2, var5 - 2, 20, 20);
                GL11.glDisable(3042);
                GL11.glDepthMask(true);
                this.zOffset += 50.0F;
                GL11.glEnable(2896);
                GL11.glDepthFunc(515);
            }
        }
    }

    private void method_1543(int var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 2; var6++) {
            if (var6 == 0) {
                GL11.glBlendFunc(768, 1);
            }

            if (var6 == 1) {
                GL11.glBlendFunc(768, 1);
            }

            float var7 = 0.00390625F;
            float var8 = 0.00390625F;
            float var9 = (float)(MinecraftClient.getTime() % (3000 + var6 * 1873)) / (3000.0F + var6 * 1873) * 256.0F;
            float var10 = 0.0F;
            Tessellator var11 = Tessellator.INSTANCE;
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

    public void method_1549(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5) {
        this.method_5178(var1, var2, var3, var4, var5, null);
    }

    public void method_5178(TextRenderer var1, TextureManager var2, ItemStack var3, int var4, int var5, String var6) {
        if (var3 != null) {
            if (var3.count > 1 || var6 != null) {
                String var7 = var6 == null ? String.valueOf(var3.count) : var6;
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                var1.method_956(var7, var4 + 19 - 2 - var1.getStringWidth(var7), var5 + 6 + 3, 16777215);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
            }

            if (var3.isDamaged()) {
                int var12 = (int)Math.round(13.0 - var3.getDamage() * 13.0 / var3.getMaxDamage());
                int var8 = (int)Math.round(255.0 - var3.getDamage() * 255.0 / var3.getMaxDamage());
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                GL11.glDisable(3553);
                Tessellator var9 = Tessellator.INSTANCE;
                int var10 = 255 - var8 << 16 | var8 << 8;
                int var11 = (255 - var8) / 4 << 16 | 16128;
                this.method_1547(var9, var4 + 2, var5 + 13, 13, 2, 0);
                this.method_1547(var9, var4 + 2, var5 + 13, 12, 1, var11);
                this.method_1547(var9, var4 + 2, var5 + 13, var12, 1, var10);
                GL11.glEnable(3553);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    private void method_1547(Tessellator var1, int var2, int var3, int var4, int var5, int var6) {
        var1.begin();
        var1.color(var6);
        var1.vertex(var2 + 0, var3 + 0, 0.0);
        var1.vertex(var2 + 0, var3 + var5, 0.0);
        var1.vertex(var2 + var4, var3 + var5, 0.0);
        var1.vertex(var2 + var4, var3 + 0, 0.0);
        var1.end();
    }

    public void method_5177(int var1, int var2, Texture var3, int var4, int var5) {
        Tessellator var6 = Tessellator.INSTANCE;
        var6.begin();
        var6.vertex(var1 + 0, var2 + var5, this.zOffset, var3.getMinU(), var3.getMaxV());
        var6.vertex(var1 + var4, var2 + var5, this.zOffset, var3.getMaxU(), var3.getMaxV());
        var6.vertex(var1 + var4, var2 + 0, this.zOffset, var3.getMaxU(), var3.getMinV());
        var6.vertex(var1 + 0, var2 + 0, this.zOffset, var3.getMinU(), var3.getMinV());
        var6.end();
    }
}

