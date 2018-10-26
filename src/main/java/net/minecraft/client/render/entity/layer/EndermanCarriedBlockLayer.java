package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.EndermanRenderer;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.EndermanEntity;

@Environment(EnvType.CLIENT)
public class EndermanCarriedBlockLayer implements EntityRenderLayer<EndermanEntity> {
    private final EndermanRenderer parent;

    public EndermanCarriedBlockLayer(EndermanRenderer endermanRenderer) {
        this.parent = endermanRenderer;
    }

    public void render(EndermanEntity endermanEntity, float f, float g, float h, float i, float j, float k, float l) {
        BlockState blockState = endermanEntity.getCarriedBlock();
        if (blockState != null) {
            BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
            GlStateManager.enableRescaleNormal();
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.0F, 0.6875F, -0.75F);
            GlStateManager.m_51248307(20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.m_51248307(45.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.m_36201038(0.25F, 0.1875F, 0.25F);
            float m = 0.5F;
            GlStateManager.m_77345436(-0.5F, -0.5F, 0.5F);
            int n = endermanEntity.getLightLevel();
            int o = n % 65536;
            int p = n / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, o, p);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.parent.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            blockRenderDispatcher.renderAsItem(blockState, 1.0F);
            GlStateManager.m_23590488();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

