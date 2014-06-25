package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemEntityRenderer extends EntityRenderer {
    private final ItemRenderer itemRenderer;
    private Random random = new Random();

    public ItemEntityRenderer(EntityRenderDispatcher var1, ItemRenderer var2) {
        super(var1);
        this.itemRenderer = var2;
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    private int applyItemBobbing(ItemEntity var1, double var2, double var4, double var6, float var8, BakedModel var9) {
        ItemStack var10 = var1.getItem();
        Item var11 = var10.getItem();
        if (var11 == null) {
            return 0;
        }

        boolean var12 = var9.isGui3d();
        int var13 = this.scaledStackSize(var10);
        float var14 = 0.1875F;
        float var15 = MathHelper.sin((var1.getAge() + var8) / 10.0F + var1.bobOffset) * 0.1F + 0.1F;
        GL11.glTranslatef((float)var2, (float)var4 + var15 + 0.1875F, (float)var6);
        if (var12 || this.dispatcher.options.fancyGraphics) {
            float var16 = ((var1.getAge() + var8) / 20.0F + var1.bobOffset) * (180.0F / (float)Math.PI);
            GL11.glRotatef(var16, 0.0F, 1.0F, 0.0F);
        }

        if (!var12) {
            float var19 = -0.0F * (var13 - 1) * 0.5F;
            float var17 = -0.0F * (var13 - 1) * 0.5F;
            float var18 = -0.046875F * (var13 - 1) * 0.5F;
            GL11.glTranslatef(var19, var17, var18);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return var13;
    }

    private int scaledStackSize(ItemStack var1) {
        byte var2 = 1;
        if (var1.size > 48) {
            var2 = 5;
        } else if (var1.size > 32) {
            var2 = 4;
        } else if (var1.size > 16) {
            var2 = 3;
        } else if (var1.size > 1) {
            var2 = 2;
        }

        return var2;
    }

    public void render(ItemEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ItemStack var10 = var1.getItem();
        this.random.setSeed(187L);
        this.bindTexture(var1);
        TextureUtil.updateTextureFilter(false, false);
        GlStateManager.enableRescaleNormal();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GL11.glPushMatrix();
        BakedModel var11 = this.itemRenderer.getModelShaper().getModel(var10);
        int var12 = this.applyItemBobbing(var1, var2, var4, var6, var9, var11);

        for (int var13 = 0; var13 < var12; var13++) {
            if (var11.isGui3d()) {
                GL11.glPushMatrix();
                if (var13 > 0) {
                    float var14 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float var15 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float var16 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    GL11.glTranslatef(var14, var15, var16);
                }

                GL11.glScalef(0.5F, 0.5F, 0.5F);
                this.itemRenderer.renderItem(var10, var11);
                GL11.glPopMatrix();
            } else {
                this.itemRenderer.renderItem(var10, var11);
                GL11.glTranslatef(0.0F, 0.0F, 0.046875F);
            }
        }

        GL11.glPopMatrix();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        this.bindTexture(var1);
        TextureUtil.resetTextureFilter();
    }

    protected Identifier getTextureLocation(ItemEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

