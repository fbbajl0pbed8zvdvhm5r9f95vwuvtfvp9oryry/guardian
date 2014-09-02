package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ListChunkRenderFactoryImpl implements ChunkRenderFactory {
    @Override
    public BuiltChunk get(World var1, WorldRenderer var2, BlockPos var3, int var4) {
        return new ChunkRenderHelperImpl(var1, var2, var3, var4);
    }
}

