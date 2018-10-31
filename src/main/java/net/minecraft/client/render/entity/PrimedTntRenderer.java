package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.texture.TextureAtlas;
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
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)e + 0.5F, (float)f);
        if (primedTntEntity.getFuse() - h + 1.0F < 10.0F) {
            float i = 1.0F - (primedTntEntity.getFuse() - h + 1.0F) / 10.0F;
            i = MathHelper.clamp(i, 0.0F, 1.0F);
            i *= i;
            i *= i;
            float j = 1.0F + i * 0.3F;
            GlStateManager.scale(j, j, j);
        }

        float k = (1.0F - (primedTntEntity.getFuse() - h + 1.0F) / 100.0F) * 0.8F;
        this.bindTexture(primedTntEntity);
        GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.5F, -0.5F, 0.5F);
        blockRenderDispatcher.renderAsItem(Blocks.TNT.defaultState(), primedTntEntity.getBrightness());
        GlStateManager.translate(0.0F, 0.0F, 1.0F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(primedTntEntity));
            blockRenderDispatcher.renderAsItem(Blocks.TNT.defaultState(), 1.0F);
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.diableColorMaterial();
        } else if (primedTntEntity.getFuse() / 5 % 2 == 0) {
            GlStateManager.disableBoundTexture();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.DST_ALPHA);
            GlStateManager.color(1.0F, 1.0F, 1.0F, k);
            GlStateManager.polygonOffset(-3.0F, -3.0F);
            GlStateManager.enablePolygonOffset();
            blockRenderDispatcher.renderAsItem(Blocks.TNT.defaultState(), 1.0F);
            GlStateManager.polygonOffset(0.0F, 0.0F);
            GlStateManager.disablePolygonOffset();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableBoundTexture();
        }

        GlStateManager.popMatrix();
        super.render(primedTntEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(PrimedTntEntity primedTntEntity) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

