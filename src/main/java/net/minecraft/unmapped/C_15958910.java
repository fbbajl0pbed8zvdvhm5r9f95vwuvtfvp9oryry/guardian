package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_15958910 extends EntityRenderer<FireworksEntity> {
    protected final Item f_93797098;
    private final ItemRenderer f_37343782;

    public C_15958910(EntityRenderDispatcher entityRenderDispatcher, Item item, ItemRenderer itemRenderer) {
        super(entityRenderDispatcher);
        this.f_93797098 = item;
        this.f_37343782 = itemRenderer;
    }

    public void m_80755507(FireworksEntity fireworksEntity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        GlStateManager.m_36201038((float)d, (float)e, (float)f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.m_51248307(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307((this.dispatcher.options.perspective == 2 ? -1 : 1) * this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
        this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(fireworksEntity));
        }

        this.f_37343782.renderItemInHand(new ItemStack(this.f_93797098), ModelTransformations.Type.GROUND);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.m_23590488();
        super.render(fireworksEntity, d, e, f, g, h);
    }

    protected Identifier m_25445159(FireworksEntity fireworksEntity) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

