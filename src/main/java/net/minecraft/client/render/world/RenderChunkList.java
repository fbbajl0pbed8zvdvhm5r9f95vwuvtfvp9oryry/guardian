package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public abstract class RenderChunkList {
    private double x;
    private double y;
    private double z;
    protected List<RenderChunk> chunks = Lists.newArrayListWithCapacity(17424);
    protected boolean ready;

    public void setCameraPos(double d, double e, double f) {
        this.ready = true;
        this.chunks.clear();
        this.x = d;
        this.y = e;
        this.z = f;
    }

    public void glTranslatefOrigin(RenderChunk renderChunk) {
        BlockPos blockPos = renderChunk.getOrigin();
        GlStateManager.m_36201038((float)(blockPos.getX() - this.x), (float)(blockPos.getY() - this.y), (float)(blockPos.getZ() - this.z));
    }

    public void add(RenderChunk renderChunk, BlockLayer blockLayer) {
        this.chunks.add(renderChunk);
    }

    public abstract void render(BlockLayer blockLayer);
}

