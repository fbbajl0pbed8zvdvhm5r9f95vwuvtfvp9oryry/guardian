package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class VboRenderChunkFactory implements RenderChunkFactory {
    @Override
    public RenderChunk createChunk(World world, WorldRenderer worldRenderer, BlockPos blockPos, int i) {
        return new RenderChunk(world, worldRenderer, blockPos, i);
    }
}

