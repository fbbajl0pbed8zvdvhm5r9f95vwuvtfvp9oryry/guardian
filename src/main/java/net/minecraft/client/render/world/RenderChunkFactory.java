package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public interface RenderChunkFactory {
    RenderChunk create(World world, WorldRenderer worldRenderer);
}

