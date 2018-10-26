package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.IronGolemRenderer;
import net.minecraft.client.render.model.entity.IronGolemModel;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.IronGolemEntity;

@Environment(EnvType.CLIENT)
public class IronGolemFlowerInHandLayer implements EntityRenderLayer<IronGolemEntity> {
    private final IronGolemRenderer parent;

    public IronGolemFlowerInHandLayer(IronGolemRenderer ironGolemRenderer) {
        this.parent = ironGolemRenderer;
    }

    public void render(IronGolemEntity ironGolemEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (ironGolemEntity.getLookingAtVillagerTicks() != 0) {
            BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
            GlStateManager.enableRescaleNormal();
            GlStateManager.m_55305366();
            GlStateManager.m_51248307(5.0F + 180.0F * ((IronGolemModel)this.parent.getModel()).getRightArm().rotationX / (float) Math.PI, 1.0F, 0.0F, 0.0F);
            GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.m_36201038(-0.9375F, -0.625F, -0.9375F);
            float m = 0.5F;
            GlStateManager.m_77345436(0.5F, -0.5F, 0.5F);
            int n = ironGolemEntity.getLightLevel();
            int o = n % 65536;
            int p = n / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, o, p);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.parent.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            blockRenderDispatcher.renderAsItem(Blocks.POPPY.defaultState(), 1.0F);
            GlStateManager.m_23590488();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

