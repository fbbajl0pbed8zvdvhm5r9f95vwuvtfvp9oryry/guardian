package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class FlyingItemEntityRenderer extends EntityRenderer {
    protected final Item item;
    private final ItemRenderer itemRenderer;

    public FlyingItemEntityRenderer(EntityRenderDispatcher var1, Item var2, ItemRenderer var3) {
        super(var1);
        this.item = var2;
        this.itemRenderer = var3;
    }

    @Override
    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)var2, (float)var4, (float)var6);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        GlStateManager.rotate(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
        this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        this.itemRenderer.method_10242(this.createStack(var1));
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    public ItemStack createStack(Entity var1) {
        return new ItemStack(this.item, 1, 0);
    }

    @Override
    protected Identifier getTexture(Entity var1) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEX;
    }
}

