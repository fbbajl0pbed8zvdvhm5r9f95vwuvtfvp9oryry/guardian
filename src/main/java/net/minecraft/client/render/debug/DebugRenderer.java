package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class DebugRenderer {
    public final PathfindingRenderer pathfindingRenderer;
    public final ChunkBorderRenderer chunkBorderRenderer;

    public DebugRenderer(Minecraft minecraft) {
        this.pathfindingRenderer = new PathfindingRenderer(minecraft);
        this.chunkBorderRenderer = new ChunkBorderRenderer(minecraft);
    }
}

