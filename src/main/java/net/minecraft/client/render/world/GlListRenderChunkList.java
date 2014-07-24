package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GlListRenderChunkList extends RenderChunkList {
    @Override
    public void render(BlockLayer var1) {
        if (this.ready) {
            for (RenderChunk var3 : this.chunks) {
                GlListRenderChunk var4 = (GlListRenderChunk)var3;
                GlStateManager.pushMatrix();
                this.glTranslatefOrigin(var3);
                GL11.glCallList(var4.getGlList(var1, var4.getCompiledChunk()));
                GlStateManager.popMatrix();
            }

            GlStateManager.clearColor();
            this.chunks.clear();
        }
    }
}

