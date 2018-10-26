package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ItemSpriteRenderer<T extends Entity> extends EntityRenderer<T> {
    protected final Item item;
    private final ItemRenderer itemRenderer;

    public ItemSpriteRenderer(EntityRenderDispatcher entityRenderDispatcher, Item item, ItemRenderer itemRenderer) {
        super(entityRenderDispatcher);
        this.item = item;
        this.itemRenderer = itemRenderer;
    }

    @Override
    public void render(T entity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        GlStateManager.m_36201038((float)d, (float)e, (float)f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.m_51248307(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307((this.dispatcher.options.perspective == 2 ? -1 : 1) * this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
        this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(entity));
        }

        this.itemRenderer.renderItemInHand(this.asItem(entity), ModelTransformations.Type.GROUND);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.m_23590488();
        super.render(entity, d, e, f, g, h);
    }

    public ItemStack asItem(T entity) {
        return new ItemStack(this.item);
    }

    @Override
    protected Identifier getTextureLocation(Entity entity) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

