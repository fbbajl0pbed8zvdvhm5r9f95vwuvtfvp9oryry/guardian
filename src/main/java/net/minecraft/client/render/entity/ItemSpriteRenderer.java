package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ItemSpriteRenderer extends EntityRenderer {
    protected final Item item;
    private final ItemRenderer itemRenderer;

    public ItemSpriteRenderer(EntityRenderDispatcher var1, Item var2, ItemRenderer var3) {
        super(var1);
        this.item = var2;
        this.itemRenderer = var3;
    }

    @Override
    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)var2, (float)var4, (float)var6);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        GlStateManager.rotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
        this.itemRenderer.renderItemInHand(this.asItem(var1));
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    public ItemStack asItem(Entity var1) {
        return new ItemStack(this.item, 1, 0);
    }

    @Override
    protected Identifier getTextureLocation(Entity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

