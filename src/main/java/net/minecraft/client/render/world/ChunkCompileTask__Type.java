package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum ChunkCompileTask__Type {
    REBUILD_CHUNK,
    RESORT_TRANSPARENCY;
}

