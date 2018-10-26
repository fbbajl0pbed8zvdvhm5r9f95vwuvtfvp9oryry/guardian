package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.renderer.system.GlStateManager;

@Environment(EnvType.CLIENT)
public class GlListRenderChunkList extends RenderChunkList {
    @Override
    public void render(BlockLayer blockLayer) {
        if (this.ready) {
            for (RenderChunk renderChunk : this.chunks) {
                GlListRenderChunk glListRenderChunk = (GlListRenderChunk)renderChunk;
                GlStateManager.m_55305366();
                this.glTranslatefOrigin(renderChunk);
                GlStateManager.m_52628043(glListRenderChunk.getGlList(blockLayer, glListRenderChunk.getCompiledChunk()));
                GlStateManager.m_23590488();
            }

            GlStateManager.m_46595713();
            this.chunks.clear();
        }
    }
}

