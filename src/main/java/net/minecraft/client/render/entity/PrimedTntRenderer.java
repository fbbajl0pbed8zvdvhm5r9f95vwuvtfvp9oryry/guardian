package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PrimedTntRenderer extends EntityRenderer<PrimedTntEntity> {
    public PrimedTntRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.shadowSize = 0.5F;
    }

    public void render(PrimedTntEntity primedTntEntity, double d, double e, double f, float g, float h) {
        BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
        GlStateManager.m_55305366();
        GlStateManager.m_36201038((float)d, (float)e + 0.5F, (float)f);
        if (primedTntEntity.getFuse() - h + 1.0F < 10.0F) {
            float i = 1.0F - (primedTntEntity.getFuse() - h + 1.0F) / 10.0F;
            i = MathHelper.clamp(i, 0.0F, 1.0F);
            i *= i;
            i *= i;
            float j = 1.0F + i * 0.3F;
            GlStateManager.m_77345436(j, j, j);
        }

        float k = (1.0F - (primedTntEntity.getFuse() - h + 1.0F) / 100.0F) * 0.8F;
        this.bindTexture(primedTntEntity);
        GlStateManager.m_51248307(-90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_36201038(-0.5F, -0.5F, 0.5F);
        blockRenderDispatcher.renderAsItem(Blocks.TNT.defaultState(), primedTntEntity.getBrightness());
        GlStateManager.m_36201038(0.0F, 0.0F, 1.0F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(primedTntEntity));
            blockRenderDispatcher.renderAsItem(Blocks.TNT.defaultState(), 1.0F);
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        } else if (primedTntEntity.getFuse() / 5 % 2 == 0) {
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.DST_ALPHA);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, k);
            GlStateManager.polygonOffset(-3.0F, -3.0F);
            GlStateManager.enablePolygonOffset();
            blockRenderDispatcher.renderAsItem(Blocks.TNT.defaultState(), 1.0F);
            GlStateManager.polygonOffset(0.0F, 0.0F);
            GlStateManager.disablePolygonOffset();
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
        }

        GlStateManager.m_23590488();
        super.render(primedTntEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(PrimedTntEntity primedTntEntity) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

