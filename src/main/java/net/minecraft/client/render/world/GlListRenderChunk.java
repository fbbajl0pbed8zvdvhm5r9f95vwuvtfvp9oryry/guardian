package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class GlListRenderChunk extends RenderChunk {
    private final int list = MemoryTracker.getLists(BlockLayer.values().length);

    public GlListRenderChunk(World world, WorldRenderer worldRenderer, int i) {
        super(world, worldRenderer, i);
    }

    public int getGlList(BlockLayer blockLayer, CompiledChunk compiledChunk) {
        return !compiledChunk.hasBlock(blockLayer) ? this.list + blockLayer.ordinal() : -1;
    }

    @Override
    public void delete() {
        super.delete();
        MemoryTracker.releaseLists(this.list, BlockLayer.values().length);
    }
}

