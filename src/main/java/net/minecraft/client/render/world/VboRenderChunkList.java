package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;

@Environment(EnvType.CLIENT)
public class VboRenderChunkList extends RenderChunkList {
    @Override
    public void render(BlockLayer blockLayer) {
        if (this.ready) {
            for (RenderChunk renderChunk : this.chunks) {
                VertexBuffer vertexBuffer = renderChunk.getBuffer(blockLayer.ordinal());
                GlStateManager.m_55305366();
                this.glTranslatefOrigin(renderChunk);
                renderChunk.glMultMatrix();
                vertexBuffer.bind();
                this.m_81075563();
                vertexBuffer.draw(7);
                GlStateManager.m_23590488();
            }

            GLX.bindBuffer(GLX.GL_ARRAY_BUFFER, 0);
            GlStateManager.m_46595713();
            this.chunks.clear();
        }
    }

    private void m_81075563() {
        GlStateManager.m_33029712(3, 5126, 28, 0);
        GlStateManager.m_47617628(4, 5121, 28, 12);
        GlStateManager.m_87602261(2, 5126, 28, 16);
        GLX.clientActiveTexture(GLX.GL_TEXTURE1);
        GlStateManager.m_87602261(2, 5122, 28, 24);
        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
    }
}

