package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.MooshroomRenderer;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;

@Environment(EnvType.CLIENT)
public class MushroomLayer implements EntityRenderLayer<MooshroomEntity> {
    private final MooshroomRenderer parent;

    public MushroomLayer(MooshroomRenderer mooshroomRenderer) {
        this.parent = mooshroomRenderer;
    }

    public void render(MooshroomEntity mooshroomEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!mooshroomEntity.isBaby() && !mooshroomEntity.isInvisible()) {
            BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
            this.parent.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            GlStateManager.enableCull();
            GlStateManager.cullFace(GlStateManager.CullFace.FRONT);
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(1.0F, -1.0F, 1.0F);
            GlStateManager.m_36201038(0.2F, 0.35F, 0.5F);
            GlStateManager.m_51248307(42.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(-0.5F, -0.5F, 0.5F);
            blockRenderDispatcher.renderAsItem(Blocks.RED_MUSHROOM.defaultState(), 1.0F);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.1F, 0.0F, -0.6F);
            GlStateManager.m_51248307(42.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.m_36201038(-0.5F, -0.5F, 0.5F);
            blockRenderDispatcher.renderAsItem(Blocks.RED_MUSHROOM.defaultState(), 1.0F);
            GlStateManager.m_23590488();
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            this.parent.getModel().getHead().transform(0.0625F);
            GlStateManager.m_77345436(1.0F, -1.0F, 1.0F);
            GlStateManager.m_36201038(0.0F, 0.7F, -0.2F);
            GlStateManager.m_51248307(12.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.m_36201038(-0.5F, -0.5F, 0.5F);
            blockRenderDispatcher.renderAsItem(Blocks.RED_MUSHROOM.defaultState(), 1.0F);
            GlStateManager.m_23590488();
            GlStateManager.cullFace(GlStateManager.CullFace.BACK);
            GlStateManager.disableCull();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

