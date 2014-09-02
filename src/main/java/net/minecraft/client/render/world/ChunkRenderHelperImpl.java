package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.client.world.ChunkAssemblyHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ChunkRenderHelperImpl extends BuiltChunk {
    private final int field_11068 = GlAllocationUtils.genLists(RenderLayer.values().length);

    public ChunkRenderHelperImpl(World var1, WorldRenderer var2, BlockPos var3, int var4) {
        super(var1, var2, var3, var4);
    }

    public int method_10153(RenderLayer var1, ChunkAssemblyHelper var2) {
        return !var2.method_10149(var1) ? this.field_11068 + var1.ordinal() : -1;
    }

    @Override
    public void delete() {
        super.delete();
        GlAllocationUtils.deleteLists(this.field_11068, RenderLayer.values().length);
    }
}

