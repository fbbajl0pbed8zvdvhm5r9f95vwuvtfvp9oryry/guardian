package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TntMinecartRenderer extends MinecartRenderer<TntMinecartEntity> {
    public TntMinecartRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    protected void renderBlockInMinecart(TntMinecartEntity tntMinecartEntity, float f, BlockState blockState) {
        int i = tntMinecartEntity.getFuseTicks();
        if (i > -1 && i - f + 1.0F < 10.0F) {
            float g = 1.0F - (i - f + 1.0F) / 10.0F;
            g = MathHelper.clamp(g, 0.0F, 1.0F);
            g *= g;
            g *= g;
            float h = 1.0F + g * 0.3F;
            GlStateManager.m_77345436(h, h, h);
        }

        super.renderBlockInMinecart(tntMinecartEntity, f, blockState);
        if (i > -1 && i / 5 % 2 == 0) {
            BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.DST_ALPHA);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, (1.0F - (i - f + 1.0F) / 100.0F) * 0.8F);
            GlStateManager.m_55305366();
            blockRenderDispatcher.renderAsItem(Blocks.TNT.defaultState(), 1.0F);
            GlStateManager.m_23590488();
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
        }
    }
}

