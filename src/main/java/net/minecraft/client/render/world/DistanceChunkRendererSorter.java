package net.minecraft.client.render.world;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DistanceChunkRendererSorter implements Comparator {
    public int compare(ChunkRenderer var1, ChunkRenderer var2) {
        int var3 = var2.x * var2.x + var2.y * var2.y + var2.z * var2.z;
        int var4 = var1.x * var1.x + var1.y * var1.y + var1.z * var1.z;
        return ComparisonChain.start().compare(var3, var4).result();
    }
}

