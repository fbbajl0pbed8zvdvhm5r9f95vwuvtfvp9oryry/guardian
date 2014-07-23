package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public abstract class RenderChunkList {
    private double x;
    private double y;
    private double z;
    protected List chunks = Lists.newArrayListWithCapacity(17424);
    protected boolean ready;

    public void setCameraPos(double var1, double var3, double var5) {
        this.ready = true;
        this.chunks.clear();
        this.x = var1;
        this.y = var3;
        this.z = var5;
    }

    public void glTranslatef() {
        GlStateManager.translatef((float)(-this.x), (float)(-this.y), (float)(-this.z));
    }

    public void glTranslatefOrigin(RenderChunk var1) {
        BlockPos var2 = var1.getOrigin();
        GlStateManager.translatef((float)(var2.getX() - this.x), (float)(var2.getY() - this.y), (float)(var2.getZ() - this.z));
    }

    public void add(RenderChunk var1, BlockLayer var2) {
        this.chunks.add(var1);
    }

    public abstract void render(BlockLayer blockLayer);
}

