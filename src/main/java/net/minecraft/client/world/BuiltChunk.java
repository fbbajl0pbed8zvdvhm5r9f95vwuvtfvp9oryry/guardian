package net.minecraft.client.world;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.FloatBuffer;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2474;
import net.minecraft.class_2475;
import net.minecraft.class_2553;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexBuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.chunk.ChunkOcclusionDataBuilder;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BuiltChunk {
    private World world;
    private final WorldRenderer renderer;
    public static int chunkUpdates;
    private BlockPos pos;
    public ChunkAssemblyHelper field_11070 = ChunkAssemblyHelper.UNSUPPORTED;
    private final ReentrantLock field_11075 = new ReentrantLock();
    private final ReentrantLock field_11076 = new ReentrantLock();
    private ChunkBuilder field_11077 = null;
    private final int field_11079;
    private final FloatBuffer field_11080 = GlAllocationUtils.allocateFloatBuffer(16);
    private final VertexBuffer[] field_11081 = new VertexBuffer[RenderLayer.values().length];
    public Box field_11071;
    private int field_11082 = -1;
    private boolean field_11083 = true;

    public BuiltChunk(World var1, WorldRenderer var2, BlockPos var3, int var4) {
        this.world = var1;
        this.renderer = var2;
        this.field_11079 = var4;
        if (!var3.equals(this.getPos())) {
            this.method_10160(var3);
        }

        if (GLX.supportsVbo()) {
            for (int var5 = 0; var5 < RenderLayer.values().length; var5++) {
                this.field_11081[var5] = new VertexBuffer(VertexFormats.BLOCK);
            }
        }
    }

    public boolean method_10156(int var1) {
        if (this.field_11082 == var1) {
            return false;
        }

        this.field_11082 = var1;
        return true;
    }

    public VertexBuffer method_10165(int var1) {
        return this.field_11081[var1];
    }

    public void method_10160(BlockPos var1) {
        this.method_10171();
        this.pos = var1;
        this.field_11071 = new Box(var1, var1.add(16, 16, 16));
        this.method_10174();
    }

    public void method_10155(float var1, float var2, float var3, ChunkBuilder var4) {
        ChunkAssemblyHelper var5 = var4.getChunkAssemblyHelper();
        if (var5.method_10150() != null && !var5.method_10149(RenderLayer.TRANSLUCENT)) {
            this.method_10158(var4.getRenderLaterBuffers().get(RenderLayer.TRANSLUCENT), this.pos);
            var4.getRenderLaterBuffers().get(RenderLayer.TRANSLUCENT).method_9738(var5.method_10150());
            this.method_10157(RenderLayer.TRANSLUCENT, var1, var2, var3, var4.getRenderLaterBuffers().get(RenderLayer.TRANSLUCENT), var5);
        }
    }

    public void method_10164(float var1, float var2, float var3, ChunkBuilder var4) {
        ChunkAssemblyHelper var5 = new ChunkAssemblyHelper();
        boolean var6 = true;
        BlockPos var7 = this.pos;
        BlockPos var8 = var7.add(15, 15, 15);
        var4.getLock().lock();

        ChunkRenderCache var9;
        try {
            if (var4.method_10110() != class_2474.COMPILING) {
                return;
            }

            var9 = new ChunkRenderCache(this.world, var7.add(-1, -1, -1), var8.add(1, 1, 1), 1);
            var4.setChunkAssemblyHelper(var5);
        } finally {
            var4.getLock().unlock();
        }

        ChunkOcclusionDataBuilder var10 = new ChunkOcclusionDataBuilder();
        if (!var9.isEmpty()) {
            chunkUpdates++;

            for (class_2553 var12 : BlockPos.mutableIterate(var7, var8)) {
                BlockState var13 = var9.getBlockState(var12);
                Block var14 = var13.getBlock();
                if (var14.hasTransparency()) {
                    var10.markClosed(var12);
                }

                if (var14.hasBlockEntity()) {
                    BlockEntity var15 = var9.getBlockEntity(new BlockPos(var12));
                    if (var15 != null && BlockEntityRenderDispatcher.INSTANCE.method_21840(var15)) {
                        var5.addBlockEntity(var15);
                    }
                }

                RenderLayer var24 = var14.getRenderLayerType();
                int var16 = var24.ordinal();
                if (var14.getBlockType() != -1) {
                    BufferBuilder var17 = var4.getRenderLaterBuffers().get(var16);
                    if (!var5.isUnused(var24)) {
                        var5.setUnused(var24);
                        this.method_10158(var17, var7);
                    }

                    if (MinecraftClient.getInstance().getBlockRenderManager().renderBlock(var13, var12, var9, var17)) {
                        var5.setUsed(var24);
                    }
                }
            }

            for (RenderLayer var23 : RenderLayer.values()) {
                if (var5.isUnused(var23)) {
                    this.method_10157(var23, var1, var2, var3, var4.getRenderLaterBuffers().get(var23), var5);
                }
            }
        }

        var5.setChunkOcclusionData(var10.build());
    }

    protected void method_10163() {
        this.field_11075.lock();

        try {
            if (this.field_11077 != null && this.field_11077.method_10110() != class_2474.DONE) {
                this.field_11077.method_10118();
                this.field_11077 = null;
            }
        } finally {
            this.field_11075.unlock();
        }
    }

    public ReentrantLock method_10166() {
        return this.field_11075;
    }

    public ChunkBuilder method_10167() {
        this.field_11075.lock();

        try {
            this.method_10163();
            this.field_11077 = new ChunkBuilder(this, class_2475.REBUILD_CHUNK);
            return this.field_11077;
        } finally {
            this.field_11075.unlock();
        }
    }

    public ChunkBuilder method_10168() {
        this.field_11075.lock();

        try {
            if (this.field_11077 != null && this.field_11077.method_10110() == class_2474.PENDING) {
                return null;
            }

            if (this.field_11077 != null && this.field_11077.method_10110() != class_2474.DONE) {
                this.field_11077.method_10118();
                this.field_11077 = null;
            }

            this.field_11077 = new ChunkBuilder(this, class_2475.RESORT_TRANSPARENCY);
            this.field_11077.setChunkAssemblyHelper(this.field_11070);
            return this.field_11077;
        } finally {
            this.field_11075.unlock();
        }
    }

    private void method_10158(BufferBuilder var1, BlockPos var2) {
        var1.method_9737(7);
        var1.method_21802(VertexFormats.BLOCK);
        var1.offset(-var2.getX(), -var2.getY(), -var2.getZ());
    }

    private void method_10157(RenderLayer var1, float var2, float var3, float var4, BufferBuilder var5, ChunkAssemblyHelper var6) {
        if (var1 == RenderLayer.TRANSLUCENT && !var6.method_10149(var1)) {
            var6.method_10145(var5.method_9730(var2, var3, var4));
        }

        var5.method_9752();
    }

    private void method_10174() {
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        float var1 = 1.000001F;
        GlStateManager.translate(-8.0F, -8.0F, -8.0F);
        GlStateManager.scale(var1, var1, var1);
        GlStateManager.translate(8.0F, 8.0F, 8.0F);
        GlStateManager.getFloat(2982, this.field_11080);
        GlStateManager.popMatrix();
    }

    public void method_10169() {
        GlStateManager.multiMatrix(this.field_11080);
    }

    public ChunkAssemblyHelper method_10170() {
        return this.field_11070;
    }

    public void method_10159(ChunkAssemblyHelper var1) {
        this.field_11076.lock();

        try {
            this.field_11070 = var1;
        } finally {
            this.field_11076.unlock();
        }
    }

    public void method_10171() {
        this.method_10163();
        this.field_11070 = ChunkAssemblyHelper.UNSUPPORTED;
    }

    public void delete() {
        this.method_10171();
        this.world = null;

        for (int var1 = 0; var1 < RenderLayer.values().length; var1++) {
            if (this.field_11081[var1] != null) {
                this.field_11081[var1].delete();
            }
        }
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public boolean method_21827() {
        this.field_11075.lock();

        try {
            return this.field_11077 == null || this.field_11077.method_10110() == class_2474.PENDING;
        } finally {
            this.field_11075.unlock();
        }
    }

    public void method_10162(boolean var1) {
        this.field_11083 = var1;
    }

    public boolean method_10173() {
        return this.field_11083;
    }
}

