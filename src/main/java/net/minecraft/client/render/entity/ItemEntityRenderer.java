package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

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
        float var14 = 0.25F;
        float var15 = MathHelper.sin((var1.getAge() + var8) / 10.0F + var1.bobOffset) * 0.1F + 0.1F;
        GlStateManager.translatef((float)var2, (float)var4 + var15 + 0.25F, (float)var6);
        if (var12 || this.dispatcher.options != null && this.dispatcher.options.fancyGraphics) {
            float var16 = ((var1.getAge() + var8) / 20.0F + var1.bobOffset) * (180.0F / (float)Math.PI);
            GlStateManager.rotatef(var16, 0.0F, 1.0F, 0.0F);
        }

        if (!var12) {
            float var19 = -0.0F * (var13 - 1) * 0.5F;
            float var17 = -0.0F * (var13 - 1) * 0.5F;
            float var18 = -0.046875F * (var13 - 1) * 0.5F;
            GlStateManager.translatef(var19, var17, var18);
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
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
        boolean var11 = false;
        if (this.bindTexture(var1)) {
            this.dispatcher.textureManager.get(this.getTextureLocation(var1)).pushFilter(false, false);
            var11 = true;
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.pushMatrix();
        BakedModel var12 = this.itemRenderer.getModelShaper().getModel(var10);
        int var13 = this.applyItemBobbing(var1, var2, var4, var6, var9, var12);

        for (int var14 = 0; var14 < var13; var14++) {
            if (var12.isGui3d()) {
                GlStateManager.pushMatrix();
                if (var14 > 0) {
                    float var15 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float var16 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float var17 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    GlStateManager.translatef(var15, var16, var17);
                }

                GlStateManager.scalef(0.5F, 0.5F, 0.5F);
                this.itemRenderer.renderItem(var10, var12);
                GlStateManager.popMatrix();
            } else {
                this.itemRenderer.renderItem(var10, var12);
                GlStateManager.translatef(0.0F, 0.0F, 0.046875F);
            }
        }

        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        this.bindTexture(var1);
        if (var11) {
            this.dispatcher.textureManager.get(this.getTextureLocation(var1)).popFilter();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ItemEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

