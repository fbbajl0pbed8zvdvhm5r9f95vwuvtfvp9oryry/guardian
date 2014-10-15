package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class DebugChunkGenerator implements ChunkProvider {
    private static final List field_10119 = Lists.newArrayList();
    private static final int field_10120;
    private static final int field_10121;
    private final World world;

    public DebugChunkGenerator(World var1) {
        this.world = var1;
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        ChunkBlockStateStorage var3 = new ChunkBlockStateStorage();

        for (int var4 = 0; var4 < 16; var4++) {
            for (int var5 = 0; var5 < 16; var5++) {
                int var6 = var1 * 16 + var4;
                int var7 = var2 * 16 + var5;
                var3.set(var4, 60, var5, Blocks.BARRIER.getDefaultState());
                BlockState var8 = method_9190(var6, var7);
                if (var8 != null) {
                    var3.set(var4, 70, var5, var8);
                }
            }
        }

        Chunk var9 = new Chunk(this.world, var3, var1, var2);
        var9.calculateSkyLight();
        Biome[] var10 = this.world.getBiomeSource().method_3861(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var11 = var9.getBiomeArray();

        for (int var12 = 0; var12 < var11.length; var12++) {
            var11[var12] = (byte)var10[var12].id;
        }

        var9.calculateSkyLight();
        return var9;
    }

    public static BlockState method_9190(int var0, int var1) {
        BlockState var2 = null;
        if (var0 > 0 && var1 > 0 && var0 % 2 != 0 && var1 % 2 != 0) {
            var0 /= 2;
            var1 /= 2;
            if (var0 <= field_10120 && var1 <= field_10121) {
                int var3 = MathHelper.abs(var0 * field_10120 + var1);
                if (var3 < field_10119.size()) {
                    var2 = (BlockState)field_10119.get(var3);
                }
            }
        }

        return var2;
    }

    @Override
    public boolean chunkExists(int var1, int var2) {
        return true;
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
    }

    @Override
    public boolean isChunkModified(ChunkProvider var1, Chunk var2, int var3, int var4) {
        return false;
    }

    @Override
    public boolean saveChunks(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flushChunks() {
    }

    @Override
    public boolean tickChunks() {
        return false;
    }

    @Override
    public boolean isSavingEnabled() {
        return true;
    }

    @Override
    public String getChunkProviderName() {
        return "DebugLevelSource";
    }

    @Override
    public List getSpawnEntries(EntityCategory var1, BlockPos var2) {
        Biome var3 = this.world.getBiome(var2);
        return var3.getSpawnEntries(var1);
    }

    @Override
    public BlockPos getNearestStructurePos(World var1, String var2, BlockPos var3) {
        return null;
    }

    @Override
    public int getLoadedChunksCount() {
        return 0;
    }

    @Override
    public void handleInitialLoad(Chunk var1, int var2, int var3) {
    }

    @Override
    public Chunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }

    static {
        for (Block var1 : Block.REGISTRY) {
            field_10119.addAll(var1.getStateManager().getBlockStates());
        }

        field_10120 = MathHelper.ceil(MathHelper.sqrt(field_10119.size()));
        field_10121 = MathHelper.ceil((float)field_10119.size() / field_10120);
    }
}

