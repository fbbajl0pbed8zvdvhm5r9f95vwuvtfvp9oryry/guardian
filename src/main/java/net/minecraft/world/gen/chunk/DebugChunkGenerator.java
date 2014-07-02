package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;

public class DebugChunkGenerator implements ChunkSource {
    private static final List BLOCK_STATES = Lists.newArrayList();
    private static final int GRID_LENGTH;
    private final World world;

    public DebugChunkGenerator(World var1) {
        this.world = var1;
    }

    @Override
    public WorldChunk loadChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public WorldChunk getChunk(int var1, int var2) {
        BlockStateStorage var3 = new BlockStateStorage();

        for (int var4 = 0; var4 < 16; var4++) {
            for (int var5 = 0; var5 < 16; var5++) {
                int var6 = var1 * 16 + var4;
                int var7 = var2 * 16 + var5;
                var3.set(var4, 60, var5, Blocks.BARRIER.defaultState());
                BlockState var8 = getBlockState(var6, var7);
                if (var8 != null) {
                    var3.set(var4, 70, var5, var8);
                }
            }
        }

        WorldChunk var9 = new WorldChunk(this.world, var3, var1, var2);
        var9.populateHeightMap();
        Biome[] var10 = this.world.getBiomeSource().getBiomes(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var11 = var9.getBiomes();

        for (int var12 = 0; var12 < var11.length; var12++) {
            var11[var12] = (byte)var10[var12].id;
        }

        var9.populateHeightMap();
        return var9;
    }

    public static BlockState getBlockState(int var0, int var1) {
        BlockState var2 = null;
        if (var0 > 0 && var1 > 0 && var0 % 2 != 0 && var1 % 2 != 0) {
            var0 /= 2;
            var1 /= 2;
            if (var0 <= GRID_LENGTH && var1 <= GRID_LENGTH) {
                int var3 = MathHelper.abs(var0 * GRID_LENGTH + var1);
                if (var3 < BLOCK_STATES.size()) {
                    var2 = (BlockState)BLOCK_STATES.get(var3);
                }
            }
        }

        return var2;
    }

    @Override
    public boolean hasChunk(int var1, int var2) {
        return true;
    }

    @Override
    public void populateChunk(ChunkSource var1, int var2, int var3) {
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource var1, WorldChunk var2, int var3, int var4) {
        return false;
    }

    @Override
    public boolean save(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flush() {
    }

    @Override
    public boolean tick() {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return true;
    }

    @Override
    public String getDebugInfo() {
        return "DebugLevelSource";
    }

    @Override
    public List getSpawnEntries(MobCategory var1, BlockPos var2) {
        Biome var3 = this.world.getBiome(var2);
        return var3.getSpawnEntries(var1);
    }

    @Override
    public BlockPos findNearestStructure(World var1, String var2, BlockPos var3) {
        return null;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public void placeStructures(WorldChunk var1, int var2, int var3) {
    }

    @Override
    public WorldChunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }

    static {
        for (Block var1 : Block.REGISTRY) {
            BLOCK_STATES.addAll(var1.stateDefinition().all().values());
        }

        GRID_LENGTH = MathHelper.ceil(MathHelper.sqrt(BLOCK_STATES.size()));
    }
}

