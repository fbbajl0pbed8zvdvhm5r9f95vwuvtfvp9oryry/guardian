package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public interface ChunkRenderFactory {
    BuiltChunk method_10175(World world, WorldRenderer worldRenderer, int i);
}

