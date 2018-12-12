package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_18206840;

@Environment(EnvType.CLIENT)
public class ItemSpriteRenderer<T extends Entity & C_18206840> extends EntityRenderer<T> {
    private final ItemRenderer item;
    private final float f_92423834;

    public ItemSpriteRenderer(EntityRenderDispatcher entityRenderDispatcher, ItemRenderer itemRenderer, float f) {
        super(entityRenderDispatcher);
        this.item = itemRenderer;
        this.f_92423834 = f;
    }

    public ItemSpriteRenderer(EntityRenderDispatcher entityRenderDispatcher, ItemRenderer itemRenderer) {
        this(entityRenderDispatcher, itemRenderer, 1.0F);
    }

    @Override
    public void render(T entity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)e, (float)f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(this.f_92423834, this.f_92423834, this.f_92423834);
        GlStateManager.rotate(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((this.dispatcher.options.perspective == 2 ? -1 : 1) * this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(entity));
        }

        this.item.renderItemInHand(entity.getStatusEffect(), ModelTransformations.Type.GROUND);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.diableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(entity, d, e, f, g, h);
    }

    @Override
    protected Identifier getTextureLocation(Entity entity) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

