package net.minecraft.client.render.world;

import java.util.EnumSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class WorldRenderer__RenderChunkInfo {
    final RenderChunk chunk;
    final Direction sourceDir;
    final Set culling;
    final int step;
    public double distanceToCamera;

    private WorldRenderer__RenderChunkInfo(WorldRenderer var1, RenderChunk var2, Direction var3, int var4) {
        this.f_20304687 = var1;
        this.culling = EnumSet.noneOf(Direction.class);
        this.chunk = var2;
        this.sourceDir = var3;
        this.step = var4;
    }
}

