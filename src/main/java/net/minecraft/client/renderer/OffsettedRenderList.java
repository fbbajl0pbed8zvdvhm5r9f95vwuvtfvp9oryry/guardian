package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.chunk.ListedRenderChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.world.level.BlockLayer;

@Environment(EnvType.CLIENT)
public class OffsettedRenderList extends ChunkRenderList {
    public void render(BlockLayer blockLayer) {
        if (this.ready) {
            Iterator var2 = this.chunks.iterator();

            while(var2.hasNext()) {
                RenderChunk renderChunk = (RenderChunk)var2.next();
                ListedRenderChunk listedRenderChunk = (ListedRenderChunk)renderChunk;
                GlStateManager.pushMatrix();
                this.translateToRelativeChunkPosition(renderChunk);
                GlStateManager.callList(listedRenderChunk.getGlListId(blockLayer, listedRenderChunk.getCompiledChunk()));
                GlStateManager.popMatrix();
            }

            GlStateManager.clearCurrentColor();
            this.chunks.clear();
        }
    }
}

