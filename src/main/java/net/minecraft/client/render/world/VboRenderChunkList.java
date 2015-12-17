package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.VertexBuffer;

@Environment(EnvType.CLIENT)
public class VboRenderChunkList extends RenderChunkList {
    @Override
    public void render(BlockLayer blockLayer) {
        if (this.ready) {
            for (RenderChunk renderChunk : this.chunks) {
                VertexBuffer vertexBuffer = renderChunk.getBuffer(blockLayer.ordinal());
                GlStateManager.pushMatrix();
                this.glTranslatefOrigin(renderChunk);
                renderChunk.glMultMatrix();
                vertexBuffer.bind();
                this.m_81075563();
                vertexBuffer.draw(7);
                GlStateManager.popMatrix();
            }

            GLX.bindBuffer(GLX.GL_ARRAY_BUFFER, 0);
            GlStateManager.clearColor();
            this.chunks.clear();
        }
    }

    private void m_81075563() {
        GlStateManager.vertexPointer(3, 5126, 28, 0);
        GlStateManager.colorPointer(4, 5121, 28, 12);
        GlStateManager.texCoordPointer(2, 5126, 28, 16);
        GLX.clientActiveTexture(GLX.GL_TEXTURE1);
        GlStateManager.texCoordPointer(2, 5122, 28, 24);
        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
    }
}

