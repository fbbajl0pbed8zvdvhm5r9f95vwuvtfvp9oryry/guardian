package net.minecraft.client.render.world;

import java.nio.Buffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GlListRenderChunkList extends RenderChunkList {
    private IntBuffer glLists = MemoryTracker.createIntBuffer(65536);

    @Override
    public void setCameraPos(double var1, double var3, double var5) {
        super.setCameraPos(var1, var3, var5);
        ((Buffer)this.glLists).clear();
    }

    @Override
    public void add(RenderChunk var1, BlockLayer var2) {
        super.add(var1, var2);
        this.glLists.put(((GlListRenderChunk)var1).getGlList(var2, var1.getCompiledChunk()));
        if (this.glLists.remaining() == 0) {
            this.render(var2);
        }
    }

    @Override
    public void render(BlockLayer var1) {
        if (this.ready) {
            ((Buffer)this.glLists).flip();
            if (this.glLists.remaining() > 0) {
                GlStateManager.pushMatrix();
                this.glTranslatef();
                GL11.glCallLists(this.glLists);
                GlStateManager.clearColor();
                GlStateManager.popMatrix();
            }

            ((Buffer)this.glLists).clear();
        }
    }
}

