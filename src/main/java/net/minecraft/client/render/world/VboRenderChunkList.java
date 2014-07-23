package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.VertexBuffer;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class VboRenderChunkList extends RenderChunkList {
    @Override
    public void render(BlockLayer var1) {
        if (this.ready) {
            for (RenderChunk var3 : this.chunks) {
                VertexBuffer var4 = var3.getBuffer(var1.ordinal());
                GlStateManager.pushMatrix();
                this.glTranslatefOrigin(var3);
                var3.glMultMatrix();
                var4.bind();
                this.m_81075563();
                var4.draw(7);
                GlStateManager.popMatrix();
            }

            GLX.bindBuffer(GLX.GL_ARRAY_BUFFER, 0);
            GlStateManager.clearColor();
            this.chunks.clear();
        }
    }

    private void m_81075563() {
        GL11.glVertexPointer(3, 5126, 28, 0L);
        GL11.glColorPointer(4, 5121, 28, 12L);
        GL11.glTexCoordPointer(2, 5126, 28, 16L);
        GLX.clientActiveTexture(GLX.GL_TEXTURE1);
        GL11.glTexCoordPointer(2, 5122, 28, 24L);
        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
    }
}

