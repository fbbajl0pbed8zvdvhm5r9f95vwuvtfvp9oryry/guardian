package net.minecraft.client.world;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.FloatBuffer;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;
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
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.chunk.ChunkOcclusionDataBuilder;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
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
    private final Set field_11078 = Sets.newHashSet();
    private final int field_11079;
    private final FloatBuffer field_11080 = GlAllocationUtils.allocateFloatBuffer(16);
    private final VertexBuffer[] field_11081 = new VertexBuffer[RenderLayer.values().length];
    public Box field_11071;
    private int field_11082 = -1;
    private boolean field_11083 = true;
    private EnumMap field_11084 = Maps.newEnumMap(Direction.class);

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

        for (Direction var5 : Direction.values()) {
            this.field_11084.put(var5, var1.offset(var5, 16));
        }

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
        HashSet var11 = Sets.newHashSet();
        if (!var9.isEmpty()) {
            chunkUpdates++;
            boolean[] var12 = new boolean[RenderLayer.values().length];
            BlockRenderManager var13 = MinecraftClient.getInstance().getBlockRenderManager();

            for (class_2553 var15 : BlockPos.mutableIterate(var7, var8)) {
                BlockState var16 = var9.getBlockState(var15);
                Block var17 = var16.getBlock();
                if (var17.hasTransparency()) {
                    var10.markClosed(var15);
                }

                if (var17.hasBlockEntity()) {
                    BlockEntity var18 = var9.getBlockEntity(new BlockPos(var15));
                    BlockEntityRenderer var19 = BlockEntityRenderDispatcher.INSTANCE.getRenderer(var18);
                    if (var18 != null && var19 != null) {
                        var5.addBlockEntity(var18);
                        if (var19.rendersOutsideBoundingBox()) {
                            var11.add(var18);
                        }
                    }
                }

                RenderLayer var34 = var17.getRenderLayerType();
                int var35 = var34.ordinal();
                if (var17.getBlockType() != -1) {
                    BufferBuilder var20 = var4.getRenderLaterBuffers().get(var35);
                    if (!var5.isUnused(var34)) {
                        var5.setUnused(var34);
                        this.method_10158(var20, var7);
                    }

                    var12[var35] |= var13.renderBlock(var16, var15, var9, var20);
                }
            }

            for (RenderLayer var33 : RenderLayer.values()) {
                if (var12[var33.ordinal()]) {
                    var5.setUsed(var33);
                }

                if (var5.isUnused(var33)) {
                    this.method_10157(var33, var1, var2, var3, var4.getRenderLaterBuffers().get(var33), var5);
                }
            }
        }

        var5.setChunkOcclusionData(var10.build());
        this.field_11075.lock();

        try {
            HashSet var28 = Sets.newHashSet(var11);
            HashSet var29 = Sets.newHashSet(this.field_11078);
            var28.removeAll(this.field_11078);
            var29.removeAll(var11);
            this.field_11078.clear();
            this.field_11078.addAll(var11);
            this.renderer.updateNoCullingBlockEntities(var29, var28);
        } finally {
            this.field_11075.unlock();
        }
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
            var5.sortQuads(var2, var3, var4);
            var6.method_10145(var5.method_9727());
        }

        var5.end();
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

    public void method_10162(boolean var1) {
        this.field_11083 = var1;
    }

    public boolean method_10173() {
        return this.field_11083;
    }

    public BlockPos method_10161(Direction var1) {
        return (BlockPos)this.field_11084.get(var1);
    }
}

