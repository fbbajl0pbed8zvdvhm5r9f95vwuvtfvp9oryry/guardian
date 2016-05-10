package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ListChunkRenderFactoryImpl implements ChunkRenderFactory {
    @Override
    public BuiltChunk method_10175(World world, WorldRenderer worldRenderer, int i) {
        return new ChunkRenderHelperImpl(world, worldRenderer, i);
    }
}

