package net.minecraft.client.world;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2394;
import net.minecraft.class_4810;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.chunk.ChunkOcclusionData;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ChunkAssemblyHelper {
    public static final ChunkAssemblyHelper UNSUPPORTED = new class_4810();
    private final boolean[] usedLayers = new boolean[RenderLayer.values().length];
    private final boolean[] unusedLayers = new boolean[RenderLayer.values().length];
    private boolean field_11064 = true;
    private final List blockEntities = Lists.newArrayList();
    private ChunkOcclusionData chunkOcclusionData = new ChunkOcclusionData();
    private class_2394 field_11067;

    public boolean method_10142() {
        return this.field_11064;
    }

    protected void setUsed(RenderLayer var1) {
        this.field_11064 = false;
        this.usedLayers[var1.ordinal()] = true;
    }

    public boolean method_10149(RenderLayer var1) {
        return !this.usedLayers[var1.ordinal()];
    }

    public void setUnused(RenderLayer var1) {
        this.unusedLayers[var1.ordinal()] = true;
    }

    public boolean isUnused(RenderLayer var1) {
        return this.unusedLayers[var1.ordinal()];
    }

    public List getBlockEntities() {
        return this.blockEntities;
    }

    public void addBlockEntity(BlockEntity var1) {
        this.blockEntities.add(var1);
    }

    public boolean isVisibleThrough(Direction var1, Direction var2) {
        return this.chunkOcclusionData.isVisibleThrough(var1, var2);
    }

    public void setChunkOcclusionData(ChunkOcclusionData var1) {
        this.chunkOcclusionData = var1;
    }

    public class_2394 method_10150() {
        return this.field_11067;
    }

    public void method_10145(class_2394 var1) {
        this.field_11067 = var1;
    }
}

