package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GlListRenderChunkList extends RenderChunkList {
    @Override
    public void render(BlockLayer blockLayer) {
        if (this.ready) {
            for (RenderChunk renderChunk : this.chunks) {
                GlListRenderChunk glListRenderChunk = (GlListRenderChunk)renderChunk;
                GlStateManager.pushMatrix();
                this.glTranslatefOrigin(renderChunk);
                GL11.glCallList(glListRenderChunk.getGlList(blockLayer, glListRenderChunk.getCompiledChunk()));
                GlStateManager.popMatrix();
            }

            GlStateManager.clearColor();
            this.chunks.clear();
        }
    }
}

