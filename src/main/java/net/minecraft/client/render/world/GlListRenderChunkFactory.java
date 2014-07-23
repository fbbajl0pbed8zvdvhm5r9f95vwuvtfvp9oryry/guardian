package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class GlListRenderChunkFactory implements RenderChunkFactory {
    @Override
    public RenderChunk createChunk(World var1, WorldRenderer var2, BlockPos var3, int var4) {
        return new GlListRenderChunk(var1, var2, var3, var4);
    }
}

