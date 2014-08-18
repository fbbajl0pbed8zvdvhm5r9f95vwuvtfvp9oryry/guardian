package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class GlListRenderChunk extends RenderChunk {
    private final int list = MemoryTracker.getLists(BlockLayer.values().length);

    public GlListRenderChunk(World var1, WorldRenderer var2, BlockPos var3, int var4) {
        super(var1, var2, var3, var4);
    }

    public int getGlList(BlockLayer var1, CompiledChunk var2) {
        return !var2.hasBlock(var1) ? this.list + var1.ordinal() : -1;
    }

    @Override
    public void delete() {
        super.delete();
        MemoryTracker.releaseLists(this.list, BlockLayer.values().length);
    }
}

